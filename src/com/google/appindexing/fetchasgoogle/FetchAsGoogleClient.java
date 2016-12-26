/*
 * Copyright (C) 2015 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.google.appindexing.fetchasgoogle;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.http.*;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.jackson.JacksonFactory;
import com.google.api.services.fetchasgoogle_pa.FetchasgooglePa;
import com.google.api.services.fetchasgoogle_pa.model.*;
import com.google.gct.login.CredentialedUser;
import com.google.gct.login.GoogleLogin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;

/**
 * The client which talk to "Fetch as Google" backend server.
 * This will allow a developer to submit their APK to Google so they can get a report about how
 * Google sees and indexes it.
 */
public class FetchAsGoogleClient {
  private static final NetHttpTransport httpTransport = new NetHttpTransport();
  private static final JsonFactory jsonFactory = new JacksonFactory();
  private static final String SERVER_PATH = "";
  private static final String ROOT_URL = "https://fetchasgoogle-pa.googleapis.com";

  private static final String MIME_TYPE = "application/vnd.android.package-archive";
  private static final int CHUNK_SIZE = 1024;
  private static final int KB = 0x400;
  private static final String UPLOAD_SOURCE = "ANDROID_STUDIO";
  private static final String PREVIEW_TYPE = "APP_INDEXING";

  private static final String URL_TYPE_KEY = "@type";
  private static final String URL_TYPE =
    "type.googleapis.com/google.internal.fetchasgoogle.v1.FetchResponse";
  private static final String STATUS_KEY = "status";
  private static final String URL_KEY = "url";
  private static final String ADDITIONAL_URLS_KEY = "additionalUrls";
  private static final String GENERIC_ERROR_INFO_KEY = "genericErrorInfo";
  private static final String OK_STATUS = "OK";
  private static final String INTENT_URI_NOT_SUPPORTED_REASON = "INTENT_URI_NOT_SUPPORTED";
  private static final int FETCH_TIME_INTERVAL_IN_MS = 5000;

  @NotNull
  private FetchasgooglePa myStub;

  @NotNull
  public static FetchAsGoogleClient createInstance() throws FetchAsGoogleException {
    FetchasgooglePa stub = createStub();
    if (stub == null) {
      throw new FetchAsGoogleException(
        "Could not find user credentials", FetchAsGoogleException.ErrorCode.NO_CREDENTIAL);
    }
    return new FetchAsGoogleClient(stub);
  }

  private FetchAsGoogleClient(@NotNull FetchasgooglePa stub) {
    myStub = stub;
  }

  @Nullable
  private static FetchasgooglePa createStub() {
    CredentialedUser user = GoogleLogin.getInstance().getActiveUser();
    if (user != null) {
      return new FetchasgooglePa.Builder(httpTransport, jsonFactory,
                                         new FetchAsGoogleHttpRequestInitializer(user.getCredential()))
        .setServicePath(SERVER_PATH).setRootUrl(ROOT_URL).build();
    }
    return null;
  }

  /**
   * Uploads the apk file to Fetch as Google backend server. This method executes a network request
   * synchronously and may take a while to finish.
   *
   * @param packageId The package id of the apk.
   * @param apkFile   The apk file to be uploaded.
   * @return The ApkHolder returned from backend server.
   */
  @NotNull
  public ApkHolder uploadApk(@NotNull String packageId, @NotNull File apkFile)
    throws FetchAsGoogleException, IOException {
    ApkDataRef apkDataRef = myStub.apks().startUpload().execute();

    FetchasgooglePa.Media.Upload upload = myStub.media()
      .upload(apkDataRef.getResourceName(), null, new FileContent(MIME_TYPE, apkFile));
    upload.getMediaHttpUploader().setDirectUploadEnabled(true);
    upload.getMediaHttpUploader().setChunkSize(CHUNK_SIZE * KB);

    HttpResponse response = upload.executeUnparsed();
    if (response.getStatusCode() != 200) {
      throw new FetchAsGoogleException(
        "Failed to upload Apk: " + response, FetchAsGoogleException.ErrorCode.UPLOAD_ERROR);
    }

    Apk feagApk = new Apk().setPackageId(packageId).setSource(UPLOAD_SOURCE);
    ApkHolder apk = new ApkHolder().setApk(feagApk).setApkDataRef(apkDataRef);
    return myStub.apks().create(apk).execute();
  }

