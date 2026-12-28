package org.dekimu.scholar.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import org.dekimu.scholar.adapters.AdminOpportunitiesAdapter;
import org.dekimu.scholar.databinding.DialogAddScholarshipBinding;
import org.dekimu.scholar.databinding.FragmentAdminOpportunitiesBinding;
import org.dekimu.scholar.models.ScholarshipItem;
import org.dekimu.scholar.repositories.DataRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Data-source administration screen. Every operation goes through the
 * OpportunityDataSource contract backed by Room; no static admin mock data.
 */
public class AdminOpportunitiesFragment extends Fragment {

    private FragmentAdminOpportunitiesBinding binding;
    private final DataRepository repository = DataRepository.getInstance();
    private AdminOpportunitiesAdapter adapter;
    private List<ScholarshipItem> items = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminOpportunitiesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new AdminOpportunitiesAdapter(items, this::handleAction);
        binding.rvAdminScholarships.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvAdminScholarships.setAdapter(adapter);
        binding.fabAdminAdd.setOnClickListener(v -> showEditor(null));
        refresh();
    }

    private void refresh() {
        adapter.updateList(repository.getAdminScholarships());
    }

    private void handleAction(ScholarshipItem item, String action) {
        switch (action) {
            case "edit":
                showEditor(item);
                break;
            case "publish":
                repository.publishScholarship(item.getId());
                Toast.makeText(requireContext(), "Published to the local source.", Toast.LENGTH_SHORT).show();
                refresh();
                break;
            case "feature":
                repository.setFeatured(item.getId(), !item.isFeatured());
                refresh();
                break;
            case "close":
                repository.markScholarshipClosed(item.getId());
                Toast.makeText(requireContext(), "Marked as closed.", Toast.LENGTH_SHORT).show();
                refresh();
                break;
            case "archive":
                repository.setArchived(item.getId(), !item.isArchived());
                refresh();
                break;
            case "delete":
                confirmDelete(item);
                break;
            default:
                break;
        }
    }

    private void confirmDelete(ScholarshipItem item) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete opportunity?")
                .setMessage("Delete “" + item.getTitle() + "” from the local source?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    repository.deleteScholarship(item.getId());
                    refresh();
                })
                .show();
    }

    private void showEditor(ScholarshipItem existing) {
        DialogAddScholarshipBinding dialogBinding =
                DialogAddScholarshipBinding.inflate(getLayoutInflater());
        if (existing != null) {
            dialogBinding.etInstitution.setText(existing.getInstitution());
            dialogBinding.etTitle.setText(existing.getTitle());
            dialogBinding.etDegreeLevel.setText(existing.getDegreeLevel());
            dialogBinding.etDeadline.setText(existing.getDeadline());
            dialogBinding.etLocation.setText(existing.getLocation());
            dialogBinding.etApplyUrl.setText(existing.getApplyUrl());
            dialogBinding.etDescription.setText(existing.getDescription());
            dialogBinding.cbIsMcf.setChecked(existing.isMastercardFoundation());
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext())
                .setTitle(existing == null ? "New opportunity" : "Edit opportunity")
                .setView(dialogBinding.getRoot())
                .setNegativeButton("Cancel", null);

        if (existing == null) {
            builder.setPositiveButton("SAVE DRAFT", (dialog, which) -> persist(dialogBinding, null, false));
            builder.setNeutralButton("PUBLISH NOW", (dialog, which) -> persist(dialogBinding, null, true));
        } else {
            builder.setPositiveButton("SAVE CHANGES", (dialog, which) ->
                    persist(dialogBinding, existing, existing.isPublished()));
            if (!existing.isPublished()) {
                builder.setNeutralButton("PUBLISH NOW", (dialog, which) ->
                        persist(dialogBinding, existing, true));
            }
        }
        builder.show();
    }

    private void persist(DialogAddScholarshipBinding dialogBinding,
                         ScholarshipItem existing, boolean published) {
        String institution = text(dialogBinding.etInstitution);
        String title = text(dialogBinding.etTitle);
        if (TextUtils.isEmpty(institution) || TextUtils.isEmpty(title)) {
            Toast.makeText(requireContext(), "Title and university are required.", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = existing != null ? existing.getId() : UUID.randomUUID().toString();
        String addedAt = existing != null ? existing.getAddedAt() : "";
        ScholarshipItem item = new ScholarshipItem(
                id,
                title,
                institution,
                text(dialogBinding.etDegreeLevel),
                text(dialogBinding.etDeadline),
                text(dialogBinding.etApplyUrl),
                text(dialogBinding.etDescription),
                text(dialogBinding.etLocation),
                dialogBinding.cbIsMcf.isChecked(),
                existing != null ? existing.getCategory() : "Africa",
                existing != null ? existing.getEligibility() : "",
                existing != null ? existing.getField() : "",
                existing != null ? existing.getFunding() : "",
                existing != null ? existing.getOpportunityType() : "Scholarship",
                existing != null ? existing.getTags() : "",
                addedAt,
                existing != null && existing.isBookmarked(),
                existing != null && existing.isFeatured(),
                published,
                existing != null && existing.isArchived(),
                existing != null && existing.isClosedOverride()
        );

        if (existing == null && published) {
            repository.addScholarship(item);
        } else if (existing == null) {
            repository.saveDraft(item);
        } else {
            repository.updateScholarship(item);
            if (published) {
                repository.publishScholarship(id);
            }
        }
        Toast.makeText(requireContext(), "Saved to the local source.", Toast.LENGTH_SHORT).show();
        refresh();
    }

    private String text(android.widget.EditText field) {
        return field.getText() != null ? field.getText().toString().trim() : "";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
