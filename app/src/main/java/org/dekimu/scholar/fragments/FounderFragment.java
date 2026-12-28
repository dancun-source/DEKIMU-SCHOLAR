package org.dekimu.scholar.fragments;

import android.app.Dialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import org.dekimu.scholar.R;
import org.dekimu.scholar.databinding.FragmentFounderBinding;
import org.dekimu.scholar.models.FounderSection;
import org.dekimu.scholar.repositories.DataRepository;

import java.util.List;

/**
 * Editorial founder documentary. Only authentic DEKIMU photography is used,
 * and no biography facts are filled in without a supplied source.
 */
public class FounderFragment extends Fragment {

    private FragmentFounderBinding binding;
    private final DataRepository repository = DataRepository.getInstance();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFounderBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        renderSections();
        renderPhotographs();

        binding.btnContactFounder.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:info@dekimu.org"));
            intent.putExtra(Intent.EXTRA_SUBJECT, "DEKIMU Founder enquiry");
            if (intent.resolveActivity(requireContext().getPackageManager()) != null) {
                startActivity(intent);
            } else {
                Toast.makeText(requireContext(), "info@dekimu.org", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void renderSections() {
        binding.llFounderSections.removeAllViews();
        List<FounderSection> sections = repository.getFounderSections();
        for (int i = 0; i < sections.size(); i++) {
            FounderSection section = sections.get(i);

            TextView label = new TextView(requireContext());
            label.setText(section.getTitle());
            label.setTextColor(ContextCompat.getColor(requireContext(), R.color.gold_600));
            label.setTextSize(11);
            label.setTypeface(null, android.graphics.Typeface.BOLD);

            TextView body = new TextView(requireContext());
            body.setText(section.getBody());
            body.setTextColor(ContextCompat.getColor(requireContext(), R.color.ink_300));
            body.setTextSize(15);
            LinearLayout.LayoutParams bodyParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            bodyParams.topMargin = dp(6);
            body.setLayoutParams(bodyParams);

            LinearLayout block = new LinearLayout(requireContext());
            block.setOrientation(LinearLayout.VERTICAL);
            block.addView(label);
            block.addView(body);
            LinearLayout.LayoutParams blockParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            blockParams.bottomMargin = dp(24);
            block.setLayoutParams(blockParams);
            binding.llFounderSections.addView(block);
        }
    }

    private void renderPhotographs() {
        binding.llFounderPhotos.removeAllViews();
        int[] photos = {
                R.drawable.dekimu_visitors_book,
                R.drawable.dekimu_gallery_01,
                R.drawable.dekimu_gallery_02,
                R.drawable.dekimu_gallery_03,
                R.drawable.dekimu_gallery_04,
                R.drawable.dekimu_learning_session_01
        };
        String[] captions = {
                "Visitors' book", "DEKIMU session", "Community", "Leadership", "Gallery", "Learning"
        };

        LinearLayout row = null;
        for (int i = 0; i < photos.length; i++) {
            if (i % 2 == 0) {
                row = new LinearLayout(requireContext());
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                rowParams.bottomMargin = dp(8);
                row.setLayoutParams(rowParams);
                binding.llFounderPhotos.addView(row);
            }
            ImageView image = new ImageView(requireContext());
            image.setImageResource(photos[i]);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            image.setContentDescription(captions[i]);
            LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(
                    0, dp(130), 1f);
            imageParams.leftMargin = i % 2 == 0 ? 0 : dp(4);
            imageParams.rightMargin = i % 2 == 0 ? dp(4) : 0;
            image.setLayoutParams(imageParams);
            final int resId = photos[i];
            image.setOnClickListener(v -> showFullscreenPhoto(resId));
            if (row != null) {
                row.addView(image);
            }
        }
    }

    private void showFullscreenPhoto(int resId) {
        Dialog dialog = new Dialog(requireContext(), android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        ImageView image = new ImageView(requireContext());
        image.setImageResource(resId);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.navy_950));
        image.setOnClickListener(v -> dialog.dismiss());
        dialog.setContentView(image);
        dialog.show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
