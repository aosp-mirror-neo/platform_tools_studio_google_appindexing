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
package com.google.appindexing.editor;

import com.android.tools.idea.editors.AndroidFakeFileSystem;
import com.google.api.client.util.Lists;
import com.google.appindexing.fetchasgoogle.FetchAsGoogleTask;
import com.google.appindexing.icons.AppIndexingIcons;
import com.intellij.openapi.fileTypes.FileType;
import com.intellij.openapi.fileTypes.ex.FakeFileType;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.VirtualFileSystem;
import com.intellij.testFramework.LightVirtualFile;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.Icon;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Custom virtual file for App Indexing, the virtual file contains the status of the fetch as google task.
 */
public class AppIndexingVirtualFile extends LightVirtualFile {

  private static final String FILENAME_FORMAT = "FirebaseAppIndexingTest [%s]";
  private static final DateFormat DATE_FORMAT = new SimpleDateFormat("MM-dd HH:mm:ss");

  private String myDeepLink;
  private List<Runnable> myContentChangingCallbacks = Lists.newArrayList();
  private FetchAsGoogleTask myFetchAsGoogleTask;

  public AppIndexingVirtualFile(@NotNull String deepLink, @NotNull FetchAsGoogleTask fetchAsGoogleTask) {
    super(String.format(FILENAME_FORMAT, DATE_FORMAT.format(fetchAsGoogleTask.getCreatedTime())));
    myDeepLink = deepLink;
    myFetchAsGoogleTask = fetchAsGoogleTask;
  }

  /**
   * This method will trigger the editor re-render the content.
   */
  public void fireContentChange() {
    for (Runnable callback : myContentChangingCallbacks) {
      callback.run();
    }
  }

  @NotNull
  public FetchAsGoogleTask getFetchAsGoogleTask() {
    return myFetchAsGoogleTask;
  }

  /**
   * Adds a callback which will be called when the content of the file change.
   * @param runnable
   */
  public void addContentChangeCallback(@NotNull Runnable runnable) {
    myContentChangingCallbacks.add(runnable);
  }

  @NotNull
  public String getDeepLink() {
    return myDeepLink;
  }

  @Nullable
  @Override
  public VirtualFile getParent() {
    return null;
  }

  @NotNull
  @Override
  public FileType getFileType() {
    return AppIndexingFileType.INSTANCE;
  }

  @NotNull
  @Override
  public VirtualFileSystem getFileSystem() {
    return AndroidFakeFileSystem.INSTANCE;
  }

  @NotNull
  @Override
  public String getPath() {
    return myDeepLink;
  }

  private static class AppIndexingFileType extends FakeFileType {
    public static final AppIndexingFileType INSTANCE = new AppIndexingFileType();

    private AppIndexingFileType() {}

    @Override
    public boolean isMyFileType(@NotNull final VirtualFile file) {
      return file.getFileType() instanceof AppIndexingFileType;
    }

    @NotNull
    @Override
    public String getName() {
      return "";
    }

    @NotNull
    @Override
    public String getDescription() {
      return "";
    }

    @Nullable
    @Override
    public Icon getIcon() {
      return AppIndexingIcons.FETCH_AS_GOOGLE;
    }
  }
}
