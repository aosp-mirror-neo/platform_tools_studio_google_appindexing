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
package com.google.appindexing.ui;

import com.android.tools.adtui.util.FormScalingUtil;
import com.android.tools.analytics.UsageTracker;
import com.android.tools.idea.stats.UsageTrackerUtils;
import com.google.api.client.util.Lists;
import com.google.appindexing.fetchasgoogle.FetchAsGoogleClient;
import com.google.appindexing.fetchasgoogle.FetchAsGoogleTask;
import com.google.appindexing.util.AppIndexingBundle;
import com.google.appindexing.util.DeepLinkUtils;
import com.google.gct.login.GoogleLogin;
import com.google.urlassistant.util.ManifestUtils;
import com.google.wireless.android.sdk.stats.AndroidStudioEvent;
import com.google.wireless.android.sdk.stats.AndroidStudioEvent.EventCategory;
import com.google.wireless.android.sdk.stats.AndroidStudioEvent.EventKind;
import com.intellij.icons.AllIcons;
import com.intellij.ide.BrowserUtil;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ModalityState;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.module.Module;
import com.intellij.openapi.module.ModuleManager;
import com.intellij.openapi.module.ModuleType;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.ui.ValidationInfo;
import com.intellij.psi.xml.XmlFile;
import com.intellij.ui.ListCellRendererWrapper;
import com.intellij.ui.SortedComboBoxModel;
import com.intellij.ui.TextFieldWithHistory;
import com.intellij.ui.components.JBTextField;
import java.awt.Font;
import java.util.List;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.plaf.basic.BasicComboBoxEditor;
import org.jetbrains.android.facet.AndroidFacet;
import org.jetbrains.annotations.NotNull;

/**
 * A dialog which setup config and start a Fetch as Google task.
 */
public class AppIndexingDialog extends DialogWrapper {
  private static final String DIALOG_TITLE = "Firebase App Indexing Test";
  private static final String HELP_URL = "https://firebase.google.com/docs/app-indexing/android/test";

  private static Logger getLog() {
    return Logger.getInstance(FetchAsGoogleTask.class);
  }

  private JPanel myPanel;
  private JComboBox<Module> myModulesComboBox;
  private JLabel myWarningLabel;
  private JButton myLoginButton;
  private TextFieldWithHistory myDeepLinkInputField;
  private JPanel myWarningPanel;
  private JLabel myWarningTitle;
  private JRadioButton myBuildApkRadioButton;
  private JRadioButton myUseApkInPlayRadioButton;
  private JRadioButton myInstantAppApkRadioButton;

  private final SortedComboBoxModel<Module> myModules = new SortedComboBoxModel<>(
    (module, module1) -> module.getName().compareToIgnoreCase(module1.getName()));

  private Project myProject;

  public AppIndexingDialog(@NotNull Project project) {
    super(project);
    FormScalingUtil.scaleComponentTree(this.getClass(), myPanel);
    init();
    setTitle(DIALOG_TITLE);

    myProject = project;
    Module[] modules = ModuleManager.getInstance(project).getModules();
    for (Module module : modules) {
      if (isModuleAccepted(module)) {
        myModules.add(module);
      }
    }
    if (myModules.getSize() != 0) {
      myModules.setSelectedItem(myModules.getElementAt(0));
    }
    myModulesComboBox.setModel(myModules);
    myModulesComboBox.setRenderer(new ListCellRendererWrapper<Module>() {
      @Override
      public void customize(final JList list, final Module value, final int index, final boolean selected, final boolean hasFocus) {
        if (value != null) {
          setIcon(ModuleType.get(value).getIcon());
          setText(value.getName());
        }
        else {
          setText("<no module>");
        }
      }
    });
    myModulesComboBox.addActionListener(e -> myDeepLinkInputField.setHistory(getDeepLinks()));

    myDeepLinkInputField.setEditor(new MyComboBoxEditor());
    myDeepLinkInputField.setHistorySize(-1);
    myDeepLinkInputField.setHistory(getDeepLinks());

    myLoginButton.addActionListener(e -> {
      try {
        myLoginButton.setEnabled(false);
        GoogleLogin.getInstance().logIn(null,
                                        () -> ApplicationManager.getApplication().invokeLater(this::verifyInput, ModalityState.any()));
      }
      catch (Exception ex) {
        getLog().warn("Login fail", ex);
      }
    });

    myWarningTitle.setIcon(AllIcons.General.BalloonError);
    myWarningTitle.setFont(myWarningTitle.getFont().deriveFont(Font.BOLD));
    myWarningPanel.setVisible(false); // Hide warning message in default

    ButtonGroup group = new ButtonGroup();
    group.add(myBuildApkRadioButton);
    group.add(myUseApkInPlayRadioButton);
    group.add(myInstantAppApkRadioButton);
    doValidate();
  }

