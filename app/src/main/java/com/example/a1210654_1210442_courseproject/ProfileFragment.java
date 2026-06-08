package com.example.a1210654_1210442_courseproject;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ProfileFragment extends Fragment {

    private TextInputLayout tilProfileEmail, tilProfileFirstName, tilProfileLastName;
    private TextInputLayout tilOldPassword, tilNewPassword, tilConfirmNewPassword;
    private TextInputEditText etProfileEmail, etProfileFirstName, etProfileLastName;
    private TextInputEditText etOldPassword, etNewPassword, etConfirmNewPassword;
    private Button btnUpdateProfile, btnChangePassword;
    private DatabaseHelper dbHelper;
    private String userEmail;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        if (getActivity() instanceof HomeActivity) {
            HomeActivity homeActivity = (HomeActivity) getActivity();
            dbHelper = homeActivity.getDbHelper();
            userEmail = homeActivity.getCurrentUserEmail();
        }

        initViews(view);
        loadUserProfile();
        setupListeners();

        return view;
    }

    private void initViews(View view) {
        tilProfileEmail = view.findViewById(R.id.tilProfileEmail);
        tilProfileFirstName = view.findViewById(R.id.tilProfileFirstName);
        tilProfileLastName = view.findViewById(R.id.tilProfileLastName);
        tilOldPassword = view.findViewById(R.id.tilOldPassword);
        tilNewPassword = view.findViewById(R.id.tilNewPassword);
        tilConfirmNewPassword = view.findViewById(R.id.tilConfirmNewPassword);

        etProfileEmail = view.findViewById(R.id.etProfileEmail);
        etProfileFirstName = view.findViewById(R.id.etProfileFirstName);
        etProfileLastName = view.findViewById(R.id.etProfileLastName);
        etOldPassword = view.findViewById(R.id.etOldPassword);
        etNewPassword = view.findViewById(R.id.etNewPassword);
        etConfirmNewPassword = view.findViewById(R.id.etConfirmNewPassword);

        btnUpdateProfile = view.findViewById(R.id.btnUpdateProfile);
        btnChangePassword = view.findViewById(R.id.btnChangePassword);
    }

    private void loadUserProfile() {
        etProfileEmail.setText(userEmail);

        // Load first and last name from database
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT first_name, last_name FROM users WHERE email = ?",
                new String[]{userEmail.toLowerCase()});

        if (cursor.moveToFirst()) {
            String firstName = cursor.getString(0);
            String lastName = cursor.getString(1);
            etProfileFirstName.setText(firstName);
            etProfileLastName.setText(lastName);
        }
        cursor.close();
    }

    private void setupListeners() {
        btnUpdateProfile.setOnClickListener(v -> updateProfile());
        btnChangePassword.setOnClickListener(v -> changePassword());
    }

    private void updateProfile() {
        clearErrors();

        String firstName = etProfileFirstName.getText().toString().trim();
        String lastName = etProfileLastName.getText().toString().trim();

        boolean hasError = false;

        if (!ValidationHelper.isValidName(firstName)) {
            tilProfileFirstName.setError("3-10 characters required");
            hasError = true;
        }

        if (!ValidationHelper.isValidName(lastName)) {
            tilProfileLastName.setError("3-10 characters required");
            hasError = true;
        }

        if (hasError) return;

        boolean success = dbHelper.updateUserProfile(userEmail, firstName, lastName);

        if (success) {
            Toast.makeText(requireContext(), "Profile updated successfully!", Toast.LENGTH_SHORT).show();
            // Update the navigation header
            if (getActivity() instanceof HomeActivity) {
                ((HomeActivity) getActivity()).onCreate(null);
            }
        } else {
            Toast.makeText(requireContext(), "Failed to update profile", Toast.LENGTH_SHORT).show();
        }
    }

    private void changePassword() {
        clearPasswordErrors();

        String oldPassword = etOldPassword.getText().toString();
        String newPassword = etNewPassword.getText().toString();
        String confirmPassword = etConfirmNewPassword.getText().toString();

        boolean hasError = false;

        if (oldPassword.isEmpty()) {
            tilOldPassword.setError("Current password is required");
            hasError = true;
        }

        if (!ValidationHelper.isValidPassword(newPassword)) {
            tilNewPassword.setError("6-12 chars, 1 uppercase, 1 lowercase, 1 number");
            hasError = true;
        }

        if (!ValidationHelper.passwordsMatch(newPassword, confirmPassword)) {
            tilConfirmNewPassword.setError("Passwords do not match");
            hasError = true;
        }

        if (hasError) return;

        boolean success = dbHelper.updateUserPassword(userEmail, oldPassword, newPassword);

        if (success) {
            Toast.makeText(requireContext(), "Password changed successfully!", Toast.LENGTH_SHORT).show();
            // Clear password fields
            etOldPassword.setText("");
            etNewPassword.setText("");
            etConfirmNewPassword.setText("");
        } else {
            tilOldPassword.setError("Current password is incorrect");
            Toast.makeText(requireContext(), "Failed to change password", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearErrors() {
        tilProfileFirstName.setError(null);
        tilProfileLastName.setError(null);
    }

    private void clearPasswordErrors() {
        tilOldPassword.setError(null);
        tilNewPassword.setError(null);
        tilConfirmNewPassword.setError(null);
    }
}

