package org.dekimu.scholar.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import org.dekimu.scholar.R;
import org.dekimu.scholar.databinding.ItemScholarshipCardBinding;
import org.dekimu.scholar.models.OpportunityStatus;
import org.dekimu.scholar.models.ScholarshipItem;

import java.util.ArrayList;
import java.util.List;

public class ScholarshipsAdapter extends RecyclerView.Adapter<ScholarshipsAdapter.ScholarshipViewHolder> {

    public interface OnScholarshipClickListener {
        void onScholarshipClick(ScholarshipItem item);
    }

    public interface OnBookmarkClickListener {
        boolean onBookmarkToggle(ScholarshipItem item);
    }

    private final List<ScholarshipItem> items = new ArrayList<>();
    private final OnScholarshipClickListener listener;
    private final OnBookmarkClickListener bookmarkListener;

    public ScholarshipsAdapter(List<ScholarshipItem> items,
                               OnScholarshipClickListener listener,
                               OnBookmarkClickListener bookmarkListener) {
        if (items != null) {
            this.items.addAll(items);
        }
        this.listener = listener;
        this.bookmarkListener = bookmarkListener;
    }

    public void updateList(List<ScholarshipItem> newItems) {
        int oldSize = this.items.size();
        this.items.clear();
        if (newItems != null) {
            this.items.addAll(newItems);
        }
        notifyItemRangeRemoved(0, oldSize);
        notifyItemRangeInserted(0, this.items.size());
    }

    @NonNull
    @Override
    public ScholarshipViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemScholarshipCardBinding binding = ItemScholarshipCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ScholarshipViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ScholarshipViewHolder holder, int position) {
        holder.bind(items.get(position), listener, bookmarkListener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ScholarshipViewHolder extends RecyclerView.ViewHolder {
        private final ItemScholarshipCardBinding binding;

        public ScholarshipViewHolder(ItemScholarshipCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(ScholarshipItem item,
                         OnScholarshipClickListener listener,
                         OnBookmarkClickListener bookmarkListener) {
            binding.tvInstitutionName.setText(item.getInstitution());
            binding.tvScholarshipTitle.setText(item.getTitle());
            binding.tvScholarshipDesc.setText(safe(item.getDescription()));
            binding.tvScholarshipCategory.setText(safe(item.getDegreeLevel()));
            binding.tvLocation.setText(safe(item.getLocation()));
            binding.tvDeadline.setText("Deadline: " + safe(item.getDeadline()));
            binding.tvMcfBadge.setVisibility(item.isMastercardFoundation() ? View.VISIBLE : View.GONE);

            String status = item.getComputedStatus();
            binding.tvStatusBadge.setText(status);
            int bg;
            int fg;
            switch (status) {
                case OpportunityStatus.OPEN:
                    bg = R.color.state_success_bg;
                    fg = R.color.state_success;
                    break;
                case OpportunityStatus.CLOSING_SOON:
                    bg = R.color.state_warning_bg;
                    fg = R.color.gold_700;
                    break;
                case OpportunityStatus.CLOSED:
                    bg = R.color.surface_variant;
                    fg = R.color.ink_500;
                    break;
                default:
                    bg = R.color.state_info_bg;
                    fg = R.color.edu_blue_dark;
                    break;
            }
            binding.tvStatusBadge.getBackground().mutate().setTint(ContextCompat.getColor(itemView.getContext(), bg));
            binding.tvStatusBadge.setTextColor(ContextCompat.getColor(itemView.getContext(), fg));

            binding.ibBookmark.setImageResource(item.isBookmarked()
                    ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark);
            describeBookmark(item.isBookmarked());
            binding.ibBookmark.setOnClickListener(v -> {
                if (bookmarkListener != null) {
                    boolean saved = bookmarkListener.onBookmarkToggle(item);
                    item.setBookmarked(saved);
                    describeBookmark(saved);
                    binding.ibBookmark.setImageResource(saved
                            ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark);
                }
            });

            View.OnClickListener openDetail = v -> {
                if (listener != null) {
                    listener.onScholarshipClick(item);
                }
            };
            binding.btnApplyScholarship.setOnClickListener(openDetail);
            binding.getRoot().setOnClickListener(openDetail);
        }

        private void describeBookmark(boolean saved) {
            binding.ibBookmark.setContentDescription(itemView.getContext()
                    .getString(saved ? R.string.remove_saved : R.string.save_opportunity));
        }

        private String safe(String value) {
            return value == null || value.isEmpty() ? "Not provided" : value;
        }
    }
}