  static boolean isModuleAccepted(@NotNull Module module) {
    AndroidFacet facet = AndroidFacet.getInstance(module);
    return facet != null && facet.getConfiguration().isAppProject();
  }

  @Override
  protected JComponent createCenterPanel() {
    return myPanel;
  }

  @Override
  protected boolean postponeValidation() {
    return false;
  }

  @Override
  protected ValidationInfo doValidate() {
    setOKActionEnabled(verifyInput());
    return null;
  }

  @Override
  protected void doOKAction() {
    if (verifyInput()) {
      try {
        FetchAsGoogleTask task =
          FetchAsGoogleTask.createFetchAsGoogleTask(myProject, myModules.getSelectedItem(), myDeepLinkInputField.getText(),
                                                    myBuildApkRadioButton.isSelected(), myInstantAppApkRadioButton.isSelected()
                                                                                        ? FetchAsGoogleTask.RequestType.INSTANT_APP
                                                                                        : FetchAsGoogleTask.RequestType.APP_INDEXING);
        UsageTracker.log(UsageTrackerUtils.withProjectId(
          AndroidStudioEvent.newBuilder()
            .setCategory(EventCategory.APP_INDEXING)
            .setKind(EventKind.APP_INDEXING_START_FEAG_TASK),
          myProject));

        ApplicationManager.getApplication().executeOnPooledThread(task);
        super.doOKAction();
      }
      catch (FetchAsGoogleClient.FetchAsGoogleException ex) {
        // This should happen very unlikely.
        getLog().warn(ex);
      }
    }
  }

  @Override
  protected String getHelpId() {
    return "reference.dialogs.appindexing";
  }

  @Override
  protected void doHelpAction() {
    BrowserUtil.browse(HELP_URL);
  }

  private boolean verifyInput() {
    myWarningLabel.setText("");
    myLoginButton.setVisible(false);
    myWarningPanel.setVisible(false);
    if (myModules.getSelectedItem() == null) {
      myWarningLabel.setText(AppIndexingBundle.message("app.indexing.module.not.provided.warning.message"));
      myWarningPanel.setVisible(true);
      return false;
    }
    if (myDeepLinkInputField.getText().isEmpty()) {
      myWarningLabel.setText(AppIndexingBundle.message("app.indexing.url.not.provided"));
      myWarningPanel.setVisible(true);
      return false;
    }
    if (!GoogleLogin.getInstance().isLoggedIn()) {
      myWarningLabel.setText(AppIndexingBundle.message("app.indexing.login.warning.message"));
      myLoginButton.setVisible(true);
      myLoginButton.setEnabled(true);
      myWarningPanel.setVisible(true);
      return false;
    }
    return true;
  }

  @NotNull
  private List<String> getDeepLinks() {
    if (myProject.isInitialized()) {
      Module module = myModules.getSelectedItem();
      if (module != null) {
        XmlFile manifest = ManifestUtils.getAndroidManifestPsi(module);
        if (manifest != null && manifest.getRootTag() != null) {
          return DeepLinkUtils.getAllDeepLinks(manifest.getRootTag());
        }
      }
    }
    return Lists.newArrayList();
  }

  static class MyComboBoxEditor extends BasicComboBoxEditor {
    private static final String HINT_MESSAGE = "Specify the URL to test";

    @Override
    protected JTextField createEditorComponent() {
      JBTextField editor = new JBTextField();
      editor.setBorder(null);
      editor.getEmptyText().setText(HINT_MESSAGE);
      return editor;
    }
  }
}
