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
import com.android.tools.idea.assistant.AssistActionHandler;
import com.android.tools.idea.assistant.datamodel.ActionData;
import com.android.tools.idea.stats.UsageTrackerUtils;
import com.google.appindexing.ui.AppIndexingDialog;
import com.google.wireless.android.sdk.stats.AndroidStudioEvent;
import com.google.wireless.android.sdk.stats.AndroidStudioEvent.EventCategory;
import com.google.wireless.android.sdk.stats.AndroidStudioEvent.EventKind;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;

public class ShowAppIndexingDialogAction implements AssistActionHandler {
  private static final String ACTION_KEY = "firebase_app_indexing.show_app_indexing_preview_dialog";

  @NotNull
  @Override
  public String getId() {
    return ACTION_KEY;
  }

  @Override
  public void handleAction(@NotNull ActionData actionData, @NotNull Project project) {
    UsageTracker.log(UsageTrackerUtils.withProjectId(
      AndroidStudioEvent.newBuilder()
       .setCategory(EventCategory.APP_INDEXING)
       .setKind(EventKind.APP_INDEXING_SHOW_FEAG_DIALOG),
      project));
    AppIndexingDialog dialog = new AppIndexingDialog(project);
    dialog.show();
  }
}

