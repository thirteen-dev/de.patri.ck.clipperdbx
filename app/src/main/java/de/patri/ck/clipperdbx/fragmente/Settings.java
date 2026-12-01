package de.patri.ck.clipperdbx.fragmente;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.preference.EditTextPreference;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;

import java.io.File;

import de.patri.ck.clipperdbx.R;

public class Settings extends PreferenceFragmentCompat implements SharedPreferences.OnSharedPreferenceChangeListener {

  @Override
  public void onCreatePreferences(@Nullable Bundle savedInstanceState, @Nullable String rootKey) {
    setPreferencesFromResource(R.xml.pref_main, rootKey);
    bindSummaryToValue(findPreference(getString(R.string.pref_key_theme)));
    setupVersionPreference();
    setupClearCachePreference();
    setupResetDefaultsPreference();
  }

  @Override
  public void onResume() {
    super.onResume();
    getPreferenceScreen().getSharedPreferences().registerOnSharedPreferenceChangeListener(this);
  }

  @Override
  public void onPause() {
    super.onPause();
    getPreferenceScreen().getSharedPreferences().unregisterOnSharedPreferenceChangeListener(this);
  }

  @Override
  public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
    if(key.equals(getString(R.string.pref_key_theme))) {
      sharedPreferences.edit().putBoolean("pink_theme", true).apply();
      getActivity().recreate();
    }
  }
  
  private void bindSummaryToValue(Preference preference) {
    if(preference == null) return;

    if(preference instanceof ListPreference) {
      ListPreference listPreference = (ListPreference) preference;
      preference.setOnPreferenceChangeListener((pref, newValue) -> {
        CharSequence entry = listPreference.getEntries()[listPreference.findIndexOfValue(newValue.toString())];
        pref.setSummary(entry);
        return true;
      });
      CharSequence current = listPreference.getEntry();
      preference.setSummary(current != null ? current : "");
    } else if(preference instanceof EditTextPreference) {
      preference.setOnPreferenceChangeListener((pref, newValue) -> {
        String text = newValue.toString().trim();
        pref.setSummary(text.isEmpty() ? getString(R.string.pref_summary_display_name) : text);
        return true;
      });
      String current = ((EditTextPreference) preference).getText();
      if(current != null && !current.trim().isEmpty()) {
        preference.setSummary(current);
      }
    }
  }

  private void setupVersionPreference() {
    Preference versionPref = findPreference(getString(R.string.pref_key_version));
    if(versionPref == null) return;
    try {
      PackageInfo info = requireContext().getPackageManager().getPackageInfo(requireContext().getPackageName(), 0);
      versionPref.setSummary(info.versionName + " (" + info.versionCode + ")");
    } catch(PackageManager.NameNotFoundException e) {
      versionPref.setSummary(getString(R.string.pref_summary_version_placeholder));
    }
  }

  private void setupClearCachePreference() {
    Preference clearCache = findPreference(getString(R.string.pref_key_clear_cache));
    if(clearCache == null) return;
    clearCache.setOnPreferenceClickListener(preference -> {
      new AlertDialog.Builder(requireContext()).setTitle(R.string.dialog_clear_cache_title).setMessage(R.string.dialog_clear_cache_message).setPositiveButton(R.string.action_confirm, (dialog, which) -> {
        deleteDir(requireContext().getCacheDir());
        Toast.makeText(requireContext(), R.string.toast_cache_cleared, Toast.LENGTH_SHORT).show();
      }).setNegativeButton(R.string.action_cancel, null).show();
      return true;
    });
  }

  private void setupResetDefaultsPreference() {
    Preference reset = findPreference(getString(R.string.pref_key_reset_defaults));
    if(reset == null) return;
    reset.setOnPreferenceClickListener(preference -> {
      new AlertDialog.Builder(requireContext()).setTitle(R.string.dialog_reset_title).setMessage(R.string.dialog_reset_message).setPositiveButton(R.string.action_confirm, (dialog, which) -> {
                        PreferenceManager.getDefaultSharedPreferences(requireContext()).edit().clear().apply();
                        Toast.makeText(requireContext(), R.string.toast_settings_reset, Toast.LENGTH_SHORT).show();
                        getParentFragmentManager().beginTransaction().replace(getId(), new Settings()).commit();
                    }).setNegativeButton(R.string.action_cancel, null).show();
            return true;
        });
    }

  private boolean deleteDir(@NonNull File dir) {
    if(dir.isDirectory()) {
      for(String child : dir.list()) {
        if(!deleteDir(new File(dir, child))) return false;
      }
    }
    return dir.delete();
  }

}