package org.dekimu.scholar.fragments;

import android.app.Dialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;

import com.bumptech.glide.Glide;
import org.dekimu.scholar.R;
import org.dekimu.scholar.adapters.GalleryAdapter;
import org.dekimu.scholar.data.PhotoAssetEntity;
import org.dekimu.scholar.databinding.DialogFullscreenPhotoBinding;
import org.dekimu.scholar.databinding.FragmentGalleryBinding;
import org.dekimu.scholar.models.GalleryItem;
import org.dekimu.scholar.repositories.PhotoRepository;
import com.google.android.material.chip.Chip;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Offline-first public gallery backed by the approved photo library. */
public class GalleryFragment extends Fragment {

    private FragmentGalleryBinding binding;
    private GalleryAdapter adapter;
    private final List<GalleryItem> allItems = new ArrayList<>();
    private String selectedCategory;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentGalleryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        PhotoRepository photoRepository = PhotoRepository.getInstance(requireContext());
        allItems.addAll(photoRepository.getPublishedGalleryItems());
        showLastUpdated(photoRepository);
        adapter = new GalleryAdapter(new ArrayList<>(), this::showFullscreenPhoto);
        binding.rvGallery.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.rvGallery.setAdapter(adapter);

        buildCategoryChips();
        applyFilter();

        // Album linking is not used; every photograph is bundled with the app
        // or stored in app-private upload storage.
        binding.fabAddPhoto.setVisibility(View.GONE);
    }

    private void showLastUpdated(PhotoRepository repository) {
        long latest = 0;
        for (PhotoAssetEntity asset : repository.getAllPhotos()) {
            if (PhotoRepository.STATUS_PUBLISHED.equals(asset.status) && asset.updatedAt > latest) {
                latest = asset.updatedAt;
            }
        }
        if (latest > 0) {
            binding.tvGalleryLastUpdated.setText(
                    "Library last updated: " + repository.formatTimestamp(latest));
            binding.tvGalleryLastUpdated.setVisibility(View.VISIBLE);
        } else {
            binding.tvGalleryLastUpdated.setVisibility(View.GONE);
        }
    }

    private void buildCategoryChips() {
        Set<String> categories = new LinkedHashSet<>();
        for (GalleryItem item : allItems) {
            if (!TextUtils.isEmpty(item.getCategory())) {
                categories.add(item.getCategory());
            }
        }

        Chip all = createChip("All");
        all.setId(View.generateViewId());
        all.setTag("");
        all.setChecked(true);
        binding.chipGroupGalleryCategories.addView(all);

        for (String category : categories) {
            Chip chip = createChip(category);
            chip.setId(View.generateViewId());
            chip.setTag(category);
            binding.chipGroupGalleryCategories.addView(chip);
        }

        binding.chipGroupGalleryCategories.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                selectedCategory = "";
            } else {
                View checked = group.findViewById(checkedIds.get(0));
                selectedCategory = checked != null && checked.getTag() != null
                        ? checked.getTag().toString() : "";
            }
            applyFilter();
        });
    }

    private Chip createChip(String label) {
        Chip chip = new Chip(requireContext());
        chip.setText(label);
        chip.setCheckable(true);
        chip.setClickable(true);
        chip.setCheckable(true);
        chip.setChipMinHeight(getResources().getDimension(R.dimen.space_32));
        return chip;
    }

    private void applyFilter() {
        List<GalleryItem> filtered = new ArrayList<>();
        for (GalleryItem item : allItems) {
            if (TextUtils.isEmpty(selectedCategory)
                    || selectedCategory.equals(item.getCategory())) {
                filtered.add(item);
            }
        }
        adapter.setItems(filtered);
        binding.tvGalleryEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        binding.rvGallery.setVisibility(filtered.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void showFullscreenPhoto(GalleryItem item) {
        DialogFullscreenPhotoBinding dialogBinding = DialogFullscreenPhotoBinding.inflate(getLayoutInflater());
        Object source = !TextUtils.isEmpty(item.getLocalFilePath())
                ? new File(item.getLocalFilePath())
                : item.getImageResId() != 0 ? item.getImageResId() : R.drawable.hero_gradient_bg;

        Glide.with(requireContext())
                .load(source)
                .fitCenter()
                .placeholder(R.drawable.hero_gradient_bg)
                .error(R.drawable.hero_gradient_bg)
                .into(dialogBinding.ivFullscreenPhoto);

        dialogBinding.tvFullscreenTitle.setText(item.getTitle());
        if (TextUtils.isEmpty(item.getCaption())) {
            dialogBinding.tvFullscreenCaption.setVisibility(View.GONE);
        } else {
            dialogBinding.tvFullscreenCaption.setVisibility(View.VISIBLE);
            dialogBinding.tvFullscreenCaption.setText(item.getCaption());
        }
        dialogBinding.ivFullscreenPhoto.setContentDescription(
                TextUtils.isEmpty(item.getAltText()) ? item.getTitle() : item.getAltText());

        Dialog dialog = new Dialog(requireContext(), android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.setContentView(dialogBinding.getRoot());
        dialogBinding.btnClosePhoto.setOnClickListener(v -> dialog.dismiss());
        dialogBinding.ivFullscreenPhoto.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
        adapter = null;
    }
}
