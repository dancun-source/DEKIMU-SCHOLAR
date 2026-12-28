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

import org.dekimu.scholar.R;
import org.dekimu.scholar.databinding.FragmentHomeBinding;

/**
 * Home is the editorial front door to the DEKIMU SPACE ecosystem.
 * Every image is a local project asset so the core experience works offline.
 */
public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        wireNavigation(Navigation.findNavController(view));
    }

    private void wireNavigation(NavController navController) {
        binding.ivProfileAvatar.setOnClickListener(v ->
                navController.navigate(R.id.nav_profile));

        binding.btnExploreDekimu.setOnClickListener(v ->
                navController.navigate(R.id.action_home_to_about));
        binding.btnAboutDekimu.setOnClickListener(v ->
                navController.navigate(R.id.action_home_to_about));
        binding.btnManagingDirector.setOnClickListener(v ->
                navController.navigate(R.id.action_home_to_managing_director));

        binding.cardPillar1.setOnClickListener(v ->
                navController.navigate(R.id.action_home_to_pillars));
        binding.cardPillar2.setOnClickListener(v ->
                navController.navigate(R.id.action_home_to_pillars));
        binding.cardPillar3.setOnClickListener(v ->
                navController.navigate(R.id.action_home_to_pillars));
        binding.cardPillar4.setOnClickListener(v ->
                navController.navigate(R.id.action_home_to_pillars));

        binding.btnExploreOpportunities.setOnClickListener(v ->
                navController.navigate(R.id.action_home_to_opportunities));

        binding.btnLearnResources.setOnClickListener(v ->
                navController.navigate(R.id.action_home_to_learn));
        binding.btnPrograms.setOnClickListener(v ->
                navController.navigate(R.id.action_home_to_catalogue));

        binding.cardChapters.setOnClickListener(v ->
                navController.navigate(R.id.action_home_to_chapter));

        binding.btnReadStory.setOnClickListener(v ->
                navController.navigate(R.id.action_home_to_founder));


        binding.cardFeaturedLumumba.setOnClickListener(v ->
                navController.navigate(R.id.action_home_to_gallery));
        binding.cardSession1.setOnClickListener(v ->
                navController.navigate(R.id.action_home_to_gallery));
        binding.cardSession2.setOnClickListener(v ->
                navController.navigate(R.id.action_home_to_gallery));
        binding.cardSession3.setOnClickListener(v ->
                navController.navigate(R.id.action_home_to_gallery));
        binding.cardSession4.setOnClickListener(v ->
                navController.navigate(R.id.action_home_to_gallery));
        binding.btnViewGallery.setOnClickListener(v ->
                navController.navigate(R.id.action_home_to_gallery));

        binding.btnEnrollCta.setOnClickListener(v ->
                navController.navigate(R.id.action_home_to_enrollment));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
