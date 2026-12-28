package org.dekimu.scholar.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.dekimu.scholar.databinding.FragmentPracticeBinding;
import org.dekimu.scholar.learning.LearningProgressStore;

/** Local DEKIMU practice streak only. */
public class PracticeFragment extends Fragment {

    private FragmentPracticeBinding binding;
    private LearningProgressStore progressStore;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPracticeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        progressStore = new LearningProgressStore(requireContext());

        binding.btnRecordPractice.setOnClickListener(v -> {
            progressStore.recordCompletedLesson(5, false);
            Toast.makeText(requireContext(), "DEKIMU practice recorded locally.", Toast.LENGTH_SHORT).show();
            refresh();
        });
        refresh();
    }

    private void refresh() {
        int streak = progressStore.getStreak();
        binding.tvStreak.setText("DEKIMU practice streak: " + streak
                + (streak == 1 ? " day" : " days"));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
