package de.patri.ck.clipperdbx;

import android.os.Bundle;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import androidx.appcompat.widget.Toolbar;
import de.patri.ck.clipperdbx.fragmente.Settings;

public class Preferences extends AppCompatActivity {
        
  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.settings);
    
    Toolbar toolbar = findViewById(R.id.toolbar_settings);
    setSupportActionBar(toolbar);
    if(getSupportActionBar() != null) {
      getSupportActionBar().setDisplayHomeAsUpEnabled(true);
      getSupportActionBar().setTitle(R.string.pref_screen_title);
    }
    if(savedInstanceState == null) {
      getSupportFragmentManager().beginTransaction().replace(R.id.settings_container, new Settings()).commit();
    }
  }

  @Override
  public boolean onSupportNavigateUp() {
    onBackPressed();
    return true;
  }

}