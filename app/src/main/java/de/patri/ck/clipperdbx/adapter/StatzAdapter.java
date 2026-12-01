package de.patri.ck.clipperdbx.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;

import java.util.ArrayList;
import java.util.Objects;

import de.patri.ck.clipperdbx.R;
import de.patri.ck.clipperdbx.app.Config;
import de.patri.ck.clipperdbx.common.model.Statz;

public class StatzAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
	
  ArrayList<Statz> itemList;
  Context context;
  
  public void submitList(ArrayList<Statz> itemList) {
    this.itemList = itemList;
    notifyDataSetChanged();
  }
	
  public StatzAdapter(Context context, ArrayList<Statz> itemList) {
	this.context      = context;
	this.itemList     = itemList;
  }
	
  @NonNull
  @Override
  public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
	View layoutView = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_statz, parent, false);
	return new StatzHolder(layoutView);
  }
	
  @Override
  public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
    StatzHolder statzHolder = ((StatzHolder) holder);
    Statz item = itemList.get(position);
	statzHolder.itemsOwn.setText(item.getItemsOwn());
	statzHolder.setsAll.setText(item.getSetsAll());
	statzHolder.setsOwn.setText(item.getSetsOwn());
  }
	
  @Override
  public int getItemCount() {
	return itemList.size();
  }
	
  @Override
  public int getItemViewType(int position) {
	return itemList.get(position) != null ? 1 : 0;
  }
	
  @SuppressLint("NotifyDataSetChanged")
  public void clearData() {
	if(itemList != null) {
      itemList.clear();
	  this.notifyDataSetChanged();
	}
  }
	
  public class StatzHolder extends RecyclerView.ViewHolder {
	TextView itemsOwn, setsAll, setsOwn;
	public StatzHolder(View itemView) {
	  super(itemView);
	  itemsOwn = itemView.findViewById(R.id.items_own);
	  setsAll  = itemView.findViewById(R.id.sets_all);
	  setsOwn  = itemView.findViewById(R.id.sets_own);
	  itemView.setTag(this);
	}
    
  }
	
}