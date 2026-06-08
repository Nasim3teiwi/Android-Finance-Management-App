package com.example.a1210654_1210442_courseproject;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class SettingsFragment extends Fragment {

    private RadioGroup rgTheme;
    private RadioButton rbLightTheme, rbDarkTheme;
    private Spinner spinnerDefaultPeriod;
    private MaterialButton btnManageCategories;

    private SharedPreferences sharedPreferences;
    private DatabaseHelper dbHelper;
    private String userEmail;

    private static final String PREF_NAME = "FinanceAppPrefs";
    private static final String KEY_THEME = "app_theme";
    private static final String KEY_DEFAULT_PERIOD = "default_period";

    private static final String[] PERIODS = {"Daily", "Weekly", "Monthly"};

    private boolean isProgrammaticUpdate = false;
    private SharedPreferences.OnSharedPreferenceChangeListener prefsListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        sharedPreferences = requireContext().getSharedPreferences("app_prefs", Context.MODE_PRIVATE);

        // Register listener for 2-way sync
        prefsListener = (sharedPreferences, key) -> {
            if (KEY_DEFAULT_PERIOD.equals(key)) {
                String period = sharedPreferences.getString(KEY_DEFAULT_PERIOD, "Monthly");
                isProgrammaticUpdate = true;
                for (int i = 0; i < PERIODS.length; i++) {
                    if (PERIODS[i].equals(period)) {
                        spinnerDefaultPeriod.setSelection(i);
                        break;
                    }
                }
                isProgrammaticUpdate = false;
            }
        };
        sharedPreferences.registerOnSharedPreferenceChangeListener(prefsListener);

        if (getActivity() instanceof HomeActivity) {
            HomeActivity homeActivity = (HomeActivity) getActivity();
            dbHelper = homeActivity.getDbHelper();
            userEmail = homeActivity.getCurrentUserEmail();
        }

        initViews(view);
        loadSettings();
        setupListeners();

        return view;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (sharedPreferences != null && prefsListener != null) {
            sharedPreferences.unregisterOnSharedPreferenceChangeListener(prefsListener);
        }
    }

    private void initViews(View view) {
        rgTheme = view.findViewById(R.id.rgTheme);
        rbLightTheme = view.findViewById(R.id.rbLightTheme);
        rbDarkTheme = view.findViewById(R.id.rbDarkTheme);
        spinnerDefaultPeriod = view.findViewById(R.id.spinnerDefaultPeriod);
        btnManageCategories = view.findViewById(R.id.btnManageCategories);

        // Setup period spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            requireContext(),
            android.R.layout.simple_spinner_item,
            PERIODS
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDefaultPeriod.setAdapter(adapter);
    }

    private void loadSettings() {
        // Load theme preference
        String theme = sharedPreferences.getString(KEY_THEME, "light");
        if (theme.equals("dark")) {
            rbDarkTheme.setChecked(true);
        } else {
            rbLightTheme.setChecked(true);
        }

        // Load default period
        String period = sharedPreferences.getString(KEY_DEFAULT_PERIOD, "Monthly");
        isProgrammaticUpdate = true;
        for (int i = 0; i < PERIODS.length; i++) {
            if (PERIODS[i].equals(period)) {
                spinnerDefaultPeriod.setSelection(i);
                break;
            }
        }
        isProgrammaticUpdate = false;
    }

    private void setupListeners() {
        // Theme change listener
        rgTheme.setOnCheckedChangeListener((group, checkedId) -> {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            if (checkedId == R.id.rbDarkTheme) {
                editor.putString(KEY_THEME, "dark");
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                editor.putString(KEY_THEME, "light");
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
            editor.apply();
            Toast.makeText(requireContext(), "Theme updated!", Toast.LENGTH_SHORT).show();
        });

        // Period selection listener
        spinnerDefaultPeriod.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                if (isProgrammaticUpdate) return;
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString(KEY_DEFAULT_PERIOD, PERIODS[position]);
                editor.apply();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

        // Category management button
        btnManageCategories.setOnClickListener(v -> showCategoryManagementDialog());
    }

    private void showCategoryManagementDialog() {
        String[] options = {"Add Income Category", "Add Expense Category", "View/Delete Categories"};

        new AlertDialog.Builder(requireContext())
            .setTitle("Manage Categories")
            .setItems(options, (dialog, which) -> {
                switch (which) {
                    case 0:
                        showAddCategoryDialog("income");
                        break;
                    case 1:
                        showAddCategoryDialog("expense");
                        break;
                    case 2:
                        showViewCategoriesDialog();
                        break;
                }
            })
            .show();
    }

    private void showAddCategoryDialog(String type) {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_category, null);

        com.google.android.material.textfield.TextInputEditText etCategoryName =
                dialogView.findViewById(R.id.etCategoryName);

        String title = type.equals("income") ? "Add Income Category" : "Add Expense Category";

        new AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setView(dialogView)
            .setPositiveButton("Add", (dialog, which) -> {
                String categoryName = etCategoryName.getText().toString().trim();
                if (categoryName.isEmpty()) {
                    Toast.makeText(requireContext(), "Category name is required", Toast.LENGTH_SHORT).show();
                    return;
                }

                long result = dbHelper.insertCategory(categoryName, type, userEmail);
                if (result > 0) {
                    Toast.makeText(requireContext(), "Category added!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(requireContext(), "Failed to add category", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void showViewCategoriesDialog() {
        List<DatabaseHelper.Category> incomeCategories = dbHelper.getCategoriesByType(userEmail, "income");
        List<DatabaseHelper.Category> expenseCategories = dbHelper.getCategoriesByType(userEmail, "expense");

        StringBuilder categoriesText = new StringBuilder();

        categoriesText.append("💰 INCOME CATEGORIES:\n");
        for (DatabaseHelper.Category cat : incomeCategories) {
            categoriesText.append("• ").append(cat.name).append("\n");
        }

        categoriesText.append("\n💸 EXPENSE CATEGORIES:\n");
        for (DatabaseHelper.Category cat : expenseCategories) {
            categoriesText.append("• ").append(cat.name).append("\n");
        }

        new AlertDialog.Builder(requireContext())
            .setTitle("Your Categories")
            .setMessage(categoriesText.toString())
            .setPositiveButton("OK", null)
            .setNeutralButton("Delete Category", (dialog, which) -> showDeleteCategoryDialog())
            .show();
    }

    private void showDeleteCategoryDialog() {
        List<DatabaseHelper.Category> allCategories = dbHelper.getCategoriesByType(userEmail, "income");
        allCategories.addAll(dbHelper.getCategoriesByType(userEmail, "expense"));

        String[] categoryNames = new String[allCategories.size()];
        for (int i = 0; i < allCategories.size(); i++) {
            DatabaseHelper.Category cat = allCategories.get(i);
            categoryNames[i] = cat.name + " (" + cat.type + ")";
        }

        new AlertDialog.Builder(requireContext())
            .setTitle("Delete Category")
            .setItems(categoryNames, (dialog, which) -> {
                DatabaseHelper.Category selectedCategory = allCategories.get(which);

                new AlertDialog.Builder(requireContext())
                    .setTitle("Confirm Delete")
                    .setMessage("Delete category '" + selectedCategory.name + "'?\n\nNote: This will NOT delete associated transactions.")
                    .setPositiveButton("Delete", (d, w) -> {
                        boolean success = dbHelper.deleteCategory(selectedCategory.id);
                        if (success) {
                            Toast.makeText(requireContext(), "Category deleted!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(requireContext(), "Failed to delete category", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            })
            .show();
    }
}
