package org.dekimu.scholar.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.dekimu.scholar.databinding.ItemFaqBinding;
import org.dekimu.scholar.models.FaqItem;

import java.util.List;

public class FaqAdapter extends RecyclerView.Adapter<FaqAdapter.FaqViewHolder> {

    private final List<FaqItem> faqList;

    public FaqAdapter(List<FaqItem> faqList) {
        this.faqList = faqList;
    }

    @NonNull
    @Override
    public FaqViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemFaqBinding binding = ItemFaqBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new FaqViewHolder(binding, this);
    }

    @Override
    public void onBindViewHolder(@NonNull FaqViewHolder holder, int position) {
        holder.bind(faqList.get(position));
    }

    @Override
    public int getItemCount() {
        return faqList != null ? faqList.size() : 0;
    }

    public static class FaqViewHolder extends RecyclerView.ViewHolder {
        private final ItemFaqBinding binding;
        private final FaqAdapter adapter;

        public FaqViewHolder(ItemFaqBinding binding, FaqAdapter adapter) {
            super(binding.getRoot());
            this.binding = binding;
            this.adapter = adapter;
        }

        public void bind(FaqItem item) {
            binding.tvFaqQuestion.setText(item.getQuestion());
            binding.tvFaqAnswer.setText(item.getAnswer());

            binding.tvFaqAnswer.setVisibility(item.isExpanded() ? View.VISIBLE : View.GONE);
            binding.ivFaqArrow.setRotation(item.isExpanded() ? 180f : 0f);

            binding.getRoot().setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    item.setExpanded(!item.isExpanded());
                    adapter.notifyItemChanged(pos);
                }
            });
        }
    }
}
