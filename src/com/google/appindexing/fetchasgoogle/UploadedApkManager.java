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

import com.google.api.client.util.Maps;
import com.google.api.services.fetchasgoogle_pa.model.ApkHolder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.util.Map;

public class UploadedApkManager {

  public static final UploadedApkManager INSTANCE;

  private final Map<BigInteger, ApkHolder> myUploadedApks;

  static {
    INSTANCE = new UploadedApkManager();
  }

  /**
   * Hashes the apk file content to a byte array with MD5 hash algorithm.
   * Return null if unable to read the file.
   */
  public byte[] hashApk(@NotNull File apkFile) {
    DigestInputStream dis = null;
    try {
      MessageDigest md = MessageDigest.getInstance("MD5");
      dis = new DigestInputStream(new FileInputStream(apkFile), md);
      byte[] buffer = new byte[256];
      int bytesReaded;
      do {
        bytesReaded = dis.read(buffer, 0, 256);
      } while (bytesReaded != -1);

      return md.digest();
    } catch (Exception e) {
      return null;
    } finally {
      if (dis != null) {
        try {
          dis.close();
        } catch (IOException ex) {
          ex.printStackTrace();
        }
      }
    }
  }

  private UploadedApkManager() {
    myUploadedApks = Maps.newHashMap();
  }

  /**
   * Returns the ApkHolder if the the file with given hash have been uploaded previously. Otherwise return null.
   */
  @Nullable
  public synchronized ApkHolder getApkHolder(@NotNull byte[] apkHash) {
    return myUploadedApks.get(getKey(apkHash));
  }

  /**
   * Adds an apkHolder along with an associated hash key, we can use to fetch it later using {@link #getKey(apkHash)}
   */
  public synchronized void addUploadedApk(@NotNull byte[] apkHash, @NotNull ApkHolder apkHolder) {
    myUploadedApks.put(getKey(apkHash), apkHolder);
  }

  private BigInteger getKey(byte[] apkHash) {
    return new BigInteger(1, apkHash);
  }
}

