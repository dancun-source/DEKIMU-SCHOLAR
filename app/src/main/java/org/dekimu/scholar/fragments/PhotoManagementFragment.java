package org.dekimu.scholar.fragments;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import org.dekimu.scholar.R;
import org.dekimu.scholar.adapters.PhotoManagementAdapter;
import org.dekimu.scholar.data.PhotoAssetEntity;
import org.dekimu.scholar.data.PhotoAuditEntity;
import org.dekimu.scholar.databinding.DialogEditPhotoBinding;
import org.dekimu.scholar.databinding.DialogFullscreenPhotoBinding;
import org.dekimu.scholar.databinding.FragmentPhotoManagementBinding;
import org.dekimu.scholar.media.PhotoStorage;
import org.dekimu.scholar.repositories.PhotoRepository;
import com.google.android.material.chip.Chip;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Local photo library and approval workflow. All actions are persisted in
 * Room and audit-logged. Real server-side roles and shared audit retention
 * remain a backend integration task.
 */
public class PhotoManagementFragment extends Fragment {

    private static final int ACTION_PREVIEW = 1;
    private static final int ACTION_EDIT = 2;
    private static final int ACTION_HISTORY = 3;
    private static final int ACTION_SUBMIT = 4;
    private static final int ACTION_APPROVE = 5;
    private static final int ACTION_REJECT = 6;
    private static final int ACTION_PUBLISH = 7;
    private static final int ACTION_ARCHIVE = 8;
    private static final int ACTION_RESTORE = 9;
    private static final int ACTION_MOVE_UP = 10;
    private static final int ACTION_MOVE_DOWN = 11;
    private static final int ACTION_REPLACE = 12;
    private static final int ACTION_DELETE = 13;

    private FragmentPhotoManagementBinding binding;
    private PhotoRepository repository;
    private PhotoManagementAdapter adapter;
    private String selectedStatus = "";
    private String pendingReplaceId;
    private final ExecutorService importExecutor = Executors.newSingleThreadExecutor();

    private final ActivityResultLauncher<String[]> photoPicker = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(), this::onPhotoPicked);

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPhotoManagementBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = PhotoRepository.getInstance(requireContext());

        adapter = new PhotoManagementAdapter(new PhotoManagementAdapter.Listener() {
            @Override
            public void onEdit(PhotoAssetEntity item) {
                showEditDialog(item);
            }

            @Override
            public void onActions(PhotoAssetEntity item, View anchor) {
                showActions(item, anchor);
            }

            @Override
            public void onPreview(PhotoAssetEntity item) {
                showPreview(item);
            }
        });

        binding.rvPhotoLibrary.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvPhotoLibrary.setAdapter(adapter);
        binding.fabAddPhoto.setOnClickListener(v -> {
            pendingReplaceId = null;
            photoPicker.launch(new String[]{"image/jpeg", "image/png", "image/webp"});
        });
        binding.btnPhotoAuditLog.setOnClickListener(v -> showAuditLog());

        buildFilters();
        refresh();
    }

    private void buildFilters() {
        addFilter("All", "");
        addFilter("Draft", PhotoRepository.STATUS_DRAFT);
        addFilter("Pending", PhotoRepository.STATUS_PENDING);
        addFilter("Approved", PhotoRepository.STATUS_APPROVED);
        addFilter("Published", PhotoRepository.STATUS_PUBLISHED);
        addFilter("Rejected", PhotoRepository.STATUS_REJECTED);
        addFilter("Archived", PhotoRepository.STATUS_ARCHIVED);

        binding.chipGroupPhotoFilters.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                selectedStatus = "";
            } else {
                View checked = group.findViewById(checkedIds.get(0));
                selectedStatus = checked != null && checked.getTag() != null
                        ? checked.getTag().toString() : "";
            }
            refresh();
        });
    }

    private void addFilter(String label, String status) {
        Chip chip = new Chip(requireContext());
        chip.setId(View.generateViewId());
        chip.setText(label);
        chip.setTag(status);
        chip.setCheckable(true);
        chip.setClickable(true);
        chip.setChipMinHeight(getResources().getDimension(R.dimen.space_32));
        binding.chipGroupPhotoFilters.addView(chip);
        if (status.isEmpty()) {
            chip.setChecked(true);
        }
    }

    private void refresh() {
        if (binding == null) {
            return;
        }
        List<PhotoAssetEntity> photos = repository.getPhotosByStatus(selectedStatus);
        adapter.setItems(photos);
        binding.tvPhotoPendingCount.setText(
                repository.countByStatus(PhotoRepository.STATUS_PENDING) + " pending review");
        binding.tvPhotoPublishedCount.setText(
                repository.countByStatus(PhotoRepository.STATUS_PUBLISHED) + " published");
        binding.tvPhotoEmpty.setVisibility(photos.isEmpty() ? View.VISIBLE : View.GONE);
        binding.rvPhotoLibrary.setVisibility(photos.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void onPhotoPicked(@Nullable Uri uri) {
        if (uri == null || binding == null) {
            return;
        }
        Context appContext = requireContext().getApplicationContext();
        String replaceId = pendingReplaceId;
        pendingReplaceId = null;
        importExecutor.execute(() -> {
            try {
                PhotoStorage.ImportedPhoto imported = PhotoStorage.importImage(appContext, uri);
                Activity activity = getActivity();
                if (activity != null) {
                    activity.runOnUiThread(() -> handleImported(imported, replaceId));
                }
            } catch (IOException error) {
                Activity activity = getActivity();
                if (activity != null) {
                    activity.runOnUiThread(() -> Toast.makeText(requireContext(),
                            error.getMessage() == null ? "Upload failed." : error.getMessage(),
                            Toast.LENGTH_LONG).show());
                }
            }
        });
    }

    private void handleImported(PhotoStorage.ImportedPhoto imported, String replaceId) {
        if (binding == null) {
            return;
        }
        if (!TextUtils.isEmpty(replaceId)) {
            PhotoAssetEntity existing = repository.getPhoto(replaceId);
            if (existing == null) {
                Toast.makeText(requireContext(), "The photograph no longer exists.", Toast.LENGTH_LONG).show();
                return;
            }
            repository.replaceImage(existing, imported, PhotoRepository.ACTOR_LOCAL);
            refresh();
            Toast.makeText(requireContext(), "Image replaced. Review restarted at draft.", Toast.LENGTH_LONG).show();
            return;
        }

        PhotoAssetEntity created = repository.createImportedPhoto(imported, PhotoRepository.ACTOR_LOCAL);
        refresh();
        showEditDialog(created);
    }

    private void showActions(PhotoAssetEntity item, View anchor) {
        PopupMenu popup = new PopupMenu(requireContext(), anchor);
        popup.getMenu().add(0, ACTION_PREVIEW, 0, "Preview");
        popup.getMenu().add(0, ACTION_EDIT, 1, "Edit details");
        popup.getMenu().add(0, ACTION_HISTORY, 2, "History");
        popup.getMenu().add(0, ACTION_MOVE_UP, 3, "Move up");
        popup.getMenu().add(0, ACTION_MOVE_DOWN, 4, "Move down");
        popup.getMenu().add(0, ACTION_REPLACE, 5, "Replace image");

        if (PhotoRepository.STATUS_DRAFT.equals(item.status)
                || PhotoRepository.STATUS_REJECTED.equals(item.status)) {
            popup.getMenu().add(0, ACTION_SUBMIT, 6, "Submit for review");
        }
        if (PhotoRepository.STATUS_PENDING.equals(item.status)) {
            popup.getMenu().add(0, ACTION_APPROVE, 6, "Approve");
            popup.getMenu().add(0, ACTION_REJECT, 7, "Reject");
        }
        if (PhotoRepository.STATUS_APPROVED.equals(item.status)) {
            popup.getMenu().add(0, ACTION_PUBLISH, 6, "Publish");
            popup.getMenu().add(0, ACTION_REJECT, 7, "Reject");
        }
        if (PhotoRepository.STATUS_PUBLISHED.equals(item.status)) {
            popup.getMenu().add(0, ACTION_ARCHIVE, 6, "Archive / unpublish");
        }
        if (PhotoRepository.STATUS_ARCHIVED.equals(item.status)) {
            popup.getMenu().add(0, ACTION_RESTORE, 6, "Restore to draft");
        }
        popup.getMenu().add(0, ACTION_DELETE, 20, "Delete");

        popup.setOnMenuItemClickListener(menuItem -> {
            handleAction(item, menuItem.getItemId());
            return true;
        });
        popup.show();
    }

    private void handleAction(PhotoAssetEntity item, int action) {
        switch (action) {
            case ACTION_PREVIEW:
                showPreview(item);
                break;
            case ACTION_EDIT:
                showEditDialog(item);
                break;
            case ACTION_HISTORY:
                showHistory(item);
                break;
            case ACTION_SUBMIT:
                if (repository.submitForReview(item, PhotoRepository.ACTOR_LOCAL)) {
                    refresh();
                    Toast.makeText(requireContext(), "Submitted for review.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(requireContext(),
                            "Add a title and alt text before submitting.", Toast.LENGTH_LONG).show();
                    showEditDialog(item);
                }
                break;
            case ACTION_APPROVE:
                if (requireConfirmations(item)) {
                    repository.approve(item, PhotoRepository.ACTOR_LOCAL);
                    refresh();
                }
                break;
            case ACTION_REJECT:
                showRejectionDialog(item);
                break;
            case ACTION_PUBLISH:
                if (requireConfirmations(item)) {
                    repository.publish(item, PhotoRepository.ACTOR_LOCAL);
                    refresh();
                    Toast.makeText(requireContext(), "Published to the gallery.", Toast.LENGTH_SHORT).show();
                }
                break;
            case ACTION_ARCHIVE:
                repository.archive(item, PhotoRepository.ACTOR_LOCAL);
                refresh();
                Toast.makeText(requireContext(), "Archived and removed from public display.", Toast.LENGTH_SHORT).show();
                break;
            case ACTION_RESTORE:
                repository.restore(item, PhotoRepository.ACTOR_LOCAL);
                refresh();
                break;
            case ACTION_MOVE_UP:
                repository.move(item, -1, PhotoRepository.ACTOR_LOCAL);
                refresh();
                break;
            case ACTION_MOVE_DOWN:
                repository.move(item, 1, PhotoRepository.ACTOR_LOCAL);
                refresh();
                break;
            case ACTION_REPLACE:
                pendingReplaceId = item.id;
                photoPicker.launch(new String[]{"image/jpeg", "image/png", "image/webp"});
                break;
            case ACTION_DELETE:
                confirmDelete(item);
                break;
            default:
                break;
        }
    }

    private boolean requireConfirmations(PhotoAssetEntity item) {
        if (item.consentConfirmed && item.identityConfirmed) {
            return true;
        }
        Toast.makeText(requireContext(),
                "Confirm publication consent and identity/caption accuracy in Edit details first.",
                Toast.LENGTH_LONG).show();
        showEditDialog(item);
        return false;
    }

    private void showRejectionDialog(PhotoAssetEntity item) {
        EditText reason = new EditText(requireContext());
        reason.setHint("Reason (optional)");
        int padding = (int) (getResources().getDisplayMetrics().density * 20);
        reason.setPadding(padding, padding, padding, padding);
        new AlertDialog.Builder(requireContext())
                .setTitle("Reject photograph")
                .setView(reason)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Reject", (dialog, which) -> {
                    repository.reject(item, PhotoRepository.ACTOR_LOCAL, reason.getText().toString());
                    refresh();
                })
                .show();
    }

    private void confirmDelete(PhotoAssetEntity item) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete photograph?")
                .setMessage("This removes the library record and its app-private file derivatives. Bundled project drawables are not deleted.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    repository.delete(item, PhotoRepository.ACTOR_LOCAL);
                    refresh();
                })
                .show();
    }

    private void showEditDialog(PhotoAssetEntity item) {
        DialogEditPhotoBinding dialogBinding = DialogEditPhotoBinding.inflate(getLayoutInflater());
        dialogBinding.etPhotoTitle.setText(item.title);
        dialogBinding.etPhotoCaption.setText(item.caption);
        dialogBinding.etPhotoAlt.setText(item.altText);
        dialogBinding.cbPhotoConsent.setChecked(item.consentConfirmed);
        dialogBinding.cbPhotoIdentity.setChecked(item.identityConfirmed);
        dialogBinding.tvEditPhotoHeading.setText(item.status.replace('_', ' ') + " · PHOTO DETAILS");

        List<String> categories = new ArrayList<>();
        for (String category : PhotoRepository.CATEGORIES) {
            categories.add(category);
        }
        if (!categories.contains(item.category)) {
            categories.add(item.category);
        }
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        dialogBinding.spinnerPhotoCategory.setAdapter(categoryAdapter);
        dialogBinding.spinnerPhotoCategory.setSelection(Math.max(0, categories.indexOf(item.category)));

        List<String> placements = new ArrayList<>();
        for (String placement : PhotoRepository.PLACEMENTS) {
            placements.add(placement);
        }
        if (!placements.contains(item.placement)) {
            placements.add(item.placement);
        }
        ArrayAdapter<String> placementAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, placements);
        placementAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        dialogBinding.spinnerPhotoPlacement.setAdapter(placementAdapter);
        dialogBinding.spinnerPhotoPlacement.setSelection(Math.max(0, placements.indexOf(item.placement)));

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", null)
                .setView(dialogBinding.getRoot())
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String title = textOf(dialogBinding.etPhotoTitle);
                    if (title.isEmpty()) {
                        dialogBinding.tilPhotoTitle.setError("Title is required.");
                        return;
                    }
                    dialogBinding.tilPhotoTitle.setError(null);
                    String category = dialogBinding.spinnerPhotoCategory.getSelectedItem() == null
                            ? item.category : dialogBinding.spinnerPhotoCategory.getSelectedItem().toString();
                    String placement = dialogBinding.spinnerPhotoPlacement.getSelectedItem() == null
                            ? item.placement : dialogBinding.spinnerPhotoPlacement.getSelectedItem().toString();
                    repository.updateMetadata(item, title,
                            textOf(dialogBinding.etPhotoCaption),
                            textOf(dialogBinding.etPhotoAlt),
                            category, placement,
                            dialogBinding.cbPhotoConsent.isChecked(),
                            dialogBinding.cbPhotoIdentity.isChecked(),
                            PhotoRepository.ACTOR_LOCAL);
                    refresh();
                    dialog.dismiss();
                }));
        dialog.show();
    }

    private String textOf(android.widget.EditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    private void showPreview(PhotoAssetEntity item) {
        DialogFullscreenPhotoBinding dialogBinding = DialogFullscreenPhotoBinding.inflate(getLayoutInflater());
        Object source = item.bundled
                ? PhotoStorage.resolveDrawable(requireContext(), item.resName)
                : new File(item.displayPath == null ? "" : item.displayPath);
        Glide.with(requireContext())
                .load(source)
                .fitCenter()
                .placeholder(R.drawable.hero_gradient_bg)
                .error(R.drawable.hero_gradient_bg)
                .into(dialogBinding.ivFullscreenPhoto);
        dialogBinding.tvFullscreenTitle.setText(item.title);
        if (TextUtils.isEmpty(item.caption)) {
            dialogBinding.tvFullscreenCaption.setVisibility(View.GONE);
        } else {
            dialogBinding.tvFullscreenCaption.setVisibility(View.VISIBLE);
            dialogBinding.tvFullscreenCaption.setText(item.caption);
        }
        dialogBinding.ivFullscreenPhoto.setContentDescription(
                TextUtils.isEmpty(item.altText) ? item.title : item.altText);

        Dialog dialog = new Dialog(requireContext(), android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.setContentView(dialogBinding.getRoot());
        dialogBinding.btnClosePhoto.setOnClickListener(v -> dialog.dismiss());
        dialogBinding.ivFullscreenPhoto.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void showHistory(PhotoAssetEntity item) {
        List<PhotoAuditEntity> audits = repository.getAuditsForPhoto(item.id);
        StringBuilder message = new StringBuilder();
        if (audits.isEmpty()) {
            message.append("No audit entries yet.");
        } else {
            for (PhotoAuditEntity audit : audits) {
                message.append(repository.formatTimestamp(audit.timestamp))
                        .append(" · ").append(audit.action)
                        .append("\n").append(audit.note)
                        .append("\n\n");
            }
        }
        new AlertDialog.Builder(requireContext())
                .setTitle("History — " + item.title)
                .setMessage(message.toString().trim())
                .setPositiveButton("Close", null)
                .show();
    }

    private void showAuditLog() {
        List<PhotoAuditEntity> audits = repository.getRecentAudits(50);
        StringBuilder message = new StringBuilder();
        if (audits.isEmpty()) {
            message.append("No audit entries yet.");
        } else {
            for (PhotoAuditEntity audit : audits) {
                message.append(repository.formatTimestamp(audit.timestamp))
                        .append(" · ").append(audit.action);
                if (!TextUtils.isEmpty(audit.photoTitle)) {
                    message.append(" · ").append(audit.photoTitle);
                }
                message.append("\n").append(audit.actor)
                        .append("\n\n");
            }
        }
        new AlertDialog.Builder(requireContext())
                .setTitle("Photo library audit trail")
                .setMessage(message.toString().trim())
                .setPositiveButton("Close", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
        adapter = null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        importExecutor.shutdownNow();
    }
}
