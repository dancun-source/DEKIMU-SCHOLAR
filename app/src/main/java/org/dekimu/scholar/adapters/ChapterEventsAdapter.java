package org.dekimu.scholar.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.dekimu.scholar.databinding.ItemChapterEventCardBinding;
import org.dekimu.scholar.models.ChapterEventItem;

import java.util.List;

public class ChapterEventsAdapter extends RecyclerView.Adapter<ChapterEventsAdapter.ChapterEventViewHolder> {

    public interface OnEventClickListener {
        void onEventClick(ChapterEventItem item);
    }

    private final List<ChapterEventItem> items;
    private final OnEventClickListener listener;

    public ChapterEventsAdapter(List<ChapterEventItem> items, OnEventClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ChapterEventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemChapterEventCardBinding binding = ItemChapterEventCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ChapterEventViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ChapterEventViewHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    public static class ChapterEventViewHolder extends RecyclerView.ViewHolder {
        private final ItemChapterEventCardBinding binding;

        public ChapterEventViewHolder(ItemChapterEventCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(ChapterEventItem item, OnEventClickListener listener) {
            binding.tvEventCategory.setText(item.getCategory());
            binding.tvEventTitle.setText(item.getTitle());
            binding.tvEventDate.setText(item.getEventDate());
            binding.tvEventLocation.setText(item.getLocation());
            binding.tvEventDesc.setText(item.getDescription());

            binding.btnJoinSession.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEventClick(item);
                }
            });

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEventClick(item);
                }
            });
        }
    }
}
