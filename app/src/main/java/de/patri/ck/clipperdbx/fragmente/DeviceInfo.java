package de.patri.ck.clipperdbx.fragmente;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import de.patri.ck.clipperdbx.R;
import de.patri.ck.clipperdbx.adapter.InfoAdapter;
import de.patri.ck.clipperdbx.common.model.GeraetInfo;
import de.patri.ck.clipperdbx.common.model.SystemInfo;
import de.patri.ck.clipperdbx.common.model.DisplayInfo;
import de.patri.ck.clipperdbx.common.utils.DeviceInfoUtil;

import de.patri.ck.clipperdbx.common.utils.SpacingItemDecoration;
import de.patri.ck.clipperdbx.viewmodel.DeviceInfoViewModel;
import java.util.Locale;

public class DeviceInfo extends Fragment {

  private DeviceInfoViewModel viewModel;

  public DeviceInfo() {
    super(R.layout.fragment_info);
  }

  @Override
  public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
    super.onViewCreated(view, savedInstanceState);

    viewModel = new ViewModelProvider(this).get(DeviceInfoViewModel.class);

    RecyclerView rv = view.findViewById(R.id.rv);
    rv.setLayoutManager(new LinearLayoutManager(requireContext()));
    rv.addItemDecoration(new SpacingItemDecoration((int) (16 * getResources().getDisplayMetrics().density)));

    InfoAdapter adapter = new InfoAdapter();
    rv.setAdapter(adapter);

    viewModel.getItems().observe(getViewLifecycleOwner(), adapter::submitList);
  }

}