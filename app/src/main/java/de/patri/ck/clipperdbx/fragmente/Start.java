package de.patri.ck.clipperdbx.fragmente;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Type;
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
import de.patri.ck.clipperdbx.common.utils.pAppUtils;

public class Start extends Fragment implements SwipeRefreshLayout.OnRefreshListener {

  private static final String TAG      = "Start";
  private static final String ENDPOINT = Config.URL_API + "/clipper/last/104";

  ArrayList<Clipper> itemList;
  RecyclerView rv;
  ClipperItemAdapter clprAdapter;
  SwipeRefreshLayout swipeLayout;

  int numSpace  = 1;
  int numColumn = 4;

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
    View content = inflater.inflate(R.layout.fragment_start, container, false);

    swipeLayout = content.findViewById(R.id.swipeLayout);
    swipeLayout.setColorScheme(R.color.pink, R.color.gruen);
    swipeLayout.setOnRefreshListener(this);

    rv = content.findViewById(R.id.rv);
    rv.setHasFixedSize(true);

    itemList    = new ArrayList<>();
    clprAdapter = new ClipperItemAdapter(getContext(), itemList, clprListener);
    rv.setAdapter(clprAdapter);
    rv.setLayoutManager(new GridLayoutManager(getContext(), numColumn));
    rv.addItemDecoration(new RecyclerSpace(numSpace, numColumn));

    LayoutAnimationController controller =
      AnimationUtils.loadLayoutAnimation(getContext(), R.anim.layout_animation_fall_down);
    rv.setLayoutAnimation(controller);
    rv.scheduleLayoutAnimation();

    fetchData();
    return content;
  }

  private void fetchData() {
    if (!swipeLayout.isRefreshing()) swipeLayout.setRefreshing(true);

    // Extension 2: Bei fehlendem Netz sofort den Cache laden
    if (!NetworkUtils.isConnect(requireContext())) {
      loadFromCache();
      return;
    }

    // Extension 1: AppController-Singleton statt neue RequestQueue
    JsonObjectRequest req = new JsonObjectRequest(Request.Method.GET, ENDPOINT, null,
      response -> {
        String rawJson = response.toString();
        // Extension 2: Antwort im Cache speichern
        ClipperCache.getInstance(requireContext()).put(ENDPOINT, rawJson);
        parseAndShow(response);
      },
      error -> {
        pAppUtils.snack(getActivity(), getView(), "Kein Netz – lade gecachte Daten");
        loadFromCache();
      }
    );
    req.setTag(TAG);
    AppController.getInstance(requireContext()).addToRequestQueue(req);
  }

  /** Extension 2 – Offline-Fallback aus lokalem SQLite-Cache laden */
  private void loadFromCache() {
    String cached = ClipperCache.getInstance(requireContext()).get(ENDPOINT);
    if (cached != null) {
      try {
        parseAndShow(new JSONObject(cached));
      } catch (Exception e) {
        e.printStackTrace();
      }
    }
    swipeLayout.setRefreshing(false);
  }

  private void parseAndShow(JSONObject response) {
    itemList.clear();
    rv.setVisibility(View.VISIBLE);
    try {
      Gson gson = new Gson();
      Type listType = new TypeToken<ArrayList<Clipper>>(){}.getType();
      ArrayList<Clipper> parsed = gson.fromJson(response.getString("clipper"), listType);
      if (parsed != null) itemList.addAll(parsed);
    } catch (JSONException e) {
      e.printStackTrace();
    }
    clprAdapter.notifyDataSetChanged();
    swipeLayout.setRefreshing(false);
  }

  @Override public void onRefresh() { fetchData(); }

  @Override
  public void onStop() {
    super.onStop();
    AppController.getInstance(requireContext()).cancelAll(TAG);
  }
}
