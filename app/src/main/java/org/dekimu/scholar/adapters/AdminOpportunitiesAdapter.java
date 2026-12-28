package org.dekimu.scholar.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.dekimu.scholar.databinding.ItemAdminOpportunityBinding;
import org.dekimu.scholar.models.OpportunityStatus;
import org.dekimu.scholar.models.ScholarshipItem;

import java.util.List;

/** Admin list adapter. Every action is routed to the fragment/repository. */
public class AdminOpportunitiesAdapter extends RecyclerView.Adapter<AdminOpportunitiesAdapter.ViewHolder> {

    public interface ActionListener {
        void onAction(ScholarshipItem item, String action);
    }

    private final List<ScholarshipItem> items;
    private final ActionListener listener;

    public AdminOpportunitiesAdapter(List<ScholarshipItem> items, ActionListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAdminOpportunityBinding binding = ItemAdminOpportunityBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    public void updateList(List<ScholarshipItem> newItems) {
        int oldSize = items.size();
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyItemRangeRemoved(0, oldSize);
        notifyItemRangeInserted(0, items.size());
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemAdminOpportunityBinding binding;

        public ViewHolder(ItemAdminOpportunityBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(ScholarshipItem item, ActionListener listener) {
            binding.tvAdminTitle.setText(item.getTitle());
            binding.tvAdminMeta.setText(
                    item.getComputedStatus() + " · "
                            + (item.isPublished() ? "PUBLISHED" : "DRAFT")
                            + (item.isFeatured() ? " · FEATURED" : "")
                            + (item.isArchived() ? " · ARCHIVED" : "")
                            + " · " + item.getInstitution());

            boolean closed = OpportunityStatus.CLOSED.equals(item.getComputedStatus());
            binding.btnAdminPublish.setText(item.isPublished() ? "PUBLISHED" : "PUBLISH");
            binding.btnAdminPublish.setEnabled(!item.isPublished());
            binding.btnAdminFeature.setText(item.isFeatured() ? "UNFEATURE" : "FEATURE");
            binding.btnAdminClose.setText(closed ? "CLOSED" : "CLOSE");
            binding.btnAdminClose.setEnabled(!closed);
            binding.btnAdminArchive.setText(item.isArchived() ? "RESTORE" : "ARCHIVE");

            binding.btnAdminEdit.setOnClickListener(v -> listener.onAction(item, "edit"));
            binding.btnAdminPublish.setOnClickListener(v -> listener.onAction(item, "publish"));
            binding.btnAdminFeature.setOnClickListener(v -> listener.onAction(item, "feature"));
            binding.btnAdminClose.setOnClickListener(v -> listener.onAction(item, "close"));
            binding.btnAdminArchive.setOnClickListener(v -> listener.onAction(item, "archive"));
            binding.btnAdminDelete.setOnClickListener(v -> listener.onAction(item, "delete"));
        }
    }
}
