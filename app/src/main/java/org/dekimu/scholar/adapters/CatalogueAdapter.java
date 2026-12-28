package org.dekimu.scholar.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.dekimu.scholar.databinding.ItemCatalogueCardBinding;
import org.dekimu.scholar.models.CatalogueItem;

import java.util.ArrayList;
import java.util.List;

public class CatalogueAdapter extends RecyclerView.Adapter<CatalogueAdapter.CatalogueViewHolder> {

    public interface OnCatalogueClickListener {
        void onCatalogueClick(CatalogueItem item);
    }

    private final List<CatalogueItem> items;
    private final OnCatalogueClickListener listener;

    public CatalogueAdapter(List<CatalogueItem> items, OnCatalogueClickListener listener) {
        this.items = items != null ? items : new ArrayList<>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public CatalogueViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCatalogueCardBinding binding = ItemCatalogueCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CatalogueViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CatalogueViewHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class CatalogueViewHolder extends RecyclerView.ViewHolder {
        private final ItemCatalogueCardBinding binding;

        public CatalogueViewHolder(ItemCatalogueCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(CatalogueItem item, OnCatalogueClickListener listener) {
            binding.tvCatalogueTitle.setText(item.getTitle());
            binding.tvCatalogueDescription.setText(item.getDescription());
            binding.tvCatalogueCategory.setText(item.getCategory());
            binding.ivCatalogueIcon.setImageResource(item.getIconResId());

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCatalogueClick(item);
                }
            });

            binding.btnCatalogueAction.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCatalogueClick(item);
                }
            });
        }
    }
}