  /**
   * Fetches the link of Google search preview for the app with given deep link.
   *
   * @param deepLink  The deep link which tells Google backend which app content to fetch.
   * @param packageId app package id.
   * @param apkId     apk version id. If it's null, FetchAsGoogle backend will use the latest version apk from Play Store.
   */
  @NotNull
  public FetchResponse fetchAsGoogle(@NotNull String deepLink, @NotNull String packageId, @Nullable String apkId)
    throws FetchAsGoogleException, IOException, InterruptedException {
    Operation startFetchResult = startFetch(deepLink, packageId, apkId);
    if (startFetchResult == null) {
      throw new FetchAsGoogleException(
        "Operation failed with an empty response", FetchAsGoogleException.ErrorCode.FETCH_ERROR);
    }

    Operation result = null;
    String fetchToken = startFetchResult.getName();
    if (fetchToken == null || fetchToken.isEmpty()) {
      throw new FetchAsGoogleException(
        "No fetch token returned", FetchAsGoogleException.ErrorCode.FETCH_ERROR);
    }

    do {
      Thread.sleep(FETCH_TIME_INTERVAL_IN_MS);
      result = getFetchResult(fetchToken);
      if (result == null) {
        throw new FetchAsGoogleException(
          "Operation failed with an empty response",
          FetchAsGoogleException.ErrorCode.FETCH_ERROR);
      }
      if (result.getDone() == null || !result.getDone()) {
        // Still pending of result, continue.
        continue;
      }

      if (result.getError() != null) {
        throw new FetchAsGoogleException(
          "Operation failed with error status: " + result.getError(),
          FetchAsGoogleException.ErrorCode.FETCH_ERROR);
      }
      if (result.getResponse() == null) {
        throw new FetchAsGoogleException(
          "Operation failed with an empty response", FetchAsGoogleException.ErrorCode.FETCH_ERROR);
      }
      if (!result.getResponse().get(URL_TYPE_KEY).equals(URL_TYPE)) {
        throw new FetchAsGoogleException(
          "Operation response contains unexpected type: " + result.getResponse().get(URL_TYPE_KEY),
          FetchAsGoogleException.ErrorCode.FETCH_ERROR);
      }
      if (result.getResponse().get(STATUS_KEY) == null) {
        throw new FetchAsGoogleException(
          "Operation failed with an empty status", FetchAsGoogleException.ErrorCode.FETCH_ERROR);
      }
      if (!result.getResponse().get(STATUS_KEY).equals(OK_STATUS)) {
        if (INTENT_URI_NOT_SUPPORTED_REASON.equals(result.getResponse().get(GENERIC_ERROR_INFO_KEY))) {
          throw new FetchAsGoogleException(
            "Intent url not supported", FetchAsGoogleException.ErrorCode.INTENT_URL_NOT_SUPPORTED);
        }
        throw new FetchAsGoogleException(
          "Operation failed with error status: " + result.getResponse().get(STATUS_KEY),
          FetchAsGoogleException.ErrorCode.FETCH_ERROR);
      }
    }
    while (result.getDone() == null || !result.getDone());
    return constructFetchResponse(result.getResponse());
  }

  @NotNull
  private static FetchResponse constructFetchResponse(Map<String, Object> map) {
    FetchResponse response = new FetchResponse();
    response.setStatus((String)map.get(STATUS_KEY));
    if (map.get(URL_KEY) != null) {
      response.setUrl((String)(map.get(URL_KEY)));
    }
    if (map.get(ADDITIONAL_URLS_KEY) != null) {
      response.setAdditionalUrls((ArrayList<String>)(map.get(ADDITIONAL_URLS_KEY)));
    }
    return response;
  }

  private Operation startFetch(@NotNull String deepLink, @NotNull String packageId, @Nullable String apkId) throws IOException {
    FetchRequest request = new FetchRequest()
      .setIntent(new Intent().setUri(deepLink))
      .setSource(UPLOAD_SOURCE)
      .setPreviewFeature(PREVIEW_TYPE)
      .setPackageId(packageId);
    if (apkId != null) {
      request.setApkId(apkId);
    }
    FetchasgooglePa.Apks.Fetch fetch = myStub.apks().fetch(request);
    return fetch.execute();
  }


  private Operation getFetchResult(String fetchToken) throws IOException {
    FetchasgooglePa.Operations.Get get = myStub.operations().get(fetchToken);
    return get.execute();
  }

  public static class FetchAsGoogleException extends Exception {
    public enum ErrorCode {
      NO_CREDENTIAL,
      UPLOAD_ERROR, // Error happen in uploading
      FETCH_ERROR, // Error happen in fetching
      INTENT_URL_NOT_SUPPORTED,
    }

    @NotNull ErrorCode myErrorCode;

    public FetchAsGoogleException(String message, @NotNull ErrorCode code) {
      super(message);
      myErrorCode = code;
    }

    @NotNull
    public ErrorCode getErrorCode() {
      return myErrorCode;
    }
  }

  private static class FetchAsGoogleHttpRequestInitializer implements HttpExecuteInterceptor, HttpRequestInitializer {
    private final Credential access;

    public FetchAsGoogleHttpRequestInitializer(Credential access) {
      this.access = access;
    }

    @Override
    public void initialize(HttpRequest request) throws IOException {
      access.initialize(request);
      request.setInterceptor(this);
    }

    @Override
    public void intercept(HttpRequest request) throws IOException {
      access.intercept(request);
    }
  }
}