package de.patri.ck.clipperdbx.fragmente;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

import de.patri.ck.clipperdbx.R;
import de.patri.ck.clipperdbx.app.AppController;
import de.patri.ck.clipperdbx.app.Config;

public class Login extends Fragment {

  // Bug-Fix: Config.URL_LOGIN verwenden statt hartkodierter URL
  private static final String TAG = "Login";

  @Nullable
  @Override
  public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
    View v = inflater.inflate(R.layout.fragment_login, container, false);

    EditText inpUser = v.findViewById(R.id.etUsername);
    EditText inpPass = v.findViewById(R.id.etPassword);
    Button   btnGo   = v.findViewById(R.id.btn_login);

    // SharedPreferences vorausfüllen wenn bereits gespeichert
    SharedPreferences prefs = requireActivity().getSharedPreferences(Config.SHAREDPREFS, android.content.Context.MODE_PRIVATE);
    String savedUser = prefs.getString(Config.PREF_KEY_USER, "");
    if (!savedUser.isEmpty()) inpUser.setText(savedUser);

    btnGo.setOnClickListener(view -> {
      final String u = inpUser.getText().toString().trim();
      final String p = inpPass.getText().toString().trim();

      if (u.isEmpty() || p.isEmpty()) {
        Toast.makeText(getActivity(), "Alles ausfüllen!", Toast.LENGTH_SHORT).show();
        return;
      }

      StringRequest req = new StringRequest(
        Request.Method.POST,
        Config.URL_LOGIN,          // Bug-Fix: aus Config
        response -> {
          try {
            JSONObject json = new JSONObject(response);
            if (json.getBoolean("success")) {
              // Bug-Fix: Session-State in SharedPreferences speichern
              SharedPreferences.Editor editor = requireActivity()
                .getSharedPreferences(Config.SHAREDPREFS, android.content.Context.MODE_PRIVATE)
                .edit();
              editor.putBoolean(Config.PREF_LOGGEDIN, true);
              editor.putString(Config.PREF_KEY_USER, u);
              editor.apply();
              Toast.makeText(getActivity(),
                "Eingeloggt als: " + u, Toast.LENGTH_LONG).show();
            } else {
              Toast.makeText(getActivity(),
                "Fehler: " + json.getString("message"), Toast.LENGTH_LONG).show();
            }
          } catch (Exception e) {
            Toast.makeText(getActivity(), "Antwort-Fehler", Toast.LENGTH_SHORT).show();
          }
        },
        error -> Toast.makeText(getActivity(),
          "Keine Verbindung zum Server", Toast.LENGTH_SHORT).show()
      ) {
        @Override
        protected Map<String, String> getParams() {
          Map<String, String> map = new HashMap<>();
          map.put("username", u);
          map.put("password", p);
          return map;
        }
      };
      req.setTag(TAG);
      // Extension 1: AppController-Singleton statt neue RequestQueue
      AppController.getInstance(requireContext()).addToRequestQueue(req);
    });

    return v;
  }

  @Override
  public void onStop() {
    super.onStop();
    AppController.getInstance(requireContext()).cancelAll(TAG);
  }
}
