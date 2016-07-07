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
package com.google.appindexing.actions;

import com.android.tools.analytics.UsageTracker;
import com.google.appindexing.api.ApiCreator;
import com.google.wireless.android.sdk.stats.AndroidStudioStats.AndroidStudioEvent;
import com.google.wireless.android.sdk.stats.AndroidStudioStats.AndroidStudioEvent.EventCategory;
import com.google.wireless.android.sdk.stats.AndroidStudioStats.AndroidStudioEvent.EventKind;
import com.intellij.codeInsight.intention.AbstractIntentionAction;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiFile;
import org.jetbrains.annotations.NotNull;

/**
 * An intention action to insert App Indexing API code.
 */
public class InsertApiCodeIntentionAction extends AbstractIntentionAction {
  @NotNull
  @Override
  public String getText() {
    //noinspection DialogTitleCapitalization
    return "Insert App Indexing API Code";
  }

  @Override
  public boolean startInWriteAction() {
    return true;
  }

  @Override
  public boolean isAvailable(@NotNull Project project, Editor editor, PsiFile file) {
    if (editor == null || file == null) {
      return false;
    }
    return ApiCreator.eligibleForInsertingAppIndexingApiCode(editor, file);
  }

  @Override
  public void invoke(@NotNull final Project project, Editor editor, PsiFile file) {
    if (editor != null && file != null) {
      UsageTracker.getInstance().log(AndroidStudioEvent.newBuilder()
                                       .setCategory(EventCategory.APP_INDEXING)
                                       .setKind(EventKind.APP_INDEXING_API_CODE_CREATED));

      ApiCreator creator = new ApiCreator(project, editor, file);
      creator.insertAppIndexingApiCodeForActivity();
    }
  }
}
