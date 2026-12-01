package de.patri.ck.clipperdbx.app;

import android.content.Context;
import com.android.volley.Cache;
import com.android.volley.Network;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.BasicNetwork;
import com.android.volley.toolbox.DiskBasedCache;
import com.android.volley.toolbox.HurlStack;

/**
 * Extension 1 – Volley-Singleton
 * Zentrale RequestQueue, einmal erzeugt und überall wiederverwendet.
 */
public class AppController {

  private static AppController sInstance;
  private RequestQueue mRequestQueue;
  private final Context mCtx;

  private AppController(Context context) {
    mCtx = context.getApplicationContext();
  }

  public static synchronized AppController getInstance(Context context) {
    if (sInstance == null) {
      sInstance = new AppController(context);
    }
    return sInstance;
  }

  public RequestQueue getRequestQueue() {
    if (mRequestQueue == null) {
      Cache cache = new DiskBasedCache(mCtx.getCacheDir(), Config.CACHE_SiZE);
      Network network = new BasicNetwork(new HurlStack());
      mRequestQueue = new RequestQueue(cache, network);
      mRequestQueue.start();
    }
    return mRequestQueue;
  }

  public <T> void addToRequestQueue(Request<T> req) {
    getRequestQueue().add(req);
  }

  public void cancelAll(Object tag) {
    if (mRequestQueue != null) {
      mRequestQueue.cancelAll(tag);
    }
  }
}
