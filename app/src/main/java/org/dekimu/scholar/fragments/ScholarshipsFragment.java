package org.dekimu.scholar.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import org.dekimu.scholar.R;
import org.dekimu.scholar.adapters.ScholarshipsAdapter;
import org.dekimu.scholar.databinding.FragmentScholarshipsBinding;
import org.dekimu.scholar.models.OpportunityStatus;
import org.dekimu.scholar.models.ScholarshipItem;
import org.dekimu.scholar.repositories.DataRepository;
import org.dekimu.scholar.sync.ContentSyncManager;

import java.util.ArrayList;
import java.util.List;

public class ScholarshipsFragment extends Fragment {

    private FragmentScholarshipsBinding binding;
    private ScholarshipsAdapter adapter;
    private final DataRepository repository = DataRepository.getInstance();
    private List<ScholarshipItem> allScholarships = new ArrayList<>();
    private ContentSyncManager syncManager;
    private final ContentSyncManager.Listener syncListener = this::onSyncStateChanged;

    private String statusFilter = "ALL";
    private String countryFilter = "ALL";
    private String universityFilter = "ALL";
    private String levelFilter = "ALL";
    private String fieldFilter = "ALL";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentScholarshipsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        allScholarships = repository.getScholarships();
        updateLastUpdatedLabel();
        syncManager = ContentSyncManager.getInstance(requireContext());
        syncManager.addListener(syncListener);
        binding.rvScholarships.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ScholarshipsAdapter(allScholarships, this::onScholarshipClick,
                item -> repository.toggleBookmark(item.getId()));
        binding.rvScholarships.setAdapter(adapter);

        setupStatusChips();
        setupSpinners();
        setupSearch();
        filterScholarships();
    }

    private void updateLastUpdatedLabel() {
        binding.tvLastUpdated.setText("Last updated: " + repository.getLastUpdated()
                + " · saved on this device; available offline");
    }

    private void onSyncStateChanged(ContentSyncManager.State state, String message) {
        if (binding == null || state != ContentSyncManager.State.SYNCED) {
            return;
        }
        allScholarships = repository.getScholarships();
        updateLastUpdatedLabel();
        if (adapter != null) {
            adapter.updateList(allScholarships);
        }
        filterScholarships();
    }

    private void setupStatusChips() {
        binding.chipGroupFilters.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.contains(R.id.chipOpen)) {
                statusFilter = OpportunityStatus.OPEN;
            } else if (checkedIds.contains(R.id.chipClosing)) {
                statusFilter = OpportunityStatus.CLOSING_SOON;
            } else if (checkedIds.contains(R.id.chipUpcoming)) {
                statusFilter = OpportunityStatus.UPCOMING;
            } else if (checkedIds.contains(R.id.chipClosed)) {
                statusFilter = OpportunityStatus.CLOSED;
            } else if (checkedIds.contains(R.id.chipSaved)) {
                statusFilter = "SAVED";
            } else {
                statusFilter = "ALL";
            }
            filterScholarships();
        });
    }

    private void setupSpinners() {
        setupSpinner(binding.spinnerCountry, "All countries", distinctValues(true), value -> countryFilter = value);
        setupSpinner(binding.spinnerUniversity, "All universities", distinctValues(false), value -> universityFilter = value);
        setupSpinner(binding.spinnerLevel, "All levels", levelValues(), value -> levelFilter = value);
        setupSpinner(binding.spinnerField, "All fields", fieldValues(), value -> fieldFilter = value);
        binding.btnClearFilters.setOnClickListener(v -> clearFilters());
    }

    private interface SelectionHandler {
        void onSelected(String value);
    }

    private void setupSpinner(android.widget.Spinner spinner, String allLabel, List<String> values, SelectionHandler handler) {
        ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, new ArrayList<>(values));
        arrayAdapter.remove("ALL");
        arrayAdapter.insert(allLabel, 0);
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(arrayAdapter);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                handler.onSelected(values.get(position));
                filterScholarships();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                handler.onSelected("ALL");
                filterScholarships();
            }
        });
    }

    private List<String> distinctValues(boolean includeCategory) {
        List<String> values = new ArrayList<>();
        values.add("ALL");
        for (ScholarshipItem item : allScholarships) {
            if (includeCategory) {
                addUnique(values, item.getLocation());
                addUnique(values, item.getCategory());
            } else {
                addUnique(values, item.getInstitution());
            }
        }
        return values;
    }

    private List<String> levelValues() {
        List<String> values = new ArrayList<>();
        values.add("ALL");
        for (ScholarshipItem item : allScholarships) {
            addUnique(values, item.getDegreeLevel());
        }
        return values;
    }

    private List<String> fieldValues() {
        List<String> values = new ArrayList<>();
        values.add("ALL");
        for (ScholarshipItem item : allScholarships) {
            addUnique(values, item.getField());
        }
        return values;
    }

    private void addUnique(List<String> values, String value) {
        if (value != null && !value.trim().isEmpty() && !values.contains(value.trim())) {
            values.add(value.trim());
        }
    }

    private void clearFilters() {
        statusFilter = "ALL";
        countryFilter = "ALL";
        universityFilter = "ALL";
        levelFilter = "ALL";
        fieldFilter = "ALL";
        binding.etSearchScholarships.setText("");
        binding.chipAll.setChecked(true);
        binding.spinnerCountry.setSelection(0);
        binding.spinnerUniversity.setSelection(0);
        binding.spinnerLevel.setSelection(0);
        binding.spinnerField.setSelection(0);
    }

    private void setupSearch() {
        binding.etSearchScholarships.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterScholarships();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterScholarships() {
        String query = binding.etSearchScholarships.getText() != null
                ? binding.etSearchScholarships.getText().toString().trim().toLowerCase() : "";

        List<ScholarshipItem> filtered = new ArrayList<>();
        for (ScholarshipItem item : allScholarships) {
            if (!matchesStatus(item)) {
                continue;
            }
            if (!matches("ALL", countryFilter, item.getLocation(), item.getCategory())) {
                continue;
            }
            if (!matches("ALL", universityFilter, item.getInstitution())) {
                continue;
            }
            if (!matches("ALL", levelFilter, item.getDegreeLevel())) {
                continue;
            }
            if (!matches("ALL", fieldFilter, item.getField())) {
                continue;
            }
            if (!matchesQuery(item, query)) {
                continue;
            }
            filtered.add(item);
        }
        adapter.updateList(filtered);
        binding.tvResultCount.setText(filtered.size() + " of " + allScholarships.size() + " opportunities");
    }

    private boolean matchesStatus(ScholarshipItem item) {
        if ("ALL".equals(statusFilter)) {
            return true;
        }
        if ("SAVED".equals(statusFilter)) {
            return item.isBookmarked();
        }
        return statusFilter.equals(item.getComputedStatus());
    }

    private boolean matches(String allValue, String selected, String... candidates) {
        if (allValue.equals(selected)) {
            return true;
        }
        for (String candidate : candidates) {
            if (selected.equalsIgnoreCase(candidate)) {
                return true;
            }
        }
        return false;
    }

    private boolean matchesQuery(ScholarshipItem item, String query) {
        if (TextUtils.isEmpty(query)) {
            return true;
        }
        return contains(item.getTitle(), query)
                || contains(item.getInstitution(), query)
                || contains(item.getLocation(), query)
                || contains(item.getDegreeLevel(), query)
                || contains(item.getField(), query)
                || contains(item.getDescription(), query);
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase().contains(query);
    }

    private void onScholarshipClick(ScholarshipItem item) {
        Bundle args = new Bundle();
        args.putString(ScholarshipDetailFragment.ARG_SCHOLARSHIP_ID, item.getId());
        NavController navController = Navigation.findNavController(requireView());
        navController.navigate(R.id.action_scholarships_to_detail, args);
    }

    @Override
    public void onDestroyView() {
        if (syncManager != null) {
            syncManager.removeListener(syncListener);
        }
        super.onDestroyView();
        binding = null;
    }
}
