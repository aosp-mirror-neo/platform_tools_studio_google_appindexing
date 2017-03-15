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

import com.android.tools.idea.assistant.AssistActionHandler;
import com.android.tools.idea.assistant.datamodel.ActionData;
import com.google.appindexing.ui.InsertApiCodeDialog;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;

/**
 * An action to insert App Indexing API code on the activity which is selected from the pop-up dialog.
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
    InsertApiCodeDialog dialog = new InsertApiCodeDialog(project);
    dialog.pack();
    dialog.show();
  }
}