package org.dekimu.scholar.adapters;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import org.dekimu.scholar.R;
import org.dekimu.scholar.databinding.ItemGalleryCardBinding;
import org.dekimu.scholar.models.GalleryItem;

import java.util.ArrayList;
import java.util.List;

/** Gallery uses bundled or app-private photographed assets; no network image source. */
public class GalleryAdapter extends RecyclerView.Adapter<GalleryAdapter.GalleryViewHolder> {

    public interface OnGalleryItemClickListener {
        void onItemClick(GalleryItem item);
    }

    private final List<GalleryItem> items = new ArrayList<>();
    private final OnGalleryItemClickListener listener;

    public GalleryAdapter(List<GalleryItem> items, OnGalleryItemClickListener listener) {
        if (items != null) {
            this.items.addAll(items);
        }
        this.listener = listener;
    }

    public void setItems(List<GalleryItem> next) {
        items.clear();
        if (next != null) {
            items.addAll(next);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GalleryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemGalleryCardBinding binding = ItemGalleryCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new GalleryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull GalleryViewHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    public static class GalleryViewHolder extends RecyclerView.ViewHolder {
        private final ItemGalleryCardBinding binding;

        public GalleryViewHolder(ItemGalleryCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(GalleryItem item, OnGalleryItemClickListener listener) {
            binding.tvGalleryTitle.setText(item.getTitle());
            if (TextUtils.isEmpty(item.getCaption())) {
                binding.tvGalleryCaption.setVisibility(android.view.View.GONE);
            } else {
                binding.tvGalleryCaption.setVisibility(android.view.View.VISIBLE);
                binding.tvGalleryCaption.setText(item.getCaption());
            }

            Object source = item.getLocalFilePath() != null && !item.getLocalFilePath().isEmpty()
                    ? new java.io.File(item.getLocalFilePath())
                    : item.getImageResId() != 0 ? item.getImageResId() : R.drawable.hero_gradient_bg;
            Glide.with(binding.ivGalleryImage)
                    .load(source)
                    .centerCrop()
                    .placeholder(R.drawable.hero_gradient_bg)
                    .error(R.drawable.hero_gradient_bg)
                    .into(binding.ivGalleryImage);

            String description = TextUtils.isEmpty(item.getAltText())
                    ? item.getTitle() : item.getAltText();
            binding.ivGalleryImage.setContentDescription(description);
            binding.getRoot().setContentDescription(description);

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(item);
                }
            });
        }
    }
}
