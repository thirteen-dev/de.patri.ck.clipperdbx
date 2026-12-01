package de.patri.ck.clipperdbx.fragmente;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;

import de.patri.ck.clipperdbx.app.Config;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import de.patri.ck.clipperdbx.R;
import de.patri.ck.clipperdbx.Main;

public class DashBoard extends Fragment {

  private WebView webView;
  private Bundle webViewBundle;
  
  private boolean loggedIn = true;
	  
  @Override
  public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

    View root = inflater.inflate(R.layout.dashboard, container, false);

    if(loggedIn) {
	  webView = root.findViewById(R.id.board);
	  webView.setWebViewClient(new WebViewClient());
	  if(webViewBundle == null) {
		webView.loadUrl("https://app.pfaucms.bplaced.net/dashboard");
	  } else {
		webView.restoreState(webViewBundle);
	  }
	} else {
	  ((Main) getActivity()).selectFragment(Config.APP_LOGiN);
    }

	return root;
  }
  
  @Override
  public void onPause() {
	super.onPause();
	webViewBundle = new Bundle();
	webView.saveState(webViewBundle);
  }

}