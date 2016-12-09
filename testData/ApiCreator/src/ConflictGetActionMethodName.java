package com.example.creation;

import a.Action;

import android.app.Activity;

public class MainActivity extends Activity {
  <caret>

  public Action getIndexApiAction() {
    return new Action();
  }
}
