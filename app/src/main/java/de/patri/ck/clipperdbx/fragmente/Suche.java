package de.patri.ck.clipperdbx.fragmente;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.lang.reflect.Type;
import java.net.URLEncoder;
import java.util.ArrayList;

import de.patri.ck.clipperdbx.R;
import de.patri.ck.clipperdbx.adapter.ClipperItemAdapter;
import de.patri.ck.clipperdbx.app.AppController;
import de.patri.ck.clipperdbx.app.Config;
import de.patri.ck.clipperdbx.common.db.ClipperCache;
import de.patri.ck.clipperdbx.common.listener.OnClipperSelectedListener;
import de.patri.ck.clipperdbx.common.model.Clipper;
import de.patri.ck.clipperdbx.common.utils.NetworkUtils;
import de.patri.ck.clipperdbx.common.utils.RecyclerSpace;

/**
 * Extension 3 – Suchfunktion
 *
 * Sendet eine GET-Anfrage an:  _api/clipper/search/{query}
 *
 * Offline-Fallback: Suche im lokalen SQLite-Cache (einfaches String-Matching
 * auf dem zuletzt gecachten JSON aller Sets/Items).
 *
 * Layout: fragment_suche.xml (muss angelegt werden – Hinweis im Kommentar unten)
 */
public class Suche extends Fragment {

  private static final String TAG      = "Suche";
  private static final int    NUM_COL  = 4;
  private static final int    NUM_SPC  = 1;

  private EditText              etQuery;
  private TextView              tvHint;
  private RecyclerView          rv;
  private ClipperItemAdapter    adapter;
  private ArrayList<Clipper>    itemList;

  private OnClipperSelectedListener clprListener;

  @Override
  public void onAttach(@NonNull Context context) {
    super.onAttach(context);
    if (context instanceof OnClipperSelectedListener) {
      clprListener = (OnClipperSelectedListener) context;
    } else {
      throw new RuntimeException(context + " muss OnClipperSelectedListener implementieren");
    }
  }

  @Override
  public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
    View root = inflater.inflate(R.layout.fragment_suche, container, false);

    etQuery = root.findViewById(R.id.etSuche);
    tvHint  = root.findViewById(R.id.tvSucheHint);
    rv      = root.findViewById(R.id.rv);

    itemList = new ArrayList<>();
    adapter  = new ClipperItemAdapter(getContext(), itemList, clprListener);
    rv.setAdapter(adapter);
    rv.setLayoutManager(new GridLayoutManager(getContext(), NUM_COL));
    rv.addItemDecoration(new RecyclerSpace(NUM_SPC, NUM_COL));
    rv.setHasFixedSize(false);

    LayoutAnimationController controller =
      AnimationUtils.loadLayoutAnimation(getContext(), R.anim.layout_animation_fall_down);
    rv.setLayoutAnimation(controller);

    ImageButton btnSuche = root.findViewById(R.id.btnSuche);
    btnSuche.setOnClickListener(v -> startSearch());

    // Suche auch über IME-Action "Suchen" auf der Tastatur auslösen
    etQuery.setOnEditorActionListener((v, actionId, event) -> {
      if (actionId == EditorInfo.IME_ACTION_SEARCH) {
        startSearch();
        return true;
      }
      return false;
    });

    // Hinweis ausblenden sobald Eingabe beginnt
    etQuery.addTextChangedListener(new TextWatcher() {
      @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
      @Override public void onTextChanged(CharSequence s, int a, int b, int c)  {
        tvHint.setVisibility(s.length() > 0 ? View.GONE : View.VISIBLE);
      }
      @Override public void afterTextChanged(Editable s) {}
    });

    return root;
  }

  private void startSearch() {
    String query = etQuery.getText().toString().trim();
    if (query.isEmpty()) return;

    // Tastatur schließen
    InputMethodManager imm = (InputMethodManager)
      requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
    if (imm != null) imm.hideSoftInputFromWindow(etQuery.getWindowToken(), 0);

    tvHint.setVisibility(View.GONE);

    if (!NetworkUtils.isConnect(requireContext())) {
      searchInCache(query);
      return;
    }

    try {
      String encoded  = URLEncoder.encode(query, "UTF-8");
      String endpoint = Config.URL_API + "/clipper/search/" + encoded;

      JsonObjectRequest req = new JsonObjectRequest(Request.Method.GET, endpoint, null,
        response -> {
          // Antwort auch cachen
          ClipperCache.getInstance(requireContext()).put(endpoint, response.toString());
          showResults(response);
        },
        error -> searchInCache(query)   // Online-Fehler → lokaler Fallback
      );
      req.setTag(TAG);
      AppController.getInstance(requireContext()).addToRequestQueue(req);

    } catch (UnsupportedEncodingException e) {
      e.printStackTrace();
    }
  }

  /**
   * Extension 2+3: Offline-Suche im gecachten JSON aller bekannten Endpoints.
   * Filtert Items deren Name den Suchbegriff enthält (case-insensitive).
   */
  private void searchInCache(String query) {
    itemList.clear();
    String lowerQuery = query.toLowerCase();

    // Bekannte Endpoints durchsuchen
    String[] knownEndpoints = {
      Config.URL_API + "/clipper/last/104",
      Config.URL_API + "/clipper/sets/"
    };

    Gson gson = new Gson();
    Type listType = new TypeToken<ArrayList<Clipper>>(){}.getType();

    for (String ep : knownEndpoints) {
      String cached = ClipperCache.getInstance(requireContext()).get(ep);
      if (cached == null) continue;
      try {
        JSONObject json = new JSONObject(cached);
        ArrayList<Clipper> all = gson.fromJson(json.getString("clipper"), listType);
        if (all == null) continue;
        for (Clipper c : all) {
          if (c.getName() != null && c.getName().toLowerCase().contains(lowerQuery)) {
            itemList.add(c);
          }
        }
      } catch (Exception e) { e.printStackTrace(); }
    }

    adapter.notifyDataSetChanged();
    rv.scheduleLayoutAnimation();
    tvHint.setText(itemList.isEmpty()
      ? "Keine Ergebnisse für \"" + query + "\""
      : itemList.size() + " Ergebnis(se)");
    tvHint.setVisibility(View.VISIBLE);
  }

  private void showResults(JSONObject response) {
    itemList.clear();
    try {
      Gson gson = new Gson();
      Type listType = new TypeToken<ArrayList<Clipper>>(){}.getType();
      ArrayList<Clipper> parsed = gson.fromJson(response.getString("clipper"), listType);
      if (parsed != null) itemList.addAll(parsed);
    } catch (JSONException e) { e.printStackTrace(); }

    adapter.notifyDataSetChanged();
    rv.scheduleLayoutAnimation();
    tvHint.setText(itemList.isEmpty() ? "Keine Ergebnisse" : itemList.size() + " Ergebnis(se)");
    tvHint.setVisibility(View.VISIBLE);
  }

  @Override
  public void onStop() {
    super.onStop();
    AppController.getInstance(requireContext()).cancelAll(TAG);
  }
}
