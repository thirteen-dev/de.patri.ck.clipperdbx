package de.patri.ck.clipperdbx.common.model;

public class DisplayInfo {
  
  public final float density;
  public final int densityDpi;
  public final int widthPx;
  public final int heightPx;
  public final double physicalSizeInches;
  public final float refreshRate;

  public DisplayInfo(float density, int densityDpi, int widthPx, int heightPx, double physicalSizeInches, float refreshRate) {
    this.density            = density;
    this.densityDpi         = densityDpi;
    this.widthPx            = widthPx;
    this.heightPx           = heightPx;
    this.physicalSizeInches = physicalSizeInches;
    this.refreshRate        = refreshRate;
  }
  
}