package de.patri.ck.clipperdbx.common.model;

import android.os.Build;

public class GeraetInfo {
  
  public final String hersteller = Build.MANUFACTURER;
  public final String modell = Build.MODEL;
  public final String brand = Build.BRAND;
  public final String device = Build.DEVICE;
  public final String hardware = Build.HARDWARE;

}