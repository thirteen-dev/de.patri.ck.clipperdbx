package de.patri.ck.clipperdbx.fragmente;

import android.view.View;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.LayoutAnimationController;
import android.view.animation.AnimationUtils;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import de.patri.ck.clipperdbx.Main;
import de.patri.ck.clipperdbx.R;
import de.patri.ck.clipperdbx.app.Config;
import de.patri.ck.clipperdbx.common.utils.pAppUtils;

public class ClipperKarte extends Fragment {
	
  private String mapURL = "https://www.google.com/maps/d/embed?mid=1B-KlmQ13CD6f3ri6bJdQAG13nQHFc-E&ehbc=2E312F";
  
  @Override
  public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
		
	View v = inflater.inflate(R.layout.fragment_karte, container, false);
	if(mapURL != null) {
	  WebView wv = v.findViewById(R.id.karte);
	  wv.getSettings().setJavaScriptEnabled(true);
	  wv.setWebViewClient(new MapWebClient());
	  wv.loadUrl(mapURL);
	}
	return v;
  }
	
  public void updateUrl(String url) {
	mapURL = url;
	WebView wv = getView().findViewById(R.id.karte);
	wv.getSettings().setJavaScriptEnabled(true);
	wv.loadUrl(url);
  }
	
  private class MapWebClient extends WebViewClient {
	@Override
	public boolean shouldOverrideUrlLoading(WebView view, String url) {
	  return false;
	}
  }

}