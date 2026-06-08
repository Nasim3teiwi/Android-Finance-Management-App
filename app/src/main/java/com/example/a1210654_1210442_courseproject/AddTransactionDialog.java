package com.example.a1210654_1210442_courseproject;

import android.app.DatePickerDialog;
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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddTransactionDialog extends DialogFragment {

    private TextInputEditText etAmount, etDate, etDescription;
    private Spinner spinnerCategory;
    private Button btnSave, btnCancel;

    private String transactionType; // "income" or "expense"
    private DatabaseHelper dbHelper;
    private String userEmail;
    private List<DatabaseHelper.Category> categories;
    private Calendar selectedDate;

    private OnTransactionSavedListener listener;
    private DatabaseHelper.Transaction editTransaction = null;

    public interface OnTransactionSavedListener {
        void onTransactionSaved();
    }

    public static AddTransactionDialog newInstance(String type, String userEmail) {
        AddTransactionDialog dialog = new AddTransactionDialog();
        Bundle args = new Bundle();
        args.putString("type", type);
        args.putString("email", userEmail);
        dialog.setArguments(args);
        return dialog;
    }

    public static AddTransactionDialog newInstanceForEdit(DatabaseHelper.Transaction transaction, String userEmail) {
        AddTransactionDialog dialog = new AddTransactionDialog();
        Bundle args = new Bundle();
        args.putString("type", transaction.type);
        args.putString("email", userEmail);
        args.putInt("transactionId", transaction.id);
        args.putDouble("amount", transaction.amount);
        args.putString("date", transaction.date);
        args.putInt("categoryId", transaction.categoryId);
        args.putString("description", transaction.description);
        dialog.setArguments(args);
        return dialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_add_transaction, null);

        if (getArguments() != null) {
            transactionType = getArguments().getString("type");
            userEmail = getArguments().getString("email");

            // Check if editing
            if (getArguments().containsKey("transactionId")) {
                editTransaction = new DatabaseHelper.Transaction(
                    getArguments().getInt("transactionId"),
                    getArguments().getDouble("amount"),
                    getArguments().getString("date"),
                    getArguments().getInt("categoryId"),
                    getArguments().getString("description"),
                    transactionType,
                    userEmail
                );
            }
        }

        dbHelper = new DatabaseHelper(requireContext());
        selectedDate = Calendar.getInstance();

        initViews(view);
        loadCategories();
        setupDatePicker();
        setupButtons();

        // If editing, populate fields
        if (editTransaction != null) {
            populateFields();
        }

        String title = editTransaction != null ? "Edit " : "Add ";
        title += transactionType.equals("income") ? "Income" : "Expense";
        builder.setView(view).setTitle(title);

        return builder.create();
    }

    private void initViews(View view) {
        etAmount = view.findViewById(R.id.etAmount);
        etDate = view.findViewById(R.id.etDate);
        etDescription = view.findViewById(R.id.etDescription);
        spinnerCategory = view.findViewById(R.id.spinnerCategory);
        btnSave = view.findViewById(R.id.btnSave);
        btnCancel = view.findViewById(R.id.btnCancel);

        // Set today's date as default
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
        etDate.setText(sdf.format(selectedDate.getTime()));
    }

    private void loadCategories() {
        categories = dbHelper.getCategoriesByType(userEmail, transactionType);

        List<String> categoryNames = new ArrayList<>();
        for (DatabaseHelper.Category category : categories) {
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

    private void setupDatePicker() {
        etDate.setOnClickListener(v -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    selectedDate.set(year, month, dayOfMonth);
                    SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
                    etDate.setText(sdf.format(selectedDate.getTime()));
                },
                selectedDate.get(Calendar.YEAR),
                selectedDate.get(Calendar.MONTH),
                selectedDate.get(Calendar.DAY_OF_MONTH)
            );
            datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis());
            datePickerDialog.show();
        });
    }

    private void setupButtons() {
        btnSave.setOnClickListener(v -> saveTransaction());
        btnCancel.setOnClickListener(v -> dismiss());
    }

    private void populateFields() {
        if (editTransaction != null) {
            etAmount.setText(String.valueOf(editTransaction.amount));
            etDescription.setText(editTransaction.description);

            // Set date
            try {
                SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                selectedDate.setTime(dbFormat.parse(editTransaction.date));
                SimpleDateFormat displayFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
                etDate.setText(displayFormat.format(selectedDate.getTime()));
            } catch (Exception e) {
                e.printStackTrace();
            }

            // Set category
            for (int i = 0; i < categories.size(); i++) {
                if (categories.get(i).id == editTransaction.categoryId) {
                    spinnerCategory.setSelection(i);
                    break;
                }
            }
        }
    }

    private void saveTransaction() {
        String amountStr = etAmount.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (amountStr.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter amount", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                Toast.makeText(requireContext(), "Amount must be greater than 0", Toast.LENGTH_SHORT).show();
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

        int categoryId = categories.get(spinnerCategory.getSelectedItemPosition()).id;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        String date = sdf.format(selectedDate.getTime());

        boolean success;
        if (editTransaction != null) {
            // Update existing transaction
            success = dbHelper.updateTransaction(editTransaction.id, amount, date, categoryId, description);
        } else {
            // Insert new transaction
            long result = dbHelper.insertTransaction(amount, date, categoryId, description, transactionType, userEmail);
            success = result > 0;
        }

        if (success) {
            String message = editTransaction != null ? "Transaction updated!" : "Transaction added!";
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            if (listener != null) {
                listener.onTransactionSaved();
            }
            dismiss();
        } else {
            Toast.makeText(requireContext(), "Failed to save transaction", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        try {
            listener = (OnTransactionSavedListener) getParentFragment();
        } catch (ClassCastException e) {
            throw new ClassCastException("Parent fragment must implement OnTransactionSavedListener");
        }
    }
}

