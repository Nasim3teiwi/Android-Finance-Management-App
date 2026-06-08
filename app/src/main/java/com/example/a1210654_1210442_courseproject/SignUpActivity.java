package com.example.a1210654_1210442_courseproject;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class SignUpActivity extends AppCompatActivity {

    private static final String PREF_NAME = "FinanceAppPrefs";
    private static final String KEY_THEME = "app_theme";

    private TextInputLayout tilEmail, tilFirstName, tilLastName, tilPassword, tilConfirmPassword;
    private TextInputEditText etEmail, etFirstName, etLastName, etPassword, etConfirmPassword;
    private Button btnRegister, btnBack;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Apply saved theme
        applyTheme();

        setContentView(R.layout.activity_sign_up);

        dbHelper = new DatabaseHelper(this);
        initViews();
        setupListeners();
    }

    private void applyTheme() {
        SharedPreferences prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        String theme = prefs.getString(KEY_THEME, "light");
        if (theme.equals("dark")) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }


    private void initViews() {
        tilEmail = findViewById(R.id.tilEmail);
        tilFirstName = findViewById(R.id.tilFirstName);
        tilLastName = findViewById(R.id.tilLastName);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);

        etEmail = findViewById(R.id.etEmail);
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        btnRegister = findViewById(R.id.btnRegister);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupListeners() {
        btnRegister.setOnClickListener(v -> attemptRegistration());
        btnBack.setOnClickListener(v -> finish());
    }

    private void attemptRegistration() {
        clearErrors();

        String email = etEmail.getText().toString().trim();
        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();

        boolean hasError = false;

        if (!ValidationHelper.isValidEmail(email)) {
            tilEmail.setError("Enter a valid email address");
            hasError = true;
        } else if (dbHelper.emailExists(email)) {
            tilEmail.setError("Email already registered");
            hasError = true;
        }

        if (!ValidationHelper.isValidName(firstName)) {
            tilFirstName.setError("3-10 characters required");
            hasError = true;
        }

        if (!ValidationHelper.isValidName(lastName)) {
            tilLastName.setError("3-10 characters required");
            hasError = true;
        }

        if (!ValidationHelper.isValidPassword(password)) {
            tilPassword.setError("6-12 chars, 1 uppercase, 1 lowercase, 1 number");
            hasError = true;
        }

        if (!ValidationHelper.passwordsMatch(password, confirmPassword)) {
            tilConfirmPassword.setError("Passwords do not match");
            hasError = true;
        }

        if (hasError) return;

        if (dbHelper.insertUser(email, firstName, lastName, password)) {
            Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Registration failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearErrors() {
        tilEmail.setError(null);
        tilFirstName.setError(null);
        tilLastName.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);
    }
}

