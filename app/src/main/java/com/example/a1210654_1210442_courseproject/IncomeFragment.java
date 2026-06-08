package com.example.a1210654_1210442_courseproject;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class IncomeFragment extends Fragment implements
        AddTransactionDialog.OnTransactionSavedListener,
        TransactionAdapter.OnTransactionActionListener {

    private RecyclerView recyclerViewIncome;
    private MaterialButton btnAddIncome;
    private TextView tvTotalIncome, tvEmptyState;
    private TransactionAdapter adapter;
    private DatabaseHelper dbHelper;
    private String userEmail;
    private List<DatabaseHelper.Category> incomeCategories;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_income, container, false);

        if (getActivity() instanceof HomeActivity) {
            HomeActivity homeActivity = (HomeActivity) getActivity();
            dbHelper = homeActivity.getDbHelper();
            userEmail = homeActivity.getCurrentUserEmail();
        }

        initViews(view);
        setupRecyclerView();
        loadTransactions();

        return view;
    }

    private void initViews(View view) {
        recyclerViewIncome = view.findViewById(R.id.recyclerViewIncome);
        btnAddIncome = view.findViewById(R.id.btnAddIncome);
        tvTotalIncome = view.findViewById(R.id.tvTotalIncome);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);

        btnAddIncome.setOnClickListener(v -> showAddDialog());
    }

    private void setupRecyclerView() {
        incomeCategories = dbHelper.getCategoriesByType(userEmail, "income");
        adapter = new TransactionAdapter(incomeCategories, this);
        recyclerViewIncome.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerViewIncome.setAdapter(adapter);
    }

    private void loadTransactions() {
        List<DatabaseHelper.Transaction> transactions =
                dbHelper.getTransactionsByType(userEmail, "income");

        if (transactions.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            recyclerViewIncome.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            recyclerViewIncome.setVisibility(View.VISIBLE);
        }

        adapter.setTransactions(transactions);
        calculateTotal(transactions);
    }

    private void calculateTotal(List<DatabaseHelper.Transaction> transactions) {
        double total = 0;
        for (DatabaseHelper.Transaction transaction : transactions) {
            total += transaction.amount;
        }

        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
        tvTotalIncome.setText("Total Income: " + currencyFormat.format(total));
    }

    private void showAddDialog() {
        AddTransactionDialog dialog = AddTransactionDialog.newInstance("income", userEmail);
        dialog.show(getChildFragmentManager(), "AddIncomeDialog");
    }

    @Override
    public void onTransactionSaved() {
        loadTransactions();
    }

    @Override
    public void onEditTransaction(DatabaseHelper.Transaction transaction) {
        AddTransactionDialog dialog = AddTransactionDialog.newInstanceForEdit(transaction, userEmail);
        dialog.show(getChildFragmentManager(), "EditIncomeDialog");
    }

    @Override
    public void onDeleteTransaction(DatabaseHelper.Transaction transaction) {
        boolean success = dbHelper.deleteTransaction(transaction.id);
        if (success) {
            Toast.makeText(requireContext(), "Transaction deleted", Toast.LENGTH_SHORT).show();
            loadTransactions();
        } else {
            Toast.makeText(requireContext(), "Failed to delete transaction", Toast.LENGTH_SHORT).show();
        }
    }
}

