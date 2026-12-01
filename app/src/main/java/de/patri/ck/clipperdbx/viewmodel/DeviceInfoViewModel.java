package de.patri.ck.clipperdbx.viewmodel;

import androidx.annotation.NonNull;
import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import de.patri.ck.clipperdbx.common.model.GeraetInfo;
import de.patri.ck.clipperdbx.common.model.SystemInfo;
import de.patri.ck.clipperdbx.common.model.DisplayInfo;
import de.patri.ck.clipperdbx.common.model.InfoListItem;
import de.patri.ck.clipperdbx.common.utils.DeviceInfoUtil;

import java.util.List;
import java.util.ArrayList;
import java.util.Locale;

import de.patri.ck.clipperdbx.R;

public class DeviceInfoViewModel extends AndroidViewModel {

  private final MutableLiveData<List<InfoListItem>> items = new MutableLiveData<>();

  public DeviceInfoViewModel(@NonNull Application application) {
    super(application);
    loadData();
  }

  public LiveData<List<InfoListItem>> getItems() {
    return items;
  }

  private void loadData() {
    new Thread(() -> {
      List<InfoListItem> list = new ArrayList<>();

      GeraetInfo geraetInfo = new GeraetInfo();
      SystemInfo systemInfo = new SystemInfo();
      DisplayInfo displayInfo = DeviceInfoUtil.getDisplayInfo(getApplication());

      list.add(new InfoListItem.Header("AppInfo", R.drawable.ic_appinfo));
      list.add(new InfoListItem.Row("Name:", "ClipperDBx"));
      list.add(new InfoListItem.Row("Version:", "v1.3.0.2"));
      list.add(new InfoListItem.Row("Paketname:", "de.patri.ck.clipperdbx"));
      list.add(new InfoListItem.Row("Developer:", "pɑեʀ♪ck"));
      
      list.add(new InfoListItem.Header("GeräteInfo", R.drawable.ic_smartphone));
      list.add(new InfoListItem.Row("Hersteller:", geraetInfo.hersteller));
      list.add(new InfoListItem.Row("Modell:", geraetInfo.modell));
      list.add(new InfoListItem.Row("Brand:", geraetInfo.brand));
      list.add(new InfoListItem.Row("Device:", geraetInfo.device));
      list.add(new InfoListItem.Row("Hardware:", geraetInfo.hardware));

      list.add(new InfoListItem.Header("SystemInfo", R.drawable.ic_settings));
      list.add(new InfoListItem.Row("Android-Version:", systemInfo.androidVersion));
      list.add(new InfoListItem.Row("API-Level:", String.valueOf(systemInfo.apiLevel)));
      list.add(new InfoListItem.Row("Bootloader:", systemInfo.bootloader));
      list.add(new InfoListItem.Row("Root?", systemInfo.isRooted ? "Ja" : "Nein"));

      list.add(new InfoListItem.Header("DisplayInfo", R.drawable.ic_display));
      list.add(new InfoListItem.Row("Density:", displayInfo.density +" ("+ displayInfo.densityDpi +" dpi)"));
      list.add(new InfoListItem.Row("Auflösung:", displayInfo.widthPx +" x "+ displayInfo.heightPx +" px"));
      list.add(new InfoListItem.Row("Physische Größe:", String.format(Locale.getDefault(), "%.2f Zoll", displayInfo.physicalSizeInches)));
      list.add(new InfoListItem.Row("Bildwiederholrate:", displayInfo.refreshRate +" Hz"));

      items.postValue(list);
    }).start();
  }

}