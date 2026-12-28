package org.dekimu.scholar.fragments;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import org.dekimu.scholar.R;
import org.dekimu.scholar.data.PhotoAuditEntity;
import org.dekimu.scholar.databinding.FragmentManagingDirectorBinding;
import org.dekimu.scholar.repositories.PhotoRepository;

import java.util.List;

/**
 * Managing Director operational portal.
 *
 * Release builds require the device credential before the management surface
 * is shown. This is a local device gate, not a replacement for server-side
 * role authorization. Debug builds bypass the gate so the offline interface
 * can be inspected during development.
 */
public class ManagingDirectorFragment extends Fragment {

    private FragmentManagingDirectorBinding binding;
    private boolean accessGranted;

    private final ActivityResultLauncher<Intent> deviceAuthLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    accessGranted = true;
                    if (binding != null) {
                        binding.getRoot().setVisibility(View.VISIBLE);
                        binding.tvPortalSecurityNote.setText(
                                "Device credential verified on this device. Shared roles and audit retention still require a backend.");
                        refreshDashboard();
                    }
                } else {
                    Toast.makeText(requireContext(),
                            "Managing Director access was not verified.", Toast.LENGTH_LONG).show();
                    requireActivity().getOnBackPressedDispatcher().onBackPressed();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentManagingDirectorBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        NavController navController = Navigation.findNavController(view);

        binding.btnOpenAdmin.setOnClickListener(v -> navController.navigate(R.id.action_managing_director_to_admin));
        binding.btnOpenFounder.setOnClickListener(v -> navController.navigate(R.id.action_managing_director_to_founder));
        binding.btnOpenChapters.setOnClickListener(v -> navController.navigate(R.id.action_managing_director_to_chapters));
        binding.btnOpenGallery.setOnClickListener(v -> navController.navigate(R.id.action_managing_director_to_gallery));
        binding.btnOpenPhotoLibrary.setOnClickListener(v ->
                navController.navigate(R.id.action_managing_director_to_photo_library));

        refreshDashboard();
        configureAccessGate(navController);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null) {
            refreshDashboard();
        }
    }

    private void configureAccessGate(NavController navController) {
        boolean debuggable = (requireContext().getApplicationInfo().flags
                & ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        if (debuggable) {
            accessGranted = true;
            binding.tvPortalSecurityNote.setText(
                    "Development build: device-credential gate bypassed. Release builds enforce the gate; backend role authorization is still required.");
            return;
        }
        if (accessGranted) {
            return;
        }

        KeyguardManager keyguard = (KeyguardManager) requireContext()
                .getSystemService(Context.KEYGUARD_SERVICE);
        if (keyguard == null || !keyguard.isDeviceSecure()) {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Device security required")
                    .setMessage("Set a secure screen lock on this device before opening the Managing Director portal.")
                    .setCancelable(false)
                    .setPositiveButton("Return", (dialog, which) -> navController.navigateUp())
                    .show();
            return;
        }

        Intent intent = keyguard.createConfirmDeviceCredentialIntent(
                "DEKIMU Managing Director",
                "Confirm device credentials to open the management area");
        if (intent == null) {
            Toast.makeText(requireContext(),
                    "Device credential confirmation is unavailable.", Toast.LENGTH_LONG).show();
            navController.navigateUp();
            return;
        }
        binding.getRoot().setVisibility(View.INVISIBLE);
        deviceAuthLauncher.launch(intent);
    }

    private void refreshDashboard() {
        if (binding == null) {
            return;
        }
        PhotoRepository photos = PhotoRepository.getInstance(requireContext());
        binding.tvMdPhotoPending.setText(String.valueOf(
                photos.countByStatus(PhotoRepository.STATUS_PENDING)));
        binding.tvMdPhotoPublished.setText(String.valueOf(
                photos.countByStatus(PhotoRepository.STATUS_PUBLISHED)));

        List<PhotoAuditEntity> audits = photos.getRecentAudits(3);
        if (audits.isEmpty()) {
            binding.tvMdPhotoAudit.setText("No library activity yet.");
            return;
        }
        StringBuilder summary = new StringBuilder();
        for (PhotoAuditEntity audit : audits) {
            if (summary.length() > 0) {
                summary.append('\n');
            }
            summary.append(photos.formatTimestamp(audit.timestamp))
                    .append(" · ")
                    .append(audit.action);
            if (audit.photoTitle != null && !audit.photoTitle.isEmpty()) {
                summary.append(" · ").append(audit.photoTitle);
            }
        }
        binding.tvMdPhotoAudit.setText(summary.toString());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
