package com.example.creation;

import android.app.Activity;
import android.net.Uri;
import android.os.Bundle;

import com.google.firebase.appindexing.FirebaseUserActions;

public class MainActivity extends Activity {
  <caret>

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
  }

  @Override
  public void onStart() {
    super.onStart();
  }

  @Override
  public void onStop() {
    super.onStop();
    FirebaseUserActions.getInstance().end(getIndexApiAction());
  }
}
