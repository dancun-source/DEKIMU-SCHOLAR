package org.dekimu.scholar.adapters;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import org.dekimu.scholar.R;
import org.dekimu.scholar.data.PhotoAssetEntity;
import org.dekimu.scholar.databinding.ItemPhotoManagementBinding;
import org.dekimu.scholar.media.PhotoStorage;
import org.dekimu.scholar.repositories.PhotoRepository;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Review and workflow list for the local photograph library. */
public class PhotoManagementAdapter extends RecyclerView.Adapter<PhotoManagementAdapter.PhotoViewHolder> {

    public interface Listener {
        void onEdit(PhotoAssetEntity item);

        void onActions(PhotoAssetEntity item, View anchor);

        void onPreview(PhotoAssetEntity item);
    }

    private final List<PhotoAssetEntity> items = new ArrayList<>();
    private final Listener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US);

    public PhotoManagementAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<PhotoAssetEntity> next) {
        items.clear();
        if (next != null) {
            items.addAll(next);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PhotoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new PhotoViewHolder(ItemPhotoManagementBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull PhotoViewHolder holder, int position) {
        holder.bind(items.get(position), listener, dateFormat);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class PhotoViewHolder extends RecyclerView.ViewHolder {
        private final ItemPhotoManagementBinding binding;

        PhotoViewHolder(ItemPhotoManagementBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(PhotoAssetEntity item, Listener listener, SimpleDateFormat dateFormat) {
            binding.tvPhotoTitle.setText(item.title);
            binding.tvPhotoStatus.setText(statusLabel(item.status));

            String meta = item.category + "\n" + item.placement
                    + " · Updated " + dateFormat.format(new Date(item.updatedAt));
            binding.tvPhotoMeta.setText(meta);

            if (TextUtils.isEmpty(item.caption)) {
                binding.tvPhotoCaption.setVisibility(View.GONE);
            } else {
                binding.tvPhotoCaption.setVisibility(View.VISIBLE);
                binding.tvPhotoCaption.setText(item.caption);
            }

            if (!item.consentConfirmed || !item.identityConfirmed) {
                StringBuilder flags = new StringBuilder();
                if (!item.consentConfirmed) {
                    flags.append("Consent not confirmed");
                }
                if (!item.identityConfirmed) {
                    if (flags.length() > 0) {
                        flags.append(" · ");
                    }
                    flags.append("Identity/caption not confirmed");
                }
                binding.tvPhotoFlags.setVisibility(View.VISIBLE);
                binding.tvPhotoFlags.setText(flags.toString());
            } else {
                binding.tvPhotoFlags.setVisibility(View.GONE);
            }

            Object source = item.bundled
                    ? PhotoStorage.resolveDrawable(binding.getRoot().getContext(), item.resName)
                    : new File(item.displayPath == null ? "" : item.displayPath);
            Glide.with(binding.ivPhotoThumb)
                    .load(source)
                    .centerCrop()
                    .placeholder(R.drawable.hero_gradient_bg)
                    .error(R.drawable.hero_gradient_bg)
                    .into(binding.ivPhotoThumb);

            String description = TextUtils.isEmpty(item.altText) ? item.title : item.altText;
            binding.ivPhotoThumb.setContentDescription(description);
            binding.getRoot().setContentDescription(description);

            binding.getRoot().setOnClickListener(v -> listener.onEdit(item));
            binding.ivPhotoThumb.setOnClickListener(v -> listener.onPreview(item));
            binding.btnPhotoEdit.setOnClickListener(v -> listener.onEdit(item));
            binding.btnPhotoActions.setOnClickListener(v -> listener.onActions(item, binding.btnPhotoActions));
        }

        private String statusLabel(String status) {
            if (PhotoRepository.STATUS_PENDING.equals(status)) {
                return "PENDING REVIEW";
            }
            return status == null ? "DRAFT" : status.replace('_', ' ');
        }
    }
}
