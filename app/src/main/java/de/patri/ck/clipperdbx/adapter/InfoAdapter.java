package de.patri.ck.clipperdbx.adapter;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.snackbar.Snackbar;
import de.patri.ck.clipperdbx.common.model.InfoListItem;
import java.util.ArrayList;
import java.util.List;

import de.patri.ck.clipperdbx.R;

public class InfoAdapter extends RecyclerView. Adapter<RecyclerView.ViewHolder> {

  private List<InfoListItem> items = new ArrayList<>();

  public void submitList(List<InfoListItem> newItems) {
    this.items = newItems;
    notifyDataSetChanged();
  }

  @Override
  public int getItemViewType(int position) {
    return items.get(position).getType();
  }

  @NonNull
  @Override
  public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
    LayoutInflater inflater = LayoutInflater.from(parent.getContext());
    if(viewType == InfoListItem.TYPE_HEADER) {
      View view = inflater.inflate(R.layout.item_info_header, parent, false);
      return new HeaderViewHolder(view);
    } else {
      View view = inflater.inflate(R.layout.item_info_row, parent, false);
      return new RowViewHolder(view);
    }
  }

  @Override
  public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
    InfoListItem item = items.get(position);
    if(holder instanceof HeaderViewHolder) {
      ((HeaderViewHolder) holder).bind((InfoListItem.Header) item);
    } else if (holder instanceof RowViewHolder) {
      ((RowViewHolder) holder).bind((InfoListItem.Row) item);
    }
  }

  @Override
  public int getItemCount() {
    return items.size();
  }

  static class HeaderViewHolder extends RecyclerView.ViewHolder {
    private final TextView title;
    private final ImageView icon;

    HeaderViewHolder(@NonNull View itemView) {
        super(itemView);
        title = itemView.findViewById(R.id.headerTitle);
        icon = itemView.findViewById(R.id.headerIcon);
    }

    void bind(InfoListItem.Header header) {
        title.setText(header.title);
        icon.setImageResource(header.iconRes);
    }
  }

  static class RowViewHolder extends RecyclerView.ViewHolder {
      
    private final TextView label;
    private final TextView value;

    RowViewHolder(@NonNull View itemView) {
            super(itemView);
            label = itemView.findViewById(R.id.label);
            value = itemView.findViewById(R.id.value);
    }

    void bind(InfoListItem.Row row) {
            label.setText(row.label);
            value.setText(row.value);

            itemView.setOnClickListener(v -> {
                Context context = v.getContext();
                ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText(row.label, row.value);
                clipboard.setPrimaryClip(clip);

                Snackbar snackbar = Snackbar.make(v, "Kopiert: " + row.value, Snackbar.LENGTH_SHORT);
                snackbar.setBackgroundTint(ContextCompat.getColor(context, R.color.pink_primary));
                snackbar.setTextColor(ContextCompat.getColor(context, android.R.color.white));
                snackbar.show();
            });
        }
    }
}