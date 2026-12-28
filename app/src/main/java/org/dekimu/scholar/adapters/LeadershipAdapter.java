package org.dekimu.scholar.adapters;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.dekimu.scholar.databinding.ItemLeadershipCardBinding;
import org.dekimu.scholar.models.LeadershipMember;

import java.util.List;

public class LeadershipAdapter extends RecyclerView.Adapter<LeadershipAdapter.LeadershipViewHolder> {

    private final List<LeadershipMember> leaders;

    public LeadershipAdapter(List<LeadershipMember> leaders) {
        this.leaders = leaders;
    }

    @NonNull
    @Override
    public LeadershipViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemLeadershipCardBinding binding = ItemLeadershipCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new LeadershipViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull LeadershipViewHolder holder, int position) {
        holder.bind(leaders.get(position));
    }

    @Override
    public int getItemCount() {
        return leaders != null ? leaders.size() : 0;
    }

    public static class LeadershipViewHolder extends RecyclerView.ViewHolder {
        private final ItemLeadershipCardBinding binding;

        public LeadershipViewHolder(ItemLeadershipCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(LeadershipMember member) {
            binding.tvLeaderRole.setText(member.getRole());
            binding.tvLeaderRole.setVisibility(
                    TextUtils.isEmpty(member.getRole()) ? View.GONE : View.VISIBLE);
            binding.tvLeaderName.setText(member.getName());
            binding.tvLeaderName.setVisibility(
                    TextUtils.isEmpty(member.getName()) ? View.GONE : View.VISIBLE);

            if (member.getImageResId() != 0) {
                binding.ivLeaderPhoto.setVisibility(View.VISIBLE);
                binding.ivLeaderPhoto.setScaleType(ImageView.ScaleType.FIT_CENTER);
                binding.ivLeaderPhoto.setImageResource(member.getImageResId());
                binding.ivLeaderPhoto.setContentDescription(
                        TextUtils.isEmpty(member.getName())
                                ? "Profile photograph"
                                : "Profile photograph of " + member.getName());
            } else {
                binding.ivLeaderPhoto.setVisibility(View.GONE);
                binding.ivLeaderPhoto.setImageDrawable(null);
                binding.ivLeaderPhoto.setContentDescription(null);
            }

            binding.tvLeaderStatement.setText(member.getStatement());
            binding.tvLeaderStatement.setVisibility(
                    TextUtils.isEmpty(member.getStatement()) ? View.GONE : View.VISIBLE);

            binding.tvLeaderContact.setText(member.getContact());
            binding.tvLeaderContact.setVisibility(
                    TextUtils.isEmpty(member.getContact()) ? View.GONE : View.VISIBLE);
        }
    }
}
