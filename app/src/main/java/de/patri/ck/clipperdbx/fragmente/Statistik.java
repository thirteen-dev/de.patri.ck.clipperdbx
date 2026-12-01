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

import de.patri.ck.clipperdbx.common.model.Statz;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.util.ArrayList;

import de.patri.ck.clipperdbx.R;
import de.patri.ck.clipperdbx.adapter.StatzAdapter;
import de.patri.ck.clipperdbx.app.AppController;
import de.patri.ck.clipperdbx.app.Config;
import de.patri.ck.clipperdbx.common.db.ClipperCache;
import de.patri.ck.clipperdbx.common.model.Statz;
import de.patri.ck.clipperdbx.common.utils.NetworkUtils;
import de.patri.ck.clipperdbx.common.utils.RecyclerSpace;
import de.patri.ck.clipperdbx.common.utils.pAppUtils;

public class Statistik extends Fragment implements SwipeRefreshLayout.OnRefreshListener {

  private static final String TAG      = "Statistik";
  private static final String ENDPOINT = Config.URL_API +"/clipper/statz/88";

  ArrayList<Statz> itemList;
  RecyclerView rv;
  StatzAdapter statzAdapter;
  SwipeRefreshLayout swipeLayout;

  int numSpace  = 0;
  int numColumn = 1;

  @Override
  public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
    View root = inflater.inflate(R.layout.fragment_statistik, container, false);

    swipeLayout = root.findViewById(R.id.swipeLayout);
    swipeLayout.setColorScheme(R.color.pink, R.color.pink_translucent, R.color.gruen, R.color.gruen_translucent);
    swipeLayout.setOnRefreshListener(this);

    rv = root.findViewById(R.id.rv);
    rv.setHasFixedSize(true);

    itemList    = new ArrayList<>();
    statzAdapter = new StatzAdapter(getContext(), itemList);
    rv.setAdapter(statzAdapter);
    rv.setLayoutManager(new GridLayoutManager(getContext(), numColumn));
    rv.addItemDecoration(new RecyclerSpace(numSpace, numColumn));

    LayoutAnimationController controller = AnimationUtils.loadLayoutAnimation(getContext(), R.anim.layout_animation_fall_down);
    rv.setLayoutAnimation(controller);
    rv.scheduleLayoutAnimation();

    fetchData();
    return root;
  }

  private void fetchData() {
    if(!swipeLayout.isRefreshing()) swipeLayout.setRefreshing(true);
    if(!NetworkUtils.isConnect(requireContext())) {
      loadFromCache();
      return;
    }
    JsonObjectRequest req = new JsonObjectRequest(Request.Method.GET, ENDPOINT, null, response -> {
      ClipperCache.getInstance(requireContext()).put(ENDPOINT, response.toString());
      parseAndShow(response);
    }, error -> {
      pAppUtils.snack(getActivity(), getView(), "Kein Netz – lade gecachte Daten");
      //loadFromCache();
    });
    req.setTag(TAG);
    AppController.getInstance(requireContext()).addToRequestQueue(req);
  }

  private void loadFromCache() {
    String cached = ClipperCache.getInstance(requireContext()).get(ENDPOINT);
    if(cached != null) {
      try { parseAndShow(new JSONObject(cached)); } catch (Exception e) { e.printStackTrace(); }
    }
    swipeLayout.setRefreshing(false);
  }

  private void parseAndShow(JSONObject response) {
    itemList.clear();
    rv.setVisibility(View.VISIBLE);
    try {
      Gson gson = new Gson();
      Type listType = new TypeToken<ArrayList<Statz>>(){}.getType();
      ArrayList<Statz> parsed = gson.fromJson(response.getString("clipper"), listType);
      if(parsed != null) itemList.addAll(parsed);
    } catch(JSONException e) { e.printStackTrace(); }
    statzAdapter.notifyDataSetChanged();
    swipeLayout.setRefreshing(false);
  }

  @Override public void onRefresh() { fetchData(); }

  @Override
  public void onDestroy() {
    super.onDestroy();
    statzAdapter.clearData();
  }

  @Override
  public void onStop() {
    super.onStop();
    AppController.getInstance(requireContext()).cancelAll(TAG);
  }

}