package org.dekimu.scholar.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import org.dekimu.scholar.databinding.ItemPillarCardBinding;
import org.dekimu.scholar.models.PillarItem;

import java.util.List;

public class PillarsAdapter extends RecyclerView.Adapter<PillarsAdapter.PillarViewHolder> {

    public interface OnPillarClickListener {
        void onPillarClick(PillarItem pillar);
    }

    private final List<PillarItem> pillarList;
    private final OnPillarClickListener listener;

    public PillarsAdapter(List<PillarItem> pillarList, OnPillarClickListener listener) {
        this.pillarList = pillarList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PillarViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPillarCardBinding binding = ItemPillarCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new PillarViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull PillarViewHolder holder, int position) {
        holder.bind(pillarList.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return pillarList != null ? pillarList.size() : 0;
    }

    public static class PillarViewHolder extends RecyclerView.ViewHolder {
        private final ItemPillarCardBinding binding;

        public PillarViewHolder(ItemPillarCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(PillarItem item, OnPillarClickListener listener) {
            binding.tvPillarTitle.setText(item.getTitle());
            binding.tvPillarDescription.setText(item.getDescription());
            binding.ivPillarIcon.setImageResource(item.getIconResId());
            binding.ivPillarIcon.setColorFilter(ContextCompat.getColor(itemView.getContext(), item.getAccentColorResId()));

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPillarClick(item);
                }
            });

            binding.btnPillarAction.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPillarClick(item);
                }
            });
        }
    }
}
