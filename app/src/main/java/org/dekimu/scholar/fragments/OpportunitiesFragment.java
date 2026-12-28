package org.dekimu.scholar.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import org.dekimu.scholar.R;
import org.dekimu.scholar.databinding.FragmentOpportunitiesBinding;
import org.dekimu.scholar.models.OpportunityCategory;
import org.dekimu.scholar.models.ScholarshipItem;
import org.dekimu.scholar.repositories.DataRepository;
import org.dekimu.scholar.sync.ContentSyncManager;

import java.util.List;

/**
 * Expandable hub for the opportunity taxonomy. Categories come from the repository,
 * so new types can be added without rebuilding this screen.
 */
public class OpportunitiesFragment extends Fragment {

    private FragmentOpportunitiesBinding binding;
    private final DataRepository repository = DataRepository.getInstance();
    private ContentSyncManager syncManager;
    private final ContentSyncManager.Listener syncListener = this::onSyncStateChanged;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOpportunitiesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        NavController navController = Navigation.findNavController(view);
        binding.btnBrowseScholarships.setOnClickListener(v ->
                navController.navigate(R.id.action_opportunities_to_scholarships));

        syncManager = ContentSyncManager.getInstance(requireContext());
        syncManager.addListener(syncListener);

        renderCategories(navController);
        renderRecent(navController);
    }

    private void onSyncStateChanged(ContentSyncManager.State state, String message) {
        if (binding == null || state != ContentSyncManager.State.SYNCED) {
            return;
        }
        NavController navController = Navigation.findNavController(requireView());
        renderCategories(navController);
        renderRecent(navController);
    }

    private void renderCategories(NavController navController) {
        binding.llOpportunityCategories.removeAllViews();
        for (OpportunityCategory category : repository.getOpportunityCategories()) {
            addRow(binding.llOpportunityCategories, category.getLabel(),
                    category.getDescription(), navController);
        }
    }

    private void renderRecent(NavController navController) {
        binding.llRecentOpportunities.removeAllViews();
        List<ScholarshipItem> recent = repository.getRecentlyAddedScholarships();
        binding.tvRecentEmpty.setVisibility(recent.isEmpty() ? View.VISIBLE : View.GONE);
        for (ScholarshipItem item : recent) {
            addRow(binding.llRecentOpportunities, item.getTitle(),
                    item.getInstitution() + " · " + item.getComputedStatus(), navController);
        }
    }

    private void addRow(LinearLayout parent, String title, String detail, NavController navController) {
        com.google.android.material.card.MaterialCardView card =
                new com.google.android.material.card.MaterialCardView(requireContext());
        card.setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.surface_white));
        card.setStrokeColor(ContextCompat.getColor(requireContext(), R.color.line));
        card.setStrokeWidth(dp(1));
        card.setRadius(dp(16));
        card.setCardElevation(0);

        LinearLayout content = new LinearLayout(requireContext());
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(16), dp(16), dp(16));
        TextView heading = new TextView(requireContext());
        heading.setTextAppearance(R.style.TextAppearance_Dekimu_CardTitle);
        heading.setText(title);
        content.addView(heading);
        TextView body = new TextView(requireContext());
        body.setTextAppearance(R.style.TextAppearance_Dekimu_Body);
        body.setPadding(0, dp(4), 0, 0);
        body.setText(detail);
        content.addView(body);
        card.addView(content);

        card.setOnClickListener(v ->
                navController.navigate(R.id.action_opportunities_to_scholarships));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(12);
        parent.addView(card, params);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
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
