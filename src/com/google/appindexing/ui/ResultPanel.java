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

import com.google.appindexing.fetchasgoogle.FetchAsGoogleTask;
import com.google.appindexing.util.AppIndexingBundle;
import com.intellij.icons.AllIcons;
import com.intellij.ui.HyperlinkLabel;
import com.intellij.ui.components.JBLabel;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Date;

/**
 * A binding class of Fetch as Google UI.
 * A instance should be created by either buildFromSuccessFetch with a FetchResponse or buildFromFailedFetch with an error message.
 */
public class ResultPanel extends JPanel {
  private JPanel myRootPanel;
  private JPanel myTitlePanel;
  private JPanel myDetailsPanel;
  private JSeparator mySeparator;
  private JPanel myLeftPanel;
  private JBLabel myDateLabel;
  private HyperlinkLabel myDeepLinkUrl;
  private JBLabel myPackageLabel;
  private JBLabel myDetailsDropDownIcon;
  private JBLabel myOverallStatusIcon;
  private JBLabel myOverallStatusMessageLabel;
  private JBLabel myAiaDropDownIcon;
  private JBLabel myDetailedStatusIcon;
  private JBLabel myDetailedMessageLabel;
  private JPanel myAiaItemsPanel;
  private HyperlinkLabel myLearnMore;
  private JPanel myDetailsItemsPanel;

  private ResultPanel(@NotNull FetchAsGoogleTask task, @NotNull String deepLink) {
    super(new BorderLayout());
    initializeTitle(task.getCreatedTime(), deepLink);
    myPackageLabel.setText(task.getPackageId());
    add(myRootPanel);
    fillPanelContent(task);
  }

  @NotNull
  public static ResultPanel buildPanelFromFetchTask(@NotNull FetchAsGoogleTask task, @NotNull String deepLink) {
    return new ResultPanel(task, deepLink);
  }

  private static void bind(@NotNull JLabel iconLabel, @NotNull JPanel jPanel, @NotNull JComponent... components) {
    ClickListener clickListener = new ClickListener(iconLabel, jPanel);
    for (JComponent component : components) {
      component.addMouseListener(clickListener);
    }
  }

  private void initializeTitle(@NotNull Date dateCreated, @NotNull String deepLink) {
    myDateLabel.setText(dateCreated.toString());
    myDeepLinkUrl.setHyperlinkText(deepLink);
    myDeepLinkUrl.setHyperlinkTarget(deepLink);
  }

  private void fillPanelContent(@NotNull FetchAsGoogleTask task) {
    if (task.getErrorCode() == null) {
      myOverallStatusIcon.setIcon(AllIcons.RunConfigurations.TestPassed);
      myOverallStatusMessageLabel.setText(AppIndexingBundle.message("app.indexing.fetch.as.google.test.SUCCESS"));
      myDetailedStatusIcon.setIcon(AllIcons.RunConfigurations.TestPassed);
      myDetailedMessageLabel.setText(AppIndexingBundle.message("app.indexing.fetch.as.google.test.see.result"));
      myLearnMore.setHyperlinkText(AppIndexingBundle.message("app.indexing.fetch.as.google.test.result.text"));
      myLearnMore.setHyperlinkTarget(task.getFetchResponse().getUrl());
    }
    else {
      myOverallStatusIcon.setIcon(AllIcons.RunConfigurations.TestError);
      myOverallStatusMessageLabel.setText(task.getErrorCode().name());
      myDetailedStatusIcon.setIcon(AllIcons.RunConfigurations.TestError);
      myDetailedMessageLabel.setText(task.getErrorCode().getMessage());
      myLearnMore.setHyperlinkText(AppIndexingBundle.message("app.indexing.fetch.as.google.test.learn.more"));
      myLearnMore.setHyperlinkTarget("https://g.co/AppIndexing/AndroidStudio");
    }

    myDetailsDropDownIcon.setIcon(AllIcons.Nodes.TreeDownArrow);
    bind(myDetailsDropDownIcon, myDetailsItemsPanel, myDetailsDropDownIcon, myOverallStatusMessageLabel, myOverallStatusIcon);
  }

  private static class ClickListener extends MouseAdapter {
    final JLabel myIconLabel;
    final JPanel myJPanel;

    ClickListener(@NotNull JLabel iconLabel, @NotNull JPanel jPanel) {
      myIconLabel = iconLabel;
      myJPanel = jPanel;
    }

    @Override
    public void mouseClicked(MouseEvent e) {
      myJPanel.setVisible(!myJPanel.isVisible());
      if (myJPanel.isVisible()) {
        myIconLabel.setIcon(AllIcons.Nodes.TreeDownArrow);
      }
      else {
        myIconLabel.setIcon(AllIcons.Nodes.TreeRightArrow);
      }
    }
  }
}