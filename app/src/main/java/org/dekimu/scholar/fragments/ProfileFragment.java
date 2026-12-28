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
import org.dekimu.scholar.databinding.FragmentProfileBinding;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        NavController navController = Navigation.findNavController(view);

        binding.cardProfileAuth.setOnClickListener(v ->
                navController.navigate(R.id.action_profile_to_auth));

        binding.cardProfilePractice.setOnClickListener(v ->
                navController.navigate(R.id.action_profile_to_practice));

        binding.cardProfileEnrollment.setOnClickListener(v ->
                navController.navigate(R.id.nav_enrollment));

        binding.cardProfileFaq.setOnClickListener(v ->
                navController.navigate(R.id.nav_faq));

        binding.cardProfileContact.setOnClickListener(v ->
                navController.navigate(R.id.nav_contact));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
