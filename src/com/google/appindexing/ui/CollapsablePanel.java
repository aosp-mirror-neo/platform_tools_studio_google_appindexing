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
package com.google.appindexing.ui;

import com.intellij.icons.AllIcons;
import com.intellij.ide.BrowserUtil;
import com.intellij.ui.HyperlinkAdapter;
import com.intellij.ui.components.JBLabel;
import com.intellij.util.ui.AsyncProcessIcon;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.event.HyperlinkEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Used in the app indexing checking error result panel. For each error we found, we use a collapsable panel to show
 * detailed error messages and possible actions that users can to for it.
 */
class CollapsablePanel {
  private JPanel myDetailsPanel;
  private JBLabel myDetailsDropDownIcon;
  private JBLabel myOverallStatusIcon;
  private JBLabel myOverallStatusMessageLabel;
  private JPanel myDetailsItemsPanel;
  private JTextPane myDetailedMessage;
  private JButton myButton;
  private JPanel rootPanel;
  private JTextPane myActionErrorMessagePane;
  private com.intellij.util.ui.AsyncProcessIcon myProcessIcon;

  public CollapsablePanel(@NotNull Icon icon, @NotNull String titleMessage, @NotNull String detailMessage) {
    myOverallStatusIcon.setIcon(icon);
    myDetailsDropDownIcon.setIcon(AllIcons.Nodes.TreeDownArrow);
    myOverallStatusMessageLabel.setText(titleMessage);
    myDetailedMessage.setText(detailMessage);

    CollapsingPanelClickListener clickListener = new CollapsingPanelClickListener();
    myDetailsDropDownIcon.addMouseListener(clickListener);
    myOverallStatusMessageLabel.addMouseListener(clickListener);
    myOverallStatusIcon.addMouseListener(clickListener);
    HyperlinkAdapter hyperlinkAdapter = new HyperlinkAdapter() {
      @Override
      protected void hyperlinkActivated(HyperlinkEvent e) {
        if (HyperlinkEvent.EventType.ACTIVATED.equals(e.getEventType())) {
          BrowserUtil.browse(e.getURL());
        }
      }
    };
    myDetailedMessage.addHyperlinkListener(hyperlinkAdapter);
    myActionErrorMessagePane.addHyperlinkListener(hyperlinkAdapter);
  }

  private void createUIComponents() {
    myProcessIcon = new AsyncProcessIcon("Open Developer Tool");
  }

  public void startLoading() {
    myButton.setEnabled(false);
    myProcessIcon.setVisible(true);
    myActionErrorMessagePane.setVisible(false);
  }

  public void stopLoading() {
    myButton.setEnabled(true);
    myProcessIcon.setVisible(false);
    myActionErrorMessagePane.setVisible(true);
  }

  private class CollapsingPanelClickListener extends MouseAdapter {

    @Override
    public void mouseClicked(MouseEvent e) {
      myDetailsItemsPanel.setVisible(!myDetailsItemsPanel.isVisible());
      if (myDetailsItemsPanel.isVisible()) {
        myDetailsDropDownIcon.setIcon(AllIcons.Nodes.TreeDownArrow);
      }
      else {
        myDetailsDropDownIcon.setIcon(AllIcons.Nodes.TreeRightArrow);
      }
    }
  }

  @NotNull
  JButton getButton() {
    return myButton;
  }

  @NotNull
  JPanel getRootPanel() {
    return rootPanel;
  }

  void setActionErrorMessage(@NotNull String actionErrorMessage) {
    myActionErrorMessagePane.setText(actionErrorMessage);
  }
}
