package de.patri.ck.clipperdbx.viewmodel;

import androidx.annotation.NonNull;
import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import de.patri.ck.clipperdbx.common.model.Clipper;
import de.patri.ck.clipperdbx.common.model.GeraetInfo;
import de.patri.ck.clipperdbx.common.model.SystemInfo;
import de.patri.ck.clipperdbx.common.model.DisplayInfo;
import de.patri.ck.clipperdbx.common.model.InfoListItem;
import de.patri.ck.clipperdbx.common.utils.DeviceInfoUtil;

import java.util.List;
import java.util.ArrayList;
import java.util.Locale;

import de.patri.ck.clipperdbx.R;

public class ClipperViewModel extends AndroidViewModel {

  private final MutableLiveData<ArrayList<Clipper>> items = new MutableLiveData<>();

  public ClipperViewModel(@NonNull Application application) {
    super(application);
    loadData();
  }

  public LiveData<ArrayList<Clipper>> getItems() {
    return items;
  }

  private void loadData() {
    new Thread(() -> {
      ArrayList<Clipper> list = new ArrayList<>();

      GeraetInfo geraetInfo = new GeraetInfo();
      SystemInfo systemInfo = new SystemInfo();
      DisplayInfo displayInfo = DeviceInfoUtil.getDisplayInfo(getApplication());
      list.add(new Clipper(1, 13, "Test #1", "test01.png", "1", "13.10.2013", "lastedit"));
      
      items.postValue(list);
    }).start();
  }

}