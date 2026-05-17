package com.codex.growthjournal;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class EntryAdapter extends RecyclerView.Adapter<EntryAdapter.EntryViewHolder> {
  public interface OnEntryClickListener {
    void onEntryClick(JournalEntry entry);
  }

  private final OnEntryClickListener listener;
  private final ArrayList<JournalEntry> items = new ArrayList<>();

  public EntryAdapter(OnEntryClickListener listener) {
    this.listener = listener;
  }

  public void submitList(List<JournalEntry> entries) {
    items.clear();
    items.addAll(entries);
    notifyDataSetChanged();
  }

  @NonNull
  @Override
  public EntryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
    View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_entry, parent, false);
    return new EntryViewHolder(view);
  }

  @Override
  public void onBindViewHolder(@NonNull EntryViewHolder holder, int position) {
    JournalEntry entry = items.get(position);
    holder.category.setText(entry.getCategoryLabel());
    holder.favorite.setVisibility(entry.favorite ? View.VISIBLE : View.GONE);
    holder.title.setText(entry.getDisplayTitle());
    holder.summary.setText(entry.getSummary(90));
    holder.date.setText(DateUtils.display(entry.date) + (entry.getImageCount() > 0 ? " · " + entry.getImageCount() + " 张图" : ""));
    holder.itemView.setOnClickListener(view -> listener.onEntryClick(entry));
  }

  @Override
  public int getItemCount() {
    return items.size();
  }

  static final class EntryViewHolder extends RecyclerView.ViewHolder {
    final TextView category;
    final TextView favorite;
    final TextView title;
    final TextView summary;
    final TextView date;

    EntryViewHolder(@NonNull View itemView) {
      super(itemView);
      category = itemView.findViewById(R.id.item_category);
      favorite = itemView.findViewById(R.id.item_favorite);
      title = itemView.findViewById(R.id.item_title);
      summary = itemView.findViewById(R.id.item_summary);
      date = itemView.findViewById(R.id.item_date);
    }
  }
}
