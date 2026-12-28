package org.dekimu.scholar.fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import org.dekimu.scholar.R;
import org.dekimu.scholar.adapters.ChapterEventsAdapter;
import org.dekimu.scholar.adapters.LeadershipAdapter;
import org.dekimu.scholar.databinding.FragmentChapterBinding;
import org.dekimu.scholar.models.Chapter;
import org.dekimu.scholar.models.ChapterEventItem;
import org.dekimu.scholar.repositories.DataRepository;

import java.util.ArrayList;
import java.util.List;

/** Data-driven chapter portal. No institution name is hard-coded into the platform. */
public class ChapterFragment extends Fragment {

    private FragmentChapterBinding binding;
    private final DataRepository repository = DataRepository.getInstance();
    private List<Chapter> chapters = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentChapterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        chapters = repository.getChapters();
        NavController navController = Navigation.findNavController(view);

        List<String> names = new ArrayList<>();
        for (Chapter chapter : chapters) {
            names.add(chapter.getName());
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, names);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerChapters.setAdapter(adapter);
        binding.spinnerChapters.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View itemView, int position, long id) {
                renderChapter(chapters.get(position));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                if (!chapters.isEmpty()) {
                    renderChapter(chapters.get(0));
                }
            }
        });

        binding.btnChapterOpportunities.setOnClickListener(v ->
                navController.navigate(R.id.action_chapter_to_opportunities));

        binding.rvChapterEvents.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvChapterEvents.setAdapter(new ChapterEventsAdapter(repository.getChapterEvents(), this::onEventClick));

        binding.rvChapterLeaders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvChapterLeaders.setAdapter(new LeadershipAdapter(repository.getLeadershipTeam()));
    }

    private void renderChapter(Chapter chapter) {
        binding.tvChapterName.setText(chapter.getName());
        binding.tvChapterMeta.setText(chapter.getInstitution() + " · " + chapter.getLocation());
        binding.tvChapterDescription.setText(chapter.getDescription());
        binding.ivChapterHero.setImageResource(chapter.getImageResId());

        binding.llChapterDashboard.removeAllViews();
        addDashboardRow("OVERVIEW", chapter.getDescription());
        addDashboardRow("ABOUT THE CHAPTER", chapter.getDescription());
        addDashboardRow("LEADERSHIP", chapter.getLeadership());
        addDashboardRow("ACTIVITIES", chapter.getActivities());
        addDashboardRow("ANNOUNCEMENTS", chapter.getAnnouncements());
        addDashboardRow("LEARNING", chapter.getLearning());
        addDashboardRow("OPPORTUNITIES", chapter.getOpportunities());
        addDashboardRow("GALLERY", chapter.getGallery());
        addDashboardRow("MEMBERS / COMMUNITY", chapter.getMembers());
        addDashboardRow("CONTACT", chapter.getContact());

        binding.btnJoinChapter.setOnClickListener(v ->
                new AlertDialog.Builder(requireContext())
                        .setTitle("Connect with " + chapter.getName())
                        .setMessage("Contact DEKIMU to be linked with this chapter.")
                        .setPositiveButton("Email DEKIMU", (dialog, which) -> {
                            Intent intent = new Intent(Intent.ACTION_SENDTO);
                            intent.setData(Uri.parse("mailto:" + chapter.getContact()));
                            intent.putExtra(Intent.EXTRA_SUBJECT, "DEKIMU Chapter enquiry");
                            if (intent.resolveActivity(requireContext().getPackageManager()) != null) {
                                startActivity(intent);
                            } else {
                                Toast.makeText(requireContext(), chapter.getContact(), Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("Close", null)
                        .show());
    }

    private void addDashboardRow(String label, String content) {
        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.VERTICAL);
        row.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.navy_800));
        row.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(10);
        row.setLayoutParams(params);

        TextView labelView = new TextView(requireContext());
        labelView.setText(label);
        labelView.setTextColor(ContextCompat.getColor(requireContext(), R.color.gold_600));
        labelView.setTextSize(11);
        labelView.setTypeface(null, android.graphics.Typeface.BOLD);
        row.addView(labelView);

        TextView contentView = new TextView(requireContext());
        contentView.setText(content);
        contentView.setTextColor(ContextCompat.getColor(requireContext(), R.color.ink_300));
        contentView.setTextSize(14);
        LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        contentParams.topMargin = dp(6);
        contentView.setLayoutParams(contentParams);
        row.addView(contentView);

        binding.llChapterDashboard.addView(row);
    }

    private void onEventClick(ChapterEventItem item) {
        new AlertDialog.Builder(requireContext())
                .setTitle(item.getTitle())
                .setMessage(item.getDescription() + "\n\nSchedule: " + item.getEventDate()
                        + "\nLocation: " + item.getLocation())
                .setPositiveButton("Close", null)
                .show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
