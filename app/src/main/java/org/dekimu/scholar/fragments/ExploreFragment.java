package org.dekimu.scholar.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import org.dekimu.scholar.R;
import org.dekimu.scholar.adapters.LeadershipAdapter;
import org.dekimu.scholar.databinding.FragmentExploreBinding;
import org.dekimu.scholar.repositories.DataRepository;

public class ExploreFragment extends Fragment {

    private FragmentExploreBinding binding;
    private final DataRepository repository = DataRepository.getInstance();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentExploreBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        NavController navController = Navigation.findNavController(view);

        binding.cardExploreScholarships.setOnClickListener(v ->
                navController.navigate(R.id.action_explore_to_scholarships));

        binding.cardExplorePillars.setOnClickListener(v ->
                navController.navigate(R.id.action_explore_to_pillars));

        binding.cardExploreCatalogue.setOnClickListener(v ->
                navController.navigate(R.id.action_explore_to_catalogue));

        binding.cardExploreAbout.setOnClickListener(v ->
                navController.navigate(R.id.action_explore_to_about));

        // Leadership list
        binding.rvLeadershipTeam.setLayoutManager(new LinearLayoutManager(requireContext()));
        LeadershipAdapter adapter = new LeadershipAdapter(repository.getLeadershipTeam());
        binding.rvLeadershipTeam.setAdapter(adapter);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
