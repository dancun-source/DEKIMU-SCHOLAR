package org.dekimu.scholar.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import org.dekimu.scholar.R;
import org.dekimu.scholar.databinding.FragmentAuthBinding;

/** Account entry screen. It never claims to authenticate without a backend. */
public class AuthFragment extends Fragment {

    private static final String STATE_SIGNUP = "signup_mode";

    private FragmentAuthBinding binding;
    private boolean signupMode = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAuthBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (savedInstanceState != null) {
            signupMode = savedInstanceState.getBoolean(STATE_SIGNUP, false);
        }

        binding.btnLoginMode.setOnClickListener(v -> setMode(false));
        binding.btnSignupMode.setOnClickListener(v -> setMode(true));
        binding.btnAuthSubmit.setOnClickListener(v -> submit());
        binding.etAuthPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submit();
                return true;
            }
            return false;
        });

        setMode(signupMode);
    }

    private void setMode(boolean signup) {
        signupMode = signup;
        binding.tilAuthName.setVisibility(signup ? View.VISIBLE : View.GONE);
        binding.btnAuthSubmit.setText(signup ? "CREATE ACCOUNT" : "LOGIN");
        binding.tvAuthNote.setText(signup
                ? "Offline build: DEKIMU account creation is not connected yet. No credentials are stored or sent."
                : "Offline build: login is not connected yet. No credentials are stored or sent. Contact info@dekimu.org for access.");

        binding.tilAuthName.setError(null);
        binding.tilAuthEmail.setError(null);
        binding.tilAuthPassword.setError(null);

        if (signup) {
            binding.btnSignupMode.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.gold_600));
            binding.btnSignupMode.setTextColor(ContextCompat.getColor(requireContext(), R.color.navy_950));
            binding.btnLoginMode.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.surface_variant));
            binding.btnLoginMode.setTextColor(ContextCompat.getColor(requireContext(), R.color.ink_700));
        } else {
            binding.btnLoginMode.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.navy_900));
            binding.btnLoginMode.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
            binding.btnSignupMode.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.surface_variant));
            binding.btnSignupMode.setTextColor(ContextCompat.getColor(requireContext(), R.color.ink_700));
        }
    }

    private void submit() {
        if (binding == null) {
            return;
        }

        String name = text(binding.etAuthName);
        String email = text(binding.etAuthEmail);
        String password = text(binding.etAuthPassword);

        binding.tilAuthName.setError(null);
        binding.tilAuthEmail.setError(null);
        binding.tilAuthPassword.setError(null);

        if (signupMode && TextUtils.isEmpty(name)) {
            binding.tilAuthName.setError("Enter your full name.");
            binding.etAuthName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email) || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilAuthEmail.setError("Enter a valid email address.");
            binding.etAuthEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            binding.tilAuthPassword.setError("Enter your password.");
            binding.etAuthPassword.requestFocus();
            return;
        }

        if (signupMode && password.length() < 6) {
            binding.tilAuthPassword.setError("Use at least 6 characters.");
            binding.etAuthPassword.requestFocus();
            return;
        }

        new AlertDialog.Builder(requireContext())
                .setTitle(signupMode ? "Account creation is offline" : "Login is offline")
                .setMessage("This build does not send or store credentials. Contact info@dekimu.org to have DEKIMU set up or restore your account.")
                .setPositiveButton("OK", null)
                .show();
    }

    private String text(android.widget.EditText field) {
        return field.getText() != null ? field.getText().toString().trim() : "";
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_SIGNUP, signupMode);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
