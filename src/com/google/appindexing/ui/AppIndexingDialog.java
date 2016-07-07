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

import com.android.tools.analytics.UsageTracker;
import com.android.tools.swing.util.FormScalingUtil;
import com.google.api.client.util.Lists;
import com.google.appindexing.fetchasgoogle.FetchAsGoogleClient;
import com.google.appindexing.fetchasgoogle.FetchAsGoogleTask;
import com.google.appindexing.fetchasgoogle.SupportedLanguage;
import com.google.appindexing.util.DeepLinkUtils;
import com.google.appindexing.util.ManifestUtils;
import com.google.gct.login.GoogleLogin;
import com.google.gct.login.IGoogleLoginCompletedCallback;
import com.google.wireless.android.sdk.stats.AndroidStudioStats.AndroidStudioEvent;
import com.google.wireless.android.sdk.stats.AndroidStudioStats.AndroidStudioEvent.EventCategory;
import com.google.wireless.android.sdk.stats.AndroidStudioStats.AndroidStudioEvent.EventKind;
import com.intellij.icons.AllIcons;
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
import com.intellij.ui.ComboboxSpeedSearch;
import com.intellij.ui.ListCellRendererWrapper;
import com.intellij.ui.SortedComboBoxModel;
import com.intellij.ui.TextFieldWithHistory;
import com.intellij.ui.components.JBTextField;
import org.jetbrains.android.facet.AndroidFacet;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxEditor;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.URI;
import java.util.Comparator;
import java.util.List;

import static com.google.appindexing.fetchasgoogle.SupportedLanguage.Language;

/**
 * A dialog which setup config and start a Fetch as Google task.
 */
public class AppIndexingDialog extends DialogWrapper {
  private static final String DIALOG_TITLE = "Google App Indexing Test";

  private static final String MODULE_NOT_SPECIFIED_WARNING = "Module not provided";
  private static final String DEEP_LINK_NOT_SPECIFIED_WARNING = "URL not provided";
  private static final String LANGUAGE_NOT_SPECIFIED_WARNING = "Language not provided";
  private static final String NO_LOGIN_WARNING = "Sign in with your Google account to test App Indexing";
  private static final Logger getLog() { return Logger.getInstance(FetchAsGoogleTask.class); }

  private JComboBox myLanguageComboBox;
  private JPanel myPanel;
  private JComboBox myModulesComboBox;
  private JLabel myWarningLabel;
  private JButton myLoginButton;
  private TextFieldWithHistory myDeepLinkInputField;
  private JPanel myWarningPanel;
  private JLabel myWarningTitle;

  private final SortedComboBoxModel<Module> myModules = new SortedComboBoxModel<Module>(
    new Comparator<Module>() {
      @Override
      public int compare(final Module module, final Module module1) {
        return module.getName().compareToIgnoreCase(module1.getName());
      }
    });
  private final SortedComboBoxModel<Language> myLanguages = new SortedComboBoxModel<Language>(
    new Comparator<Language>() {
      @Override
      public int compare(final Language language0, final Language language1) {
        return language0.getName().compareTo(language1.getName());
      }
    });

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
    myModulesComboBox.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        myDeepLinkInputField.setHistory(getDeepLinks());
      }
    });

    myDeepLinkInputField.setEditor(new MyComboBoxEditor());
    myDeepLinkInputField.setHistorySize(-1);
    myDeepLinkInputField.setHistory(getDeepLinks());

    new ComboboxSpeedSearch(myLanguageComboBox){
      @Override
      protected String getElementText(Object element) {
        if (element instanceof Language){
          return ((Language)element).getDisplayName();
        } else if (element == null) {
          return "<no language>";
        }
        return super.getElementText(element);
      }
    };
    myLanguages.addAll(SupportedLanguage.getSupportedLanguage());
    myLanguageComboBox.setModel(myLanguages);
    myLanguageComboBox.setSelectedIndex(0);
    myLanguageComboBox.setRenderer(new ListCellRendererWrapper<Language>() {
      @Override
      public void customize(final JList list, final Language value, final int index, final boolean selected, final boolean hasFocus) {
        if (value != null) {
          setText(value.getDisplayName());
        }
        else {
          setText("<no language>");
        }
      }
    });
    myLanguageComboBox.setSelectedItem(SupportedLanguage.getDefaultLanguage());

    myLoginButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        try {
          myLoginButton.setEnabled(false);
          GoogleLogin.promptToLogIn(null, new IGoogleLoginCompletedCallback() {
            @Override
            public void onLoginCompleted() {
              ApplicationManager.getApplication().invokeLater(new Runnable() {
                @Override
                public void run() {
                  verifyInput();
                }
              }, ModalityState.any());
            }
          });
        }
        catch (Exception ex) {
          getLog().warn("Login fail", ex);
        }
      }
    });

    myWarningTitle.setIcon(AllIcons.General.BalloonError);
    myWarningTitle.setFont(myWarningTitle.getFont().deriveFont(Font.BOLD));
    myWarningPanel.setVisible(false); // Hide warning message in default

    doValidate();
  }

  private static boolean isModuleAccepted(@NotNull Module module) {
    AndroidFacet facet = AndroidFacet.getInstance(module);
    if (facet == null) {
      return false;
    }

    return !facet.isLibraryProject();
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
                                                    (Language) myLanguageComboBox.getSelectedItem());
        UsageTracker.getInstance().log(AndroidStudioEvent.newBuilder()
                                         .setCategory(EventCategory.APP_INDEXING)
                                         .setKind(EventKind.APP_INDEXING_START_FEAG_TASK));

        ApplicationManager.getApplication().executeOnPooledThread(task);
        super.doOKAction();
      } catch (FetchAsGoogleClient.FetchAsGoogleException ex) {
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
    try {
      //TODO: Replace this link with a more targeted help page when it's available.
      Desktop.getDesktop().browse(new URI("http://g.co/appindexing"));
    } catch (Exception e) {
      e.printStackTrace();
      getLog().warn(e);
    }
  }

  private boolean verifyInput() {
    myWarningLabel.setText("");
    myLoginButton.setVisible(false);
    myWarningPanel.setVisible(false);
    if (myModules.getSelectedItem() == null) {
      myWarningLabel.setText(MODULE_NOT_SPECIFIED_WARNING);
      myWarningPanel.setVisible(true);
      return false;
    }
    if (myDeepLinkInputField.getText().isEmpty()) {
      myWarningLabel.setText(DEEP_LINK_NOT_SPECIFIED_WARNING);
      myWarningPanel.setVisible(true);
      return false;
    }
    if (myLanguageComboBox.getSelectedItem() == null) {
      myWarningLabel.setText(LANGUAGE_NOT_SPECIFIED_WARNING);
      myWarningPanel.setVisible(true);
      return false;
    }
    if (!GoogleLogin.getInstance().isLoggedIn()) {
      myWarningLabel.setText(NO_LOGIN_WARNING);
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
