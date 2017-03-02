/*
 * Copyright (C) 2017 The Android Open Source Project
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
package com.google.appindexing.actions;

import com.android.tools.analytics.UsageTracker;
import com.android.tools.idea.assistant.AssistActionHandler;
import com.android.tools.idea.assistant.datamodel.ActionData;
import com.google.appindexing.api.ApiCreator;
import com.google.appindexing.util.AppIndexingBundle;
import com.google.wireless.android.sdk.stats.AndroidStudioEvent;
import com.google.wireless.android.sdk.stats.AndroidStudioEvent.EventCategory;
import com.google.wireless.android.sdk.stats.AndroidStudioEvent.EventKind;
import com.intellij.openapi.application.Result;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiJavaFile;
import org.jetbrains.annotations.NotNull;

/**
 * An action to insert App Indexing API code on the activity which is opened by currently selected text editor.
 * If the file opened by currently selected text editor does not contain an activity class, insert operation will be failed.
 * TODO: Because current action handling logic is not intuitive for developers, rewrite it to pop up an activity/app links selecting dialog and show error message in the dialog in Android Studio 2.5.
 */
public class InsertApiCodeAction implements AssistActionHandler {

  private static final String ACTION_KEY = "firebase_app_indexing.insert_app_indexing_api_code";

  @NotNull
  @Override
  public String getId() {
    return ACTION_KEY;
  }

  @Override
  public void handleAction(@NotNull ActionData actionData, @NotNull Project project) {
    Editor editor = FileEditorManager.getInstance(project).getSelectedTextEditor();
    if (editor == null) {
      Messages.showErrorDialog(AppIndexingBundle.message("app.indexing.code.insert.error.non_java_file"),
                               AppIndexingBundle.message("app.indexing.code.insert.error.title"));
      return;
    }

    PsiFile file = PsiDocumentManager.getInstance(project).getPsiFile(editor.getDocument());
    if (file == null || !(file instanceof PsiJavaFile)) {
      Messages.showErrorDialog(AppIndexingBundle.message("app.indexing.code.insert.error.non_java_file"),
                               AppIndexingBundle.message("app.indexing.code.insert.error.title"));
      return;
    }
    ApiCreator creator = new ApiCreator(project, editor, file);
    ApiCreator.InsertStatusCode statusCode = creator.eligibleForInsertingAppIndexingApiCode();
    if (statusCode != ApiCreator.InsertStatusCode.SUCCESS) {
      Messages.showErrorDialog(statusCode.getMessage(), AppIndexingBundle.message("app.indexing.code.insert.error.title"));
      return;
    }
    UsageTracker.getInstance().log(AndroidStudioEvent.newBuilder()
                                     .setCategory(EventCategory.APP_INDEXING)
                                     .setKind(EventKind.APP_INDEXING_API_CODE_CREATED));
    new WriteCommandAction(project) {
      @Override
      protected void run(@NotNull final Result result) throws Throwable {
        ApiCreator.InsertStatusCode statusCode = creator.insertAppIndexingApiCodeForActivity();
        if (statusCode != ApiCreator.InsertStatusCode.SUCCESS) {
          Messages.showErrorDialog(statusCode.getMessage(), AppIndexingBundle.message("app.indexing.code.insert.error.title"));
        }
      }
    }.execute();
  }
}