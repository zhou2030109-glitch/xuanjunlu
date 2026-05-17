package com.codex.growthjournal;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class AnniversaryAdapter extends RecyclerView.Adapter<AnniversaryAdapter.AnniversaryViewHolder> {
  public interface OnAnniversaryClickListener {
    void onAnniversaryClick(AnniversaryItem item);
  }

  private final OnAnniversaryClickListener listener;
  private final ArrayList<AnniversaryItem> items = new ArrayList<>();

  public AnniversaryAdapter(OnAnniversaryClickListener listener) {
    this.listener = listener;
  }

  public void submitList(List<AnniversaryItem> nextItems) {
    items.clear();
    items.addAll(nextItems);
    notifyDataSetChanged();
  }

  @NonNull
  @Override
  public AnniversaryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
    View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_anniversary, parent, false);
    return new AnniversaryViewHolder(view);
  }

  @Override
  public void onBindViewHolder(@NonNull AnniversaryViewHolder holder, int position) {
    AnniversaryItem item = items.get(position);
    holder.title.setText(item.title);
    holder.date.setText(DateUtils.display(item.date));
    holder.note.setText(item.note == null || item.note.isEmpty() ? "给这个日子留一句话" : item.note);
    holder.countdown.setText(item.getCountdownText());
    holder.itemView.setOnClickListener(view -> listener.onAnniversaryClick(item));
  }

  @Override
  public int getItemCount() {
    return items.size();
  }

  static final class AnniversaryViewHolder extends RecyclerView.ViewHolder {
    final TextView title;
    final TextView date;
    final TextView note;
    final TextView countdown;

    AnniversaryViewHolder(@NonNull View itemView) {
      super(itemView);
      title = itemView.findViewById(R.id.anniversary_title);
      date = itemView.findViewById(R.id.anniversary_date);
      note = itemView.findViewById(R.id.anniversary_note);
      countdown = itemView.findViewById(R.id.anniversary_countdown);
    }
  }
}
