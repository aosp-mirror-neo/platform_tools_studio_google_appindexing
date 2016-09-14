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
import com.google.appindexing.ui.AppIndexingDialog;
import com.google.appindexing.icons.AppIndexingIcons;
import com.google.wireless.android.sdk.stats.AndroidStudioStats.AndroidStudioEvent;
import com.google.wireless.android.sdk.stats.AndroidStudioStats.AndroidStudioEvent.EventCategory;
import com.google.wireless.android.sdk.stats.AndroidStudioStats.AndroidStudioEvent.EventKind;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.project.Project;

public class ShowAppIndexingDialogAction extends AnAction {
  private static final String TITLE = "Firebase App Indexing Test";
  private static final String DESCRIPTION = "Test whether Google can index an app page";
  public ShowAppIndexingDialogAction() {
    super(TITLE, DESCRIPTION, AppIndexingIcons.FETCH_AS_GOOGLE);
  }

  @Override
  public void update(AnActionEvent e) {
    Project project = getEventProject(e);
    e.getPresentation().setEnabled(project != null);
  }

  @Override
  public void actionPerformed(AnActionEvent e) {
    Project project = getEventProject(e);
    if (project != null) {
      UsageTracker.getInstance().log(AndroidStudioEvent.newBuilder()
                                       .setCategory(EventCategory.APP_INDEXING)
                                       .setKind(EventKind.APP_INDEXING_API_CODE_CREATED));
      AppIndexingDialog dialog = new AppIndexingDialog(project);
      dialog.show();
    }
  }
}

