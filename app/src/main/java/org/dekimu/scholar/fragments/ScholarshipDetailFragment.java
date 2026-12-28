package org.dekimu.scholar.fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import org.dekimu.scholar.R;
import org.dekimu.scholar.databinding.FragmentScholarshipDetailBinding;
import org.dekimu.scholar.models.OpportunityStatus;
import org.dekimu.scholar.models.ScholarshipItem;
import org.dekimu.scholar.repositories.DataRepository;

public class ScholarshipDetailFragment extends Fragment {

    public static final String ARG_SCHOLARSHIP_ID = "scholarshipId";

    private FragmentScholarshipDetailBinding binding;
    private ScholarshipItem item;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentScholarshipDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String id = getArguments() != null ? getArguments().getString(ARG_SCHOLARSHIP_ID) : null;
        item = DataRepository.getInstance().getScholarshipById(id);
        if (item == null) {
            binding.tvDetailInstitution.setText("Opportunity not found");
            binding.tvDetailTitle.setText("This opportunity is no longer available.");
            binding.btnOpenOfficial.setVisibility(View.GONE);
            binding.ibDetailBookmark.setVisibility(View.GONE);
            return;
        }
        render();
    }

    private void render() {
        binding.tvDetailInstitution.setText(value(item.getInstitution()));
        binding.tvDetailTitle.setText(value(item.getTitle()));
        binding.tvDetailDeadline.setText(value(item.getDeadline()));
        binding.tvDetailDescription.setText(value(item.getDescription()));
        binding.tvDetailLevel.setText(value(item.getDegreeLevel()));
        binding.tvDetailLocation.setText(value(item.getLocation()));

        if (item.getEligibility() == null || item.getEligibility().isEmpty()) {
            binding.tvDetailEligibility.setText("Not provided in the supplied information. Check the official application page.");
        } else {
            binding.tvDetailEligibility.setText(item.getEligibility());
        }

        setOptionalField(binding.labelField, binding.tvDetailField, item.getField());
        setOptionalField(binding.labelFunding, binding.tvDetailFunding, item.getFunding());

        if (item.getAddedAt() == null || item.getAddedAt().isEmpty()) {
            binding.tvDetailAddedAt.setText("No source timestamp supplied for this opportunity.");
        } else {
            binding.tvDetailAddedAt.setText("Added locally: " + item.getAddedAt());
        }

        String status = item.getComputedStatus();
        binding.tvDetailStatus.setText(status);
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
        binding.tvDetailStatus.getBackground().mutate().setTint(ContextCompat.getColor(requireContext(), bg));
        binding.tvDetailStatus.setTextColor(ContextCompat.getColor(requireContext(), fg));

        binding.ibDetailBookmark.setImageResource(item.isBookmarked()
                ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark);
        binding.ibDetailBookmark.setOnClickListener(v -> {
            boolean saved = DataRepository.getInstance().toggleBookmark(item.getId());
            item.setBookmarked(saved);
            binding.ibDetailBookmark.setImageResource(saved
                    ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark);
        });

        if (item.getApplyUrl() == null || item.getApplyUrl().trim().isEmpty()) {
            binding.btnOpenOfficial.setVisibility(View.GONE);
        } else {
            binding.btnOpenOfficial.setOnClickListener(v -> {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(item.getApplyUrl())));
                } catch (Exception ignored) {
                    // No browser available; the URL is still visible in the source data.
                }
            });
        }
    }

    private void setOptionalField(View label, android.widget.TextView valueView, String value) {
        if (value == null || value.isEmpty()) {
            label.setVisibility(View.GONE);
            valueView.setVisibility(View.GONE);
        } else {
            label.setVisibility(View.VISIBLE);
            valueView.setVisibility(View.VISIBLE);
            valueView.setText(value);
        }
    }

    private String value(String text) {
        return text == null || text.isEmpty() ? "Not provided" : text;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
