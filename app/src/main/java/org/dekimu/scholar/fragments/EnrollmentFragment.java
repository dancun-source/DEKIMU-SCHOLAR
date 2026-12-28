package org.dekimu.scholar.fragments;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import org.dekimu.scholar.databinding.FragmentEnrollmentBinding;

public class EnrollmentFragment extends Fragment {

    private FragmentEnrollmentBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentEnrollmentBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnSubmitEnrollment.setOnClickListener(v -> processEnrollment());
    }

    private void processEnrollment() {
        String name = binding.etFullName.getText() != null ? binding.etFullName.getText().toString().trim() : "";
        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";
        String phone = binding.etPhone.getText() != null ? binding.etPhone.getText().toString().trim() : "";

        binding.etFullName.setError(null);
        binding.etEmail.setError(null);
        binding.etPhone.setError(null);

        if (TextUtils.isEmpty(name)) {
            binding.etFullName.setError("Please enter your name");
            binding.etFullName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email) || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.setError("Please enter a valid email address");
            binding.etEmail.requestFocus();
            return;
        }

        if (!TextUtils.isEmpty(phone) && !phone.matches("[0-9+()\\-\\s]{7,20}")) {
            binding.etPhone.setError("Enter a valid phone number or leave it blank");
            binding.etPhone.requestFocus();
            return;
        }

        String body = "DEKIMU enrollment request\n\n"
                + "Name: " + name + "\n"
                + "Email: " + email + "\n"
                + "Phone: " + (TextUtils.isEmpty(phone) ? "Not provided" : phone) + "\n";

        Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse(
                "mailto:info@dekimu.org"
                        + "?subject=" + Uri.encode("DEKIMU enrollment request")
                        + "&body=" + Uri.encode(body)));

        try {
            startActivity(intent);
        } catch (ActivityNotFoundException exception) {
            new AlertDialog.Builder(requireContext())
                    .setTitle("No email app found")
                    .setMessage("Contact DEKIMU at info@dekimu.org or 0706 822 796 to request enrollment.")
                    .setPositiveButton("Close", null)
                    .show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
