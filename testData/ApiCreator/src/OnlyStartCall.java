package com.example.creation;

import android.app.Activity;
import android.net.Uri;
import android.os.Bundle;

import com.google.firebase.appindexing.FirebaseAppIndex;
import com.google.firebase.appindexing.FirebaseUserActions;
import com.google.firebase.appindexing.Indexable;

public class MainActivity extends Activity {
  <caret>

  @Override
  public void onStart() {
    super.onStart();
    FirebaseUserActions.getInstance().start(getIndexApiAction());
  }

  @Override
  public void onStop() {
    super.onStop();
  }

  public Action getIndexApiAction() {
    return Actions.newView("Main", "http://www.hello.com/main");
  }
}
