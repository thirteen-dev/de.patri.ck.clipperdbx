package de.patri.ck.clipperdbx.app;

import android.Manifest;
import android.os.Build;

public class Config {

  public static final String PREF_KEY_MAIL = "mail";
  public static final String PREF_KEY_USER = "user";
  public static final String PREF_KEY_PASS = "pass";
  public static final String PREF_LOGGEDIN = "loggedin";
  public static final String LOGIN_SUCCESS  = "success";

  public static final int REQ_PERMS = 13;
  public static final String[] PERMISSIONS = buildPermissions();

  private static String[] buildPermissions() {
    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      return new String[] { Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_PHONE_STATE };
    } else {
      return new String[] { Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.READ_PHONE_STATE };
    }
  }

  public static final int    CACHE_SiZE = 1024 * 1024 * 50;
  public static final String CACHE_DIR  = "/img_cache";
  public static final String DATA_DIR   = "data";

  public static final String TITLE_START  = "Startseite";
  public static final String TITLE_iTEMS  = "Einzelne";
  public static final String TITLE_PLATT  = "Platten";
  public static final String TITLE_SETS   = "Collection";
  public static final String TITLE_DETAiL = "Clipper Details";
  public static final String TITLE_CONFiG = "Einstellungen";
  public static final String TITLE_LOGiN  = "Login";
  public static final String TITLE_KARTE  = "Karte";
  public static final String TITLE_STATZ  = "Statistik";
  public static final String TITLE_DASH   = "Dashboard";
  public static final String TITLE_SUCHE  = "Suche";
  public static final String TITLE_INFO   = "Geräteinformationen";

  public static final int APP_START  =  0;
  public static final int APP_CLPR   =  1;
  public static final int APP_SETS   =  2;
  public static final int APP_DETAiL =  5;
  public static final int APP_CONFiG =  7;
  public static final int APP_LOGiN  =  8;
  public static final int APP_KARTE  =  9;
  public static final int APP_STATZ  = 10;
  public static final int APP_DASH   = 13;
  public static final int APP_SUCHE  = 14;
  public static final int APP_INFO   = 15;

  public static final String URL_BASE  = "https://pfaucms.bplaced.net";
  public static final String URL_IMG   = "https://pfaucms.bplaced.net/repo/img/clipper";
  public static final String URL_API   = "https://pfaucms.bplaced.net/api";
  public static final String URL_LOGIN = "https://pfaucms.bplaced.net/app/clipperdbx/login/";

  public static final String SHAREDPREFS  = "clipperdb";
  public static final String KEY_THEME    = "pref_key_theme";
  public static final String KEY_UPDATE   = "pref_key_update";
  public static final String KEY_PRiVACY  = "pref_key_privacy";
  public static final String KEY_TERMS    = "pref_key_terms";
  public static final String KEY_FAQ      = "pref_key_faq";
  public static final String KEY_SET_ID   = "set_id";

  public static final String SYS_RELEASE      = Build.VERSION.RELEASE;
  public static final int    SYS_SDKV         = Build.VERSION.SDK_INT;
  public static final String SYS_BOOTLOADER   = Build.BOOTLOADER;
  public static final String SYS_BRAND        = Build.BRAND;
  public static final String SYS_DEVICE       = Build.DEVICE;
  public static final String SYS_DISPLAY      = Build.DISPLAY;
  public static final String SYS_MANUFACTURER = Build.MANUFACTURER;
  public static final String SYS_MODEL        = Build.MODEL;
  public static final String SYS_PRODUCT      = Build.PRODUCT;
  
}