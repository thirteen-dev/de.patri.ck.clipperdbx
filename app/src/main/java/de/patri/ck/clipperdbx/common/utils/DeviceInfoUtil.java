package de.patri.ck.clipperdbx.common.utils;

import android.content.Context;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.WindowManager;

import de.patri.ck.clipperdbx.common.model.DisplayInfo;
import java.io.File;

public class DeviceInfoUtil {

  public static DisplayInfo getDisplayInfo(Context context) {
    WindowManager windowManager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
    DisplayMetrics metrics = new DisplayMetrics();
    Display display = windowManager.getDefaultDisplay();

    display.getRealMetrics(metrics);

    double widthInches = metrics.widthPixels / metrics.xdpi;
    double heightInches = metrics.heightPixels / metrics.ydpi;
    double diagonalInches = Math.sqrt(widthInches * widthInches + heightInches * heightInches);

    float refreshRate = display.getRefreshRate();

    return new DisplayInfo(metrics.density, metrics.densityDpi, metrics.widthPixels, metrics.heightPixels, diagonalInches, refreshRate);
  }
  
}