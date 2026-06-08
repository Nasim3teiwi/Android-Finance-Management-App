package com.example.a1210654_1210442_courseproject;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class MainActivity extends AppCompatActivity {

    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private CheckBox cbRememberMe;
    private Button btnSignIn, btnSignUp;
    private DatabaseHelper dbHelper;
    private SharedPreferences sharedPreferences;

    private static final String PREF_NAME = "FinanceAppPrefs";
    private static final String KEY_REMEMBERED_EMAIL = "remembered_email";
    private static final String KEY_CURRENT_USER = "current_user";
    private static final String KEY_REMEMBER_ME = "remember_me";
    private static final String KEY_THEME = "app_theme";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Apply saved theme before setContentView
        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        applyTheme();

        setContentView(R.layout.activity_main);

        initViews();
        dbHelper = new DatabaseHelper(this);

        // Remove auto-login logic: always show login screen
        // Only pre-fill email if Remember Me was checked
        String rememberedEmail = sharedPreferences.getString(KEY_REMEMBERED_EMAIL, "");
        boolean rememberMe = sharedPreferences.getBoolean(KEY_REMEMBER_ME, false);
        if (!rememberedEmail.isEmpty()) {
            etEmail.setText(rememberedEmail);
            cbRememberMe.setChecked(rememberMe);
        } else {
            cbRememberMe.setChecked(false);
        }

        // Clear current user on app launch
        sharedPreferences.edit().remove(KEY_CURRENT_USER).apply();

        setupListeners();
    }

    private void initViews() {
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        cbRememberMe = findViewById(R.id.cbRememberMe);
        btnSignIn = findViewById(R.id.btnSignIn);
        btnSignUp = findViewById(R.id.btnSignUp);

        // Apply entrance animations
        animateLoginScreen();
    }

    private void animateLoginScreen() {
        // Animate logo
        View logo = findViewById(R.id.tvTitle);
        if (logo != null) {
            AnimationHelper.fadeInUp(logo, 500, 100);
        }

        // Animate login card
        View loginCard = findViewById(R.id.tilEmail);
        if (loginCard != null && loginCard.getParent() != null && loginCard.getParent().getParent() != null) {
            View card = (View) loginCard.getParent().getParent();
            AnimationHelper.scaleUp(card, 400, 200);
        }

        // Animate buttons
        if (btnSignIn != null) {
            AnimationHelper.fadeInUp(btnSignIn, 300, 400);
        }
        if (btnSignUp != null) {
            AnimationHelper.fadeInUp(btnSignUp, 300, 500);
        }
    }

    private void setupListeners() {
        btnSignIn.setOnClickListener(v -> {
            // Button press animation
            AnimationHelper.pulseAnimation(v);
            attemptSignIn();
        });
        btnSignUp.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SignUpActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
    }

    private void attemptSignIn() {
        tilEmail.setError(null);
        tilPassword.setError(null);

        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";

        boolean hasError = false;

        if (!ValidationHelper.isValidEmail(email)) {
            tilEmail.setError("Enter a valid email address");
            AnimationHelper.shakeAnimation(tilEmail);
            hasError = true;
        }

        if (password.isEmpty()) {
            tilPassword.setError("Password is required");
            AnimationHelper.shakeAnimation(tilPassword);
            hasError = true;
        }

        if (hasError) return;

        if (dbHelper.validateUser(email, password)) {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString(KEY_CURRENT_USER, email);

            if (cbRememberMe.isChecked()) {
                editor.putString(KEY_REMEMBERED_EMAIL, email);
                editor.putBoolean(KEY_REMEMBER_ME, true);
            } else {
                editor.remove(KEY_REMEMBERED_EMAIL);
                editor.putBoolean(KEY_REMEMBER_ME, false);
            }
            editor.apply();

            Toast.makeText(this, "Welcome back!", Toast.LENGTH_SHORT).show();
            navigateToHome();
        } else {
            Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
        }
    }

    private void navigateToHome() {
        Intent intent = new Intent(MainActivity.this, HomeActivity.class);
        startActivity(intent);
        finish();
    }

    private void applyTheme() {
        String theme = sharedPreferences.getString(KEY_THEME, "light");
        if (theme.equals("dark")) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }
}
