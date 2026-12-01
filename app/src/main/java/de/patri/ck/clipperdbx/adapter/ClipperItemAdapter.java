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
import de.patri.ck.clipperdbx.common.listener.OnClipperSelectedListener;
import de.patri.ck.clipperdbx.common.model.Clipper;

public class ClipperItemAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

  ArrayList<Clipper> itemList;
  Context context;
  private OnClipperSelectedListener clprListener;

  public ClipperItemAdapter(Context context, ArrayList<Clipper> itemList, OnClipperSelectedListener clprListener) {
    this.context = context;
    this.itemList = itemList;
    this.clprListener = clprListener;
  }

  @NonNull
  @Override
  public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
    View layoutView = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_clipper, parent, false);
    return new ClipperHolder(layoutView);
  }

  @Override
  public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {

    Clipper item = itemList.get(position);
    ClipperHolder clipperHolder = (ClipperHolder) holder;
    Typeface font = Typeface.createFromAsset(context.getAssets(), "fonts/calibri.ttf");
    
    clipperHolder.setName.setTypeface(font);
    clipperHolder.setName.setText(item.getName());

    final String own = item.getOwn();
    if(Objects.equals(own, "1")) {
      clipperHolder.setName.setTextColor(ContextCompat.getColor(context, R.color.gruen));
    } else if (Objects.equals(own, "0")) {
      clipperHolder.setName.setTextColor(ContextCompat.getColor(context, R.color.rot));
    }

    String imgUrl = Config.URL_IMG+ "/items/" +item.getImage()+ ".png";
    Glide.with(context).load(imgUrl).placeholder(R.drawable.load).error(R.drawable.error).fallback(R.drawable.clipperdb_blank_item).diskCacheStrategy(DiskCacheStrategy.ALL).into(clipperHolder.setImage);

    clipperHolder.setDatum.setText(item.getDatum());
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

  public class ClipperHolder extends RecyclerView.ViewHolder {

    TextView setName, setDatum;
    ImageView setImage;

    public ClipperHolder(View itemView) {
      super(itemView);
      setName  = itemView.findViewById(R.id.name);
      setImage = itemView.findViewById(R.id.image);
      setDatum = itemView.findViewById(R.id.datum);
      
        itemView.setTag(this);
        itemView.setOnClickListener(new View.OnClickListener() {
          @Override
          public void onClick(View view) {
            if(clprListener != null) {
              int position = getAdapterPosition();
              if(position != RecyclerView.NO_POSITION) {
                int id = itemList.get(position).getSetId();
                clprListener.onClipperSelect(id);
              }
            }
          }
        });
      }
    }
  }