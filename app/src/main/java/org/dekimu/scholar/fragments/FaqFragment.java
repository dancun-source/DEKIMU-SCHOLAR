package org.dekimu.scholar.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import org.dekimu.scholar.adapters.FaqAdapter;
import org.dekimu.scholar.databinding.FragmentFaqBinding;
import org.dekimu.scholar.repositories.DataRepository;

public class FaqFragment extends Fragment {

    private FragmentFaqBinding binding;
    private final DataRepository repository = DataRepository.getInstance();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFaqBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.rvFaqList.setLayoutManager(new LinearLayoutManager(requireContext()));
        FaqAdapter adapter = new FaqAdapter(repository.getFaqs());
        binding.rvFaqList.setAdapter(adapter);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
