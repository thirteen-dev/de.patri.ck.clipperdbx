package de.patri.ck.clipperdbx;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;

import de.patri.ck.clipperdbx.app.Config;
import de.patri.ck.clipperdbx.common.listener.OnClipperSelectedListener;
import de.patri.ck.clipperdbx.common.utils.PermissionUtils;
import de.patri.ck.clipperdbx.common.utils.pAppUtils;
import de.patri.ck.clipperdbx.fragmente.*;

import androidx.core.app.ActivityCompat;

public class Main extends AppCompatActivity implements AppBarLayout.OnOffsetChangedListener, NavigationView.OnNavigationItemSelectedListener, OnClipperSelectedListener {

  CoordinatorLayout rootLayout;
  AppBarLayout appBarLayout;
  CollapsingToolbarLayout collapsingToolbar;
  Toolbar toolbar;
  DrawerLayout drawer;
  ActionBarDrawerToggle toggle;
  NavigationView nView;

  boolean fab_status = false;
  FloatingActionButton fabMenu, fabLogin, fabExit;

  private static long back_pressed;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
      
    super.onCreate(savedInstanceState);
    setContentView(R.layout.main);
    
    requestPermissions();
    getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.transparent));

    rootLayout = findViewById(R.id.rootLayout);

    appBarLayout = findViewById(R.id.appBar);
    appBarLayout.addOnOffsetChangedListener(this);

    collapsingToolbar = findViewById(R.id.collapsingToolbar);
    collapsingToolbar.setTitleEnabled(true);

    toolbar = findViewById(R.id.toolbar);
    setSupportActionBar(toolbar);

    ActionBar actionbar = getSupportActionBar();
    if(actionbar != null) {
      actionbar.setDisplayShowTitleEnabled(true);
      actionbar.setDisplayHomeAsUpEnabled(true);
      actionbar.setHomeButtonEnabled(true);
    }

    drawer = findViewById(R.id.drawer_layout);
    toggle = new ActionBarDrawerToggle(this, drawer, toolbar, R.string.open, R.string.close) {
      @Override
      public void onDrawerClosed(View view) { }
      @Override
      public void onDrawerOpened(View view) {
        invalidateOptionsMenu();
      }
    };
    toggle.setDrawerIndicatorEnabled(true);
    if(drawer != null) drawer.addDrawerListener(toggle);
    toggle.syncState();

    nView = findViewById(R.id.nav_view);
    nView.setNavigationItemSelectedListener(this);

    fabMenu  = findViewById(R.id.fab);
    fabLogin = findViewById(R.id.fabLogin);
    fabExit  = findViewById(R.id.fabExit);

    fabMenu.setOnClickListener(v -> {
      if(!fab_status) { expandFAB(); fab_status = true;  }
      else            { hideFAB();   fab_status = false; }
    });
    fabLogin.setOnClickListener(v -> selectFragment(Config.APP_LOGiN));
    fabExit.setOnClickListener(v -> {
      if(fab_status) { hideFAB(); fab_status = false; }
      finish();
    });

    if(savedInstanceState == null) {
      Fragment fragment = new Start();
      getSupportFragmentManager().beginTransaction().setCustomAnimations(R.anim.fade_in, R.anim.fade_out, R.anim.fade_in, R.anim.fade_out).disallowAddToBackStack().add(R.id.content_main, fragment, fragment.toString()).commit();
    }

    getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
      @Override
      public void handleOnBackPressed() {
        if(fab_status) {
          hideFAB(); fab_status = false; return;
        }
        if(drawer != null && drawer.isDrawerOpen(GravityCompat.START)) {
          drawer.closeDrawer(GravityCompat.START); return;
        }
        if(getSupportFragmentManager().getBackStackEntryCount() > 0) {
          getSupportFragmentManager().popBackStack(); return;
        }
        if(back_pressed + 2000 > System.currentTimeMillis()) {
          finish();
        } else {
          Toast.makeText(getApplicationContext(), "Nochmal zum Beenden!", Toast.LENGTH_SHORT).show();
          back_pressed = System.currentTimeMillis();
        }
      }
    });
  }

  private void requestPermissions() {
    boolean needRequest = PermissionUtils.requestPermissions(this);
    if(needRequest) {
      ActivityCompat.requestPermissions(this, Config.PERMISSIONS, Config.REQ_PERMS);
    }
  }

  @Override
  public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
    super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    if(requestCode == Config.REQ_PERMS && PermissionUtils.verifyPermissions(grantResults)) {
      Toast.makeText(this, getString(R.string.permission_available), Toast.LENGTH_SHORT).show();
    }
  }

  int scrollRange = -1;
  private CollapsingToolbarLayoutState state;
  private enum CollapsingToolbarLayoutState { EXPANDED, COLLAPSED, INTERMEDIATE }

  @Override
  public void onOffsetChanged(AppBarLayout appBarLayout, int verticalOffset) {
    if(scrollRange == -1) scrollRange = appBarLayout.getTotalScrollRange();
    if(verticalOffset == 0 || scrollRange + verticalOffset == 0) {
      if(state != CollapsingToolbarLayoutState.EXPANDED) {
        state = CollapsingToolbarLayoutState.EXPANDED;
      }
      collapsingToolbar.setExpandedTitleGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
      toggle.setDrawerIndicatorEnabled(true);
    } else if(Math.abs(verticalOffset) >= appBarLayout.getTotalScrollRange()) {
      if(state != CollapsingToolbarLayoutState.COLLAPSED) {
        state = CollapsingToolbarLayoutState.COLLAPSED;
        toggle.setDrawerIndicatorEnabled(true);
      }
    } else {
      if(state != CollapsingToolbarLayoutState.INTERMEDIATE) {
        state = CollapsingToolbarLayoutState.INTERMEDIATE;
        toggle.setDrawerIndicatorEnabled(false);
      }
    }
  }

  private Menu menu;

  @Override
  public boolean onCreateOptionsMenu(Menu menu) {
    this.menu = menu;
    getMenuInflater().inflate(R.menu.main, menu);
    zeigeMenu(R.id.action_suche, false);
    return true;
  }

  @Override
  public boolean onOptionsItemSelected(MenuItem item) {
    int id = item.getItemId();
    if(id == android.R.id.home) {
      if(drawer.isDrawerOpen(GravityCompat.START)) {
        drawer.closeDrawer(GravityCompat.START);
      } else {
        drawer.openDrawer(GravityCompat.START);
      }
      return true;
    }
    if(id == R.id.action_suche) {
      selectFragment(Config.APP_SUCHE);
      return true;
    }
    return super.onOptionsItemSelected(item);
  }

  public void zeigeMenu(int id, boolean action) {
    if(menu != null) {
      MenuItem item = menu.findItem(id);
      if(item != null) item.setVisible(action);
    }
  }

  @Override
  public boolean onNavigationItemSelected(@NonNull MenuItem item) {
    int selectedID = item.getItemId();
    if     (selectedID == R.id.nav_start)    selectFragment(Config.APP_START);
    else if(selectedID == R.id.nav_items)    selectFragment(Config.APP_CLPR);
    else if(selectedID == R.id.nav_sets)     selectFragment(Config.APP_SETS);
    else if(selectedID == R.id.nav_info)     selectFragment(Config.APP_INFO);
    else if(selectedID == R.id.nav_karte)    selectFragment(Config.APP_KARTE);
    else if(selectedID == R.id.nav_stats)    selectFragment(Config.APP_STATZ);
    else if(selectedID == R.id.nav_settings) startActivity(new Intent(this, Preferences.class));
    else if(selectedID == R.id.nav_exit)     finish();
    item.setCheckable(true);
    item.setChecked(true);
    drawer.closeDrawer(GravityCompat.START);
    return true;
  }

  public void selectFragment(int selectedID) {
    String subtitle   = null;
    Fragment fragment = null;

    if     (selectedID == Config.APP_START)  { fragment = new Start();          subtitle = Config.TITLE_START;  }
    else if(selectedID == Config.APP_CLPR)   { fragment = new ClipperItem();    subtitle = Config.TITLE_iTEMS;  }
    else if(selectedID == Config.APP_SETS)   { fragment = new ClipperSet();     subtitle = Config.TITLE_SETS;   }
    else if(selectedID == Config.APP_INFO)   { fragment = new DeviceInfo();     subtitle = Config.TITLE_INFO;   }
    else if(selectedID == Config.APP_LOGiN)  { fragment = new Login();          subtitle = Config.TITLE_LOGiN;  }
    else if(selectedID == Config.APP_DETAiL) { fragment = new ClipperDetails(); subtitle = Config.TITLE_DETAiL; }
    else if(selectedID == Config.APP_DASH)   { fragment = new DashBoard();      subtitle = Config.TITLE_DASH;   }
    else if(selectedID == Config.APP_KARTE)  { fragment = new ClipperKarte();   subtitle = Config.TITLE_KARTE;  }
    else if(selectedID == Config.APP_STATZ)  { fragment = new Statistik();      subtitle = Config.TITLE_STATZ;  }
    else if(selectedID == Config.APP_CONFiG) { startActivity(new Intent(this, Preferences.class)); return; }
    else if(selectedID == Config.APP_SUCHE)  { fragment = new Suche();          subtitle = Config.TITLE_SUCHE; zeigeMenu(R.id.action_suche, true); }

    if(fab_status) { hideFAB(); fab_status = false; }
    if(subtitle != null) setSubTitle(subtitle);
    if(fragment != null) selectFragment(fragment);
    else selectFragment(new Start());
  }

  public void selectFragment(Fragment fragment) {
    getSupportFragmentManager().beginTransaction().setCustomAnimations(R.anim.fade_in, R.anim.fade_out, R.anim.fade_in, R.anim.fade_out).addToBackStack(fragment.toString()).replace(R.id.content_main, fragment, fragment.toString()).commit();
  }

  public void setSubTitle(String subtitle) {
    collapsingToolbar = findViewById(R.id.collapsingToolbar);
    collapsingToolbar.setTitle(subtitle);
  }

  private void expandFAB() {
    FrameLayout.LayoutParams lExit  = (FrameLayout.LayoutParams) fabExit.getLayoutParams();
    FrameLayout.LayoutParams lLogin = (FrameLayout.LayoutParams) fabLogin.getLayoutParams();
    lExit.rightMargin   += (int)(fabExit.getWidth()  * 1.7);
    lExit.bottomMargin  += (int)(fabExit.getHeight() * 0.25);
    lLogin.rightMargin  += (int)(fabLogin.getWidth()  * 1.5);
    lLogin.bottomMargin += (int)(fabLogin.getHeight() * 1.5);
    fabExit.setLayoutParams(lExit);
    fabLogin.setLayoutParams(lLogin);
    fabExit.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fab1_show));
    fabLogin.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fab2_show));
    fabExit.setClickable(true);
    fabLogin.setClickable(true);
  }

  private void hideFAB() {
    FrameLayout.LayoutParams lExit  = (FrameLayout.LayoutParams) fabExit.getLayoutParams();
    FrameLayout.LayoutParams lLogin = (FrameLayout.LayoutParams) fabLogin.getLayoutParams();
    lExit.rightMargin  -= (int)(fabExit.getWidth()  * 1.7);
    lExit.bottomMargin -= (int)(fabExit.getHeight() * 0.25);
    lLogin.rightMargin  -= (int)(fabLogin.getWidth()  * 1.5);
    lLogin.bottomMargin -= (int)(fabLogin.getHeight() * 1.5);
    fabExit.setLayoutParams(lExit);
    fabLogin.setLayoutParams(lLogin);
    fabExit.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fab1_hide));
    fabLogin.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fab2_hide));
    fabExit.setClickable(false);
    fabLogin.setClickable(false);
  }

  @Override
  public void onClipperSelect(int _id) {
    Fragment csd = new ClipperDetails();
    Bundle args  = new Bundle();
    args.putInt("_id", _id);
    csd.setArguments(args);
    getSupportFragmentManager().beginTransaction().setReorderingAllowed(true).replace(R.id.content_main, csd).addToBackStack(null).commit();
  }

  @Override
  protected void onPostCreate(Bundle savedInstanceState) {
    super.onPostCreate(savedInstanceState);
    toggle.syncState();
  }

  @Override
  public void onConfigurationChanged(@NonNull Configuration newConfig) {
    super.onConfigurationChanged(newConfig);
    toggle.onConfigurationChanged(newConfig);
  }

  @Override
  public void onSaveInstanceState(@NonNull Bundle outState) {
    super.onSaveInstanceState(outState);
    outState.putString(Config.KEY_SET_ID, String.valueOf(fab_status));
  }

}