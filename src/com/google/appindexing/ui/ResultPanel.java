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

import com.google.api.client.util.Base64;
import com.google.api.services.fetchasgoogle_pa.model.AppIndexingApiData;
import com.google.api.services.fetchasgoogle_pa.model.FetchResponse;
import com.google.api.services.fetchasgoogle_pa.model.ReferencedResource;
import com.google.appindexing.fetchasgoogle.SupportedLanguage;
import com.google.common.base.Ascii;
import com.google.common.collect.Lists;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.intellij.icons.AllIcons;
import com.intellij.ui.HyperlinkLabel;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBScrollPane;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.imageio.ImageIO;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Date;
import java.util.List;

/**
 * A binding class of Fetch as Google UI.
 * A instance should be created by either buildFromSuccessFetch with a FetchResponse or buildFromFailedFetch with an error message.
 */
public class ResultPanel extends JPanel {
  private JPanel myRootPanel;
  private JPanel myBlockedResourcesPanel;
  private JPanel myTitlePanel;
  private JPanel myDetailsPanel;
  private JSeparator mySeparator;
  private JPanel myScreenshotPanel;
  private JPanel myLeftPanel;
  private JBLabel myDateLabel;
  private HyperlinkLabel myDeepLinkUrl;
  private JBLabel myLanguageLabel;
  private JBLabel myBlockedResourcesDropDownIcon;
  private JBLabel myBlockedResourcesCountLabel;
  private JPanel myBlockedResourcesDetailsPanel;
  private JBLabel myBlockedResourcesIcon;
  private HyperlinkLabel myBlockedResourcesLearnMore;
  private JPanel myBlockedResourcesItemsPanel;
  private JBLabel myDetailsDropDownIcon;
  private JBLabel myDetailsStatusIcon;
  private JBLabel myDetailsMessageLabel;
  private JBLabel myAiaDropDownIcon;
  private JBLabel myAiaStatusIcon;
  private JBLabel myAiaMessageLabel;
  private JBLabel myCrawlerStatusIcon;
  private JBLabel myCrawlerMessageLabel;
  private JPanel myAiaItemsPanel;
  private JBLabel myAiaTitleLabel;
  private HyperlinkLabel myAiaAppUriLabel;
  private HyperlinkLabel myAiaWebUrlLabel;
  private HyperlinkLabel myCrawlerLearnMore;
  private JPanel myDetailsItemsPanel;
  private JBLabel myBlockedResourcesMessageLabel;
  private JBScrollPane myScreenshotScrollPane;
  private JBLabel myScreenshotLabel;

  private ResultPanel(@NotNull Date dateCreated, @NotNull String deepLink, @NotNull SupportedLanguage.Language language) {
    super(new BorderLayout());
    initializeTitle(dateCreated, deepLink, language);
    add(myRootPanel);
  }

  public static ResultPanel buildFromSuccessFetch(@NotNull Date dateCreated,
                                                  @NotNull String deepLink,
                                                  @NotNull SupportedLanguage.Language language,
                                                  @NotNull FetchResponse response) {
    ResultPanel panel = new ResultPanel(dateCreated, deepLink, language);
    FetchAsGoogleResult result = new FetchAsGoogleResult(deepLink, response);
    panel.initializeDetailsPanel(response.getAppIndexingApiData(), result);
    panel.initializeBlockedResources(getBlockedResources(response));
    Icon screenshot = getScreenshot(response);
    if (screenshot != null) {
      panel.initializeScreenShot(screenshot);
    }
    else {
      panel.myScreenshotPanel.setVisible(false);
    }
    return panel;
  }

  public static ResultPanel buildFromFailedFetch(@NotNull Date dateCreated,
                                                 @NotNull String deepLink,
                                                 @NotNull SupportedLanguage.Language language,
                                                 @NotNull String message) {
    ResultPanel panel = new ResultPanel(dateCreated, deepLink, language);
    FetchAsGoogleResult result = new FetchAsGoogleResult(message);
    panel.initializeDetailsPanel(null, result);
    panel.initializeBlockedResources(null);
    panel.myScreenshotPanel.setVisible(false);
    return panel;
  }

  private static List<String> parseResources(@Nullable List<ReferencedResource> resources) {
    List<String> urls = Lists.newArrayList();
    if (resources == null) {
      return urls;
    }
    for (ReferencedResource r : resources) {
      byte[] arr = Base64.decodeBase64(r.getResponse());
      String crawlerResponse = new String(arr);
      JsonElement json = new JsonParser().parse(crawlerResponse);
      if (json instanceof JsonObject) {
        JsonElement url = ((JsonObject)json).get("url");
        if (url != null) {
          urls.add(url.getAsString());
        }
      }
    }
    return urls;
  }

  @NotNull
  private static Icon getIcon(Result result) {
    switch (result) {
      case OK:
        return AllIcons.RunConfigurations.TestPassed;
      case WARNING:
        return AllIcons.RunConfigurations.TestFailed;
      default:
        return AllIcons.RunConfigurations.TestError;
    }
  }

  private static void bind(@NotNull JLabel iconLabel, @NotNull JPanel jPanel, @NotNull JComponent... components) {
    ClickListener clickListener = new ClickListener(iconLabel, jPanel);
    for (JComponent component : components) {
      component.addMouseListener(clickListener);
    }
  }

  @NotNull
  private static List<ReferencedResource> getBlockedResources(@NotNull FetchResponse response) {
    List<ReferencedResource> ret = Lists.newArrayList();
    if (response.getReferencedResource() != null) {
      for (ReferencedResource r : response.getReferencedResource()) {
        if (!r.getFetchStatus().equals("FETCHED")) {
          ret.add(r);
        }
      }
    }
    return ret;
  }

  @Nullable
  private static Icon getScreenshot(FetchResponse response) {
    if (response.getScreenshotData() == null) {
      return null;
    }
    try {
      return new ImageIcon(ImageIO.read(new ByteArrayInputStream(response.decodeScreenshotData())));
    }
    catch (IOException e) {
      return null;
    }
  }

  private void initializeTitle(@NotNull Date dateCreated, @NotNull String deepLink, @NotNull SupportedLanguage.Language language) {
    myDateLabel.setText(dateCreated.toString());
    myDeepLinkUrl.setHyperlinkText(deepLink);
    myDeepLinkUrl.setHyperlinkTarget(deepLink);
    myLanguageLabel.setText(language.getName());
  }

  private void initializeDetailsPanel(@Nullable AppIndexingApiData aiaData, @NotNull FetchAsGoogleResult result) {
    myDetailsStatusIcon.setIcon(getIcon(result.getOverallResult()));
    myDetailsMessageLabel.setText(result.getOverallMessage());
    myCrawlerStatusIcon.setIcon(getIcon(result.getCrawlResult()));
    myCrawlerMessageLabel.setText(result.getCrawlMessage());
    myCrawlerLearnMore.setHyperlinkText("Learn more");
    myCrawlerLearnMore.setHyperlinkTarget("https://g.co/AppIndexing/AndroidStudio");
    myAiaStatusIcon.setIcon(getIcon(result.getAiaResult()));
    myAiaMessageLabel.setText(result.getAiaMessage());
    if (aiaData != null) {
      myAiaTitleLabel.setText(aiaData.getTitle());
      myAiaAppUriLabel.setHyperlinkTarget(aiaData.getAppUri());
      myAiaAppUriLabel.setHyperlinkText(aiaData.getAppUri());
      myAiaWebUrlLabel.setHyperlinkTarget(aiaData.getWebUrl());
      myAiaWebUrlLabel.setHyperlinkText(aiaData.getWebUrl());
      myAiaDropDownIcon.setIcon(AllIcons.Nodes.TreeDownArrow);
      bind(myAiaDropDownIcon, myAiaItemsPanel, myAiaDropDownIcon, myAiaMessageLabel, myAiaStatusIcon);
    }
    else {
      Dimension d = new Dimension(AllIcons.Nodes.TreeDownArrow.getIconWidth(), AllIcons.Nodes.TreeDownArrow.getIconHeight());
      myAiaDropDownIcon.setPreferredSize(d);
      myAiaItemsPanel.setVisible(false);
    }

    myDetailsDropDownIcon.setIcon(AllIcons.Nodes.TreeDownArrow);
    bind(myDetailsDropDownIcon, myDetailsItemsPanel, myDetailsDropDownIcon, myDetailsMessageLabel, myDetailsStatusIcon);
  }

  private void initializeBlockedResources(@Nullable List<ReferencedResource> resources) {
    List<String> urls = parseResources(resources);
    if (urls.isEmpty()) {
      mySeparator.setVisible(false);
      myBlockedResourcesPanel.setVisible(false);
      return;
    }

    myBlockedResourcesCountLabel.setText(String.format("%d blocked", urls.size()));
    myBlockedResourcesDropDownIcon.setIcon(AllIcons.Nodes.TreeDownArrow);
    myBlockedResourcesIcon.setIcon(AllIcons.RunConfigurations.TestTerminated);
    myBlockedResourcesLearnMore.setHyperlinkTarget("https://g.co/AppIndexing/AndroidStudio");
    myBlockedResourcesLearnMore.setHyperlinkText("Learn more");

    GridLayout gridLayout = new GridLayout(urls.size(), 1, 0, 5);
    myBlockedResourcesItemsPanel.setLayout(gridLayout);
    for (String url : urls) {
      String text = Ascii.truncate(url, 80, "...");
      HyperlinkLabel link = new HyperlinkLabel(text);
      link.setHyperlinkTarget(url);
      myBlockedResourcesItemsPanel.add(link);
    }

    bind(myBlockedResourcesDropDownIcon, myBlockedResourcesDetailsPanel, myBlockedResourcesMessageLabel, myBlockedResourcesDropDownIcon,
         myBlockedResourcesIcon);
  }

  public void initializeScreenShot(@NotNull Icon screenShot) {
    myScreenshotLabel.setPreferredSize(new Dimension(screenShot.getIconWidth(), screenShot.getIconHeight()));
    myScreenshotLabel.setIcon(screenShot);
  }

  enum Result {
    UNKNOWN, OK, WARNING, ERROR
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

  private static class FetchAsGoogleResult {
    @NotNull private Result myOverallResult;
    @NotNull private Result myCrawlResult;
    @NotNull private Result myAiaResult;

    @Nullable private String myOverallMessage;
    @Nullable private String myCrawlMessage;
    @Nullable private String myAiaMessage;

    public FetchAsGoogleResult(@NotNull String message) {
      myOverallResult = Result.ERROR;
      myCrawlResult = Result.ERROR;
      myAiaResult = Result.ERROR;
      myOverallMessage = message;
      myCrawlMessage = "Google can not index this page using Googlebot crawling";
      myAiaMessage = "Google can not index this page using the App Indexing API";
    }

    public FetchAsGoogleResult(@NotNull String deepLink, @NotNull FetchResponse response) {
      if (response.getAppIndexingApiData() != null) {
        AppIndexingApiData aiaData = response.getAppIndexingApiData();
        if (!match(deepLink, aiaData.getAppUri())) {
          myAiaResult = Result.WARNING;
          myAiaMessage = "The App URI below doesn't match the URL opened";
        }
        else if (aiaData.getTitle().isEmpty()) {
          myAiaResult = Result.WARNING;
          myAiaMessage = "Google can not index this page using the App Indexing API, because the title is empty";
        }
        else {
          myAiaResult = Result.OK;
          myAiaMessage = "Google can index this page using the App Indexing API";
        }
      }
      else {
        myAiaResult = Result.WARNING;
        myAiaMessage = "Google can not index this page using the App Indexing API";
      }

      if (getBlockedResources(response).isEmpty()) {
        myCrawlResult = Result.OK;
        myCrawlMessage = "Google can index this page using Googlebot crawling";
      }
      else {
        myCrawlResult = Result.WARNING;
        myCrawlMessage = "Google can index this page using Googlebot crawling but identified blocked resources";
      }

      if (myAiaResult == Result.OK && myCrawlResult == Result.OK) {
        myOverallResult = Result.OK;
        myOverallMessage = "Google can index this page";
      }
      else if (myAiaResult == Result.OK) {
        myOverallResult = Result.OK;
        myOverallMessage = "Google can index this page using one of the following methods";
        if (myCrawlResult == Result.ERROR) {
          myCrawlResult = Result.WARNING;
          myCrawlMessage = "Google still can not access the page content";
        }
      }
      else if (myCrawlResult == Result.OK) {
        myOverallResult = Result.OK;
        myOverallMessage = "Google can index this page using one of the following methods";
      }
      else if (myCrawlResult == Result.WARNING) {
        myOverallResult = Result.WARNING;
        myOverallMessage = "Google can partially index this page using one of the following methods";
      }
      else {
        myOverallResult = Result.ERROR;
        myOverallMessage = "Google can not index this page";
      }
    }

    private static boolean match(String deepLink, String appUri) {
      String[] arr1 = deepLink.split("\\W+");
      String[] arr2 = appUri.split("\\W+");
      int i = arr1.length - 1, j = arr2.length - 1;
      while (i >= 0 && j >= 0) {
        if (arr1[i].equalsIgnoreCase(arr2[j])) {
          i--;
          j--;
        }
        else {
          break;
        }
      }
      return i == -1;
    }

    @NotNull
    public Result getOverallResult() {
      return myOverallResult;
    }

    @NotNull
    public Result getCrawlResult() {
      return myCrawlResult;
    }

    @NotNull
    public Result getAiaResult() {
      return myAiaResult;
    }

    @Nullable
    public String getOverallMessage() {
      return myOverallMessage;
    }

    @Nullable
    public String getCrawlMessage() {
      return myCrawlMessage;
    }

    @Nullable
    public String getAiaMessage() {
      return myAiaMessage;
    }
  }
}
