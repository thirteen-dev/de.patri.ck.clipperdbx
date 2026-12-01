package de.patri.ck.clipperdbx.common.model;

import android.os.Build;

import java.io.File;

public class SystemInfo {
  
  public final String androidVersion = Build.VERSION.RELEASE;
  public final int apiLevel = Build.VERSION.SDK_INT;
  public final String bootloader = Build.BOOTLOADER;
  public final boolean isRooted;

  public SystemInfo() {
    this.isRooted = checkRoot();
  }

  private boolean checkRoot() {
    String[] paths = {
      "/system/app/Superuser.apk", "/sbin/su", "/system/bin/su",
      "/system/xbin/su", "/data/local/xbin/su", "/data/local/bin/su",
      "/system/sd/xbin/su", "/system/bin/failsafe/su", "/data/local/su",
      "/su/bin/su"
    };
    for(String path : paths) {
      if(new File(path).exists()) return true;
    }
    String tags = Build.TAGS;
    return tags != null && tags.contains("test-keys");
  }

}