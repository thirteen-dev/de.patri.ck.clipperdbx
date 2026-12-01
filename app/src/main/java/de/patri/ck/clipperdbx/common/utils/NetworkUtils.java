package de.patri.ck.clipperdbx.common.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;

/**
 * Netzwerk-Hilfsmethoden. Verwendet ab API 23 die moderne NetworkCapabilities-API
 * anstelle der deprecated getActiveNetworkInfo()-Aufrufe.
 */
public class NetworkUtils {

  private NetworkUtils() {
    throw new UnsupportedOperationException("Util-Klasse – keine Instanzen erzeugen.");
  }

  public static boolean isConnect(Context context) {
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
      // Fallback für API < 23
      @SuppressWarnings("deprecation")
      android.net.NetworkInfo info = cm.getActiveNetworkInfo();
      return info != null && info.isConnected();
    }
  }

  public static boolean isConnectedWifi(Context context) {
    ConnectivityManager cm = (ConnectivityManager)
      context.getSystemService(Context.CONNECTIVITY_SERVICE);
    if (cm == null) return false;
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
      Network net = cm.getActiveNetwork();
      if (net == null) return false;
      NetworkCapabilities caps = cm.getNetworkCapabilities(net);
      return caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
    } else {
      @SuppressWarnings("deprecation")
      android.net.NetworkInfo info = cm.getActiveNetworkInfo();
      return info != null && info.isConnected() &&
        info.getType() == ConnectivityManager.TYPE_WIFI;
    }
  }

  public static boolean isConnectedMobile(Context context) {
    ConnectivityManager cm = (ConnectivityManager)
      context.getSystemService(Context.CONNECTIVITY_SERVICE);
    if (cm == null) return false;
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
      Network net = cm.getActiveNetwork();
      if (net == null) return false;
      NetworkCapabilities caps = cm.getNetworkCapabilities(net);
      return caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR);
    } else {
      @SuppressWarnings("deprecation")
      android.net.NetworkInfo info = cm.getActiveNetworkInfo();
      return info != null && info.isConnected() &&
        info.getType() == ConnectivityManager.TYPE_MOBILE;
    }
  }
}
