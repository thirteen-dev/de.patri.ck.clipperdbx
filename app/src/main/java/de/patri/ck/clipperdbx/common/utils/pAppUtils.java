package de.patri.ck.clipperdbx.common.utils;

import android.app.Activity;
import android.app.Dialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.TypedArray;
import android.database.Cursor;
import android.graphics.Point;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;
import android.text.Html;
import android.text.SpannableStringBuilder;
import android.text.method.LinkMovementMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import com.google.android.material.snackbar.Snackbar;
import java.io.File;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import de.patri.ck.clipperdbx.Main;
import de.patri.ck.clipperdbx.R;
import de.patri.ck.clipperdbx.app.Config;
import de.patri.ck.clipperdbx.app.pApp;
import de.patri.ck.clipperdbx.common.provider.ClipperProvider;

public final class pAppUtils {

  private static final String TAG = "pAppUtils";
  private static Context context;

  public pAppUtils(Context context) {
    pAppUtils.context = context;
  }

  @SuppressWarnings("deprecation")
  public static boolean isNetworkConnected(Context context) {
    ConnectivityManager cm = (ConnectivityManager)
      context.getSystemService(Context.CONNECTIVITY_SERVICE);
    if (cm == null) return false;
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
      Network net = cm.getActiveNetwork();
      if (net == null) return false;
      NetworkCapabilities caps = cm.getNetworkCapabilities(net);
      return caps != null && (
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
      );
    } else {
      android.net.NetworkInfo info = cm.getActiveNetworkInfo();
      return info != null && info.isConnected();
    }
  }

  public static boolean isNumeric(String str) {
    try {
      Double.parseDouble(str);
      return true;
    } catch (NumberFormatException e) {
      return false;
    }
  }

  public String getDateTime() {
    SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
    return dateFormat.format(new Date());
  }

  public static void log2local(Exception e) {
    SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
    StringWriter sw = new StringWriter();
    e.printStackTrace(new PrintWriter(sw));
    FileUtil.writeFile(
      FileUtil.getExternalCacheDir() + File.separator + "_logcat_" + dateFormat.format(new Date()) + ".txt",
      sw.toString()
    );
  }

  public static String formatFileSize(long size) {
    double k = size / 1024.0;
    double m = k / 1024.0;
    double g = m / 1024.0;
    double t = g / 1024.0;
    DecimalFormat dec = new DecimalFormat("0.00");
    if (t > 1) return dec.format(t) + " TB";
    if (g > 1) return dec.format(g) + " GB";
    if (m > 1) return dec.format(m) + " MB";
    if (k > 1) return dec.format(k) + " KB";
    return dec.format(size) + " Bytes";
  }

  public static boolean isLollipop()    { return Build.VERSION.SDK_INT >= 21; }
  public static boolean isMarshmellow() { return Build.VERSION.SDK_INT >= 23; }
  public static boolean isNougat()      { return Build.VERSION.SDK_INT >= 24; }
  public static boolean isOreo()        { return Build.VERSION.SDK_INT >= 26; }
  public static boolean isPie()         { return Build.VERSION.SDK_INT >= 28; }
  public static boolean isRedVelvet()   { return Build.VERSION.SDK_INT >= 30; }
  public static boolean isTiramisu()    { return Build.VERSION.SDK_INT >= 33; }
  public static boolean isVanillaIce()  { return Build.VERSION.SDK_INT >= 35; }
  public static boolean isBaklava()     { return Build.VERSION.SDK_INT >= 36; }

  public static void snack(Context context, View view, String msg) {
    if (view == null) return;
    Snackbar snack = Snackbar.make(view, msg, Snackbar.LENGTH_LONG);
    View vSnack = snack.getView();
    vSnack.setBackgroundColor(ContextCompat.getColor(context, R.color.weiss));
    TextView tvSnack = vSnack.findViewById(com.google.android.material.R.id.snackbar_text);
    tvSnack.setTextColor(ContextCompat.getColor(context, R.color.black));
    snack.show();
  }

  public static int getStatusBarHeight(Activity context) {
    int result = 0;
    int resourceId = context.getResources().getIdentifier(
      "status_bar_height", "dimen", "android");
    if (resourceId > 0) {
      result = context.getResources().getDimensionPixelSize(resourceId);
    }
    return result;
  }

  public static int getToolbarHeight(Context context) {
    TypedArray styledAttributes = context.getTheme().obtainStyledAttributes(new int[]{android.R.attr.actionBarSize});
    int toolbarHeight = (int) styledAttributes.getDimension(0, 0);
    styledAttributes.recycle();
    return toolbarHeight;
  }

}