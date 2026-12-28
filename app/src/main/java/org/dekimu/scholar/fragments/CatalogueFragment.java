package org.dekimu.scholar.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import org.dekimu.scholar.R;
import org.dekimu.scholar.adapters.CatalogueAdapter;
import org.dekimu.scholar.databinding.FragmentCatalogueBinding;
import org.dekimu.scholar.models.CatalogueItem;
import org.dekimu.scholar.repositories.DataRepository;

import java.util.ArrayList;
import java.util.List;

public class CatalogueFragment extends Fragment {

    private FragmentCatalogueBinding binding;
    private final DataRepository repository = DataRepository.getInstance();
    private List<CatalogueItem> allItems;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCatalogueBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        allItems = repository.getCatalogue();
        binding.rvCatalogueList.setLayoutManager(new LinearLayoutManager(requireContext()));
        updateCatalogueList(allItems);

        binding.chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int selectedId = checkedIds.get(0);
            if (selectedId == R.id.chipAll) {
                updateCatalogueList(allItems);
            } else if (selectedId == R.id.chipSpeaking) {
                filterByCategory("Public Speaking");
            } else if (selectedId == R.id.chipLeadership) {
                filterByCategory("Leadership");
            } else if (selectedId == R.id.chipMental) {
                filterByCategory("Mental Health");
            } else if (selectedId == R.id.chipAcademics) {
                filterByCategory("Academics");
            }
        });
    }

    private void filterByCategory(String category) {
        List<CatalogueItem> filtered = new ArrayList<>();
        for (CatalogueItem item : allItems) {
            if (item.getCategory().equalsIgnoreCase(category)) {
                filtered.add(item);
            }
        }
        updateCatalogueList(filtered);
    }

    private void updateCatalogueList(List<CatalogueItem> items) {
        CatalogueAdapter adapter = new CatalogueAdapter(items, this::showCatalogueDetails);
        binding.rvCatalogueList.setAdapter(adapter);
    }

    private void showCatalogueDetails(CatalogueItem item) {
        new AlertDialog.Builder(requireContext())
                .setTitle(item.getTitle())
                .setMessage("Category: " + item.getCategory() + "\n\n" + item.getDescription() + "\n\nJoin this session through the DEKIMU cohort dashboard.")
                .setPositiveButton("Close", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
