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

import org.dekimu.scholar.adapters.PillarsAdapter;
import org.dekimu.scholar.databinding.FragmentPillarsBinding;
import org.dekimu.scholar.models.PillarItem;
import org.dekimu.scholar.repositories.DataRepository;

public class PillarsFragment extends Fragment {

    private FragmentPillarsBinding binding;
    private final DataRepository repository = DataRepository.getInstance();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPillarsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.rvPillarsList.setLayoutManager(new LinearLayoutManager(requireContext()));
        PillarsAdapter adapter = new PillarsAdapter(repository.getPillars(), this::showPillarDetailsDialog);
        binding.rvPillarsList.setAdapter(adapter);
    }

    private void showPillarDetailsDialog(PillarItem pillar) {
        new AlertDialog.Builder(requireContext())
                .setTitle(pillar.getTitle())
                .setMessage(pillar.getDetails())
                .setPositiveButton("Close", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
