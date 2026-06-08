package com.example.a1210654_1210442_courseproject;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class AddBudgetDialog extends DialogFragment {

    private TextInputEditText etBudgetLimit;
    private Spinner spinnerCategory, spinnerPeriod;
    private Button btnSave, btnCancel;

    private DatabaseHelper dbHelper;
    private String userEmail;
    private List<DatabaseHelper.Category> expenseCategories;

    private OnBudgetSavedListener listener;
    private DatabaseHelper.Budget editBudget = null;

    private static final String[] PERIODS = {"Monthly", "Weekly", "Daily"};

    public interface OnBudgetSavedListener {
        void onBudgetSaved();
    }

    public static AddBudgetDialog newInstance(String userEmail) {
        AddBudgetDialog dialog = new AddBudgetDialog();
        Bundle args = new Bundle();
        args.putString("email", userEmail);
        dialog.setArguments(args);
        return dialog;
    }

    public static AddBudgetDialog newInstanceForEdit(DatabaseHelper.Budget budget, String userEmail) {
        AddBudgetDialog dialog = new AddBudgetDialog();
        Bundle args = new Bundle();
        args.putString("email", userEmail);
        args.putInt("budgetId", budget.id);
        args.putInt("categoryId", budget.categoryId);
        args.putDouble("limit", budget.limit);
        args.putString("period", budget.period);
        dialog.setArguments(args);
        return dialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_add_budget, null);

        if (getArguments() != null) {
            userEmail = getArguments().getString("email");

            // Check if editing
            if (getArguments().containsKey("budgetId")) {
                editBudget = new DatabaseHelper.Budget(
                    getArguments().getInt("budgetId"),
                    getArguments().getInt("categoryId"),
                    getArguments().getDouble("limit"),
                    getArguments().getString("period"),
                    userEmail
                );
            }
        }

        dbHelper = new DatabaseHelper(requireContext());

        initViews(view);
        loadCategories();
        setupPeriodSpinner();
        setupButtons();

        // If editing, populate fields
        if (editBudget != null) {
            populateFields();
        }

        String title = editBudget != null ? "Edit Budget" : "Create Budget";
        builder.setView(view).setTitle(title);

        return builder.create();
    }

    private void initViews(View view) {
        etBudgetLimit = view.findViewById(R.id.etBudgetLimit);
        spinnerCategory = view.findViewById(R.id.spinnerCategory);
        spinnerPeriod = view.findViewById(R.id.spinnerPeriod);
        btnSave = view.findViewById(R.id.btnSave);
        btnCancel = view.findViewById(R.id.btnCancel);
    }

    private void loadCategories() {
        expenseCategories = dbHelper.getCategoriesByType(userEmail, "expense");

        List<String> categoryNames = new ArrayList<>();
        for (DatabaseHelper.Category category : expenseCategories) {
            categoryNames.add(category.name);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            requireContext(),
            android.R.layout.simple_spinner_item,
            categoryNames
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void setupPeriodSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            requireContext(),
            android.R.layout.simple_spinner_item,
            PERIODS
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPeriod.setAdapter(adapter);
    }

    private void setupButtons() {
        btnSave.setOnClickListener(v -> saveBudget());
        btnCancel.setOnClickListener(v -> dismiss());
    }

    private void populateFields() {
        if (editBudget != null) {
            etBudgetLimit.setText(String.valueOf(editBudget.limit));

            // Set category
            for (int i = 0; i < expenseCategories.size(); i++) {
                if (expenseCategories.get(i).id == editBudget.categoryId) {
                    spinnerCategory.setSelection(i);
                    break;
                }
            }

            // Set period
            String period = editBudget.period.toLowerCase();
            for (int i = 0; i < PERIODS.length; i++) {
                if (PERIODS[i].toLowerCase().equals(period)) {
                    spinnerPeriod.setSelection(i);
                    break;
                }
            }

            // Disable category change when editing
            spinnerCategory.setEnabled(false);
        }
    }

    private void saveBudget() {
        String limitStr = etBudgetLimit.getText().toString().trim();

        if (limitStr.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter budget limit", Toast.LENGTH_SHORT).show();
            return;
        }

        double limit;
        try {
            limit = Double.parseDouble(limitStr);
            if (limit <= 0) {
                Toast.makeText(requireContext(), "Limit must be greater than 0", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "Invalid amount", Toast.LENGTH_SHORT).show();
            return;
        }

        if (spinnerCategory.getSelectedItemPosition() < 0) {
            Toast.makeText(requireContext(), "Please select category", Toast.LENGTH_SHORT).show();
            return;
        }

        int categoryId = expenseCategories.get(spinnerCategory.getSelectedItemPosition()).id;
        String period = PERIODS[spinnerPeriod.getSelectedItemPosition()].toLowerCase();

        boolean success;
        if (editBudget != null) {
            // Update existing budget
            success = dbHelper.updateBudget(editBudget.id, limit, period);
        } else {
            // Check if budget already exists for this category
            List<DatabaseHelper.Budget> existingBudgets = dbHelper.getBudgets(userEmail);
            for (DatabaseHelper.Budget b : existingBudgets) {
                if (b.categoryId == categoryId) {
                    Toast.makeText(requireContext(), "Budget already exists for this category", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            // Insert new budget
            long result = dbHelper.insertBudget(categoryId, limit, period, userEmail);
            success = result > 0;
        }

        if (success) {
            String message = editBudget != null ? "Budget updated!" : "Budget created!";
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            if (listener != null) {
                listener.onBudgetSaved();
            }
            dismiss();
        } else {
            Toast.makeText(requireContext(), "Failed to save budget", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        try {
            listener = (OnBudgetSavedListener) getParentFragment();
        } catch (ClassCastException e) {
            throw new ClassCastException("Parent fragment must implement OnBudgetSavedListener");
        }
    }
}

