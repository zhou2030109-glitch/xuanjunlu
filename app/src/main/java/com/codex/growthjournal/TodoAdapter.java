package com.codex.growthjournal;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.TodoViewHolder> {
  public interface TodoActionListener {
    void onToggle(TodoItem item);

    void onDelete(TodoItem item);
  }

  private final TodoActionListener listener;
  private final ArrayList<TodoItem> items = new ArrayList<>();

  public TodoAdapter(TodoActionListener listener) {
    this.listener = listener;
  }

  @Override
  public long getItemId(int position) {
    return items.get(position).id.hashCode();
  }

  public void submitList(List<TodoItem> nextItems) {
    items.clear();
    items.addAll(nextItems);
    notifyDataSetChanged();
  }

  @NonNull
  @Override
  public TodoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
    View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_todo, parent, false);
    return new TodoViewHolder(view);
  }

  @Override
  public void onBindViewHolder(@NonNull TodoViewHolder holder, int position) {
    TodoItem item = items.get(position);
    holder.title.setText(item.title);
    holder.level.setText(item.getLevelLabel());
    holder.meta.setText(item.completed ? "已完成，可随时清空" : "加入于 " + DateUtils.relative(item.createdAt));
    holder.toggle.setText(item.completed ? "撤回" : "办完");
    holder.toggle.setBackgroundResource(item.completed ? R.drawable.bg_button_secondary : R.drawable.bg_button_primary);
    holder.toggle.setTextColor(holder.itemView.getContext().getColor(item.completed ? android.R.color.black : android.R.color.white));
    holder.level.setBackgroundResource(resolveLevelBackground(item));
    holder.itemView.setBackgroundResource(item.completed ? R.drawable.bg_todo_done : R.drawable.bg_todo_row);

    if (item.completed) {
      holder.title.setAlpha(0.55f);
      holder.meta.setAlpha(0.55f);
      holder.title.setPaintFlags(holder.title.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
    } else {
      holder.title.setAlpha(1f);
      holder.meta.setAlpha(1f);
      holder.title.setPaintFlags(holder.title.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
    }

    holder.toggle.setOnClickListener(view -> listener.onToggle(item));
    holder.delete.setOnClickListener(view -> listener.onDelete(item));
  }

  @Override
  public int getItemCount() {
    return items.size();
  }

  private int resolveLevelBackground(TodoItem item) {
    return switch (TodoItem.normalizeLevel(item.level)) {
      case TodoItem.LEVEL_ALERT -> R.drawable.bg_chip_warning;
      case TodoItem.LEVEL_STEADY -> R.drawable.bg_chip_unselected;
      default -> R.drawable.bg_chip;
    };
  }

  static final class TodoViewHolder extends RecyclerView.ViewHolder {
    final TextView title;
    final TextView level;
    final TextView meta;
    final Button toggle;
    final Button delete;

    TodoViewHolder(@NonNull View itemView) {
      super(itemView);
      title = itemView.findViewById(R.id.todo_title);
      level = itemView.findViewById(R.id.todo_level);
      meta = itemView.findViewById(R.id.todo_meta);
      toggle = itemView.findViewById(R.id.todo_toggle_button);
      delete = itemView.findViewById(R.id.todo_delete_button);
    }
  }
}
