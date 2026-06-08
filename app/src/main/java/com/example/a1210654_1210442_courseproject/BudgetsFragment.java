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

import java.util.ArrayList;
import java.util.List;

public class BudgetsFragment extends Fragment implements
        AddBudgetDialog.OnBudgetSavedListener,
        BudgetAdapter.OnBudgetActionListener {

    private RecyclerView recyclerViewBudgets;
    private MaterialButton btnAddBudget;
    private TextView tvEmptyState, tvBudgetSummary;
    private BudgetAdapter adapter;
    private DatabaseHelper dbHelper;
    private String userEmail;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_budgets, container, false);

        if (getActivity() instanceof HomeActivity) {
            HomeActivity homeActivity = (HomeActivity) getActivity();
            dbHelper = homeActivity.getDbHelper();
            userEmail = homeActivity.getCurrentUserEmail();
        }

        initViews(view);
        setupRecyclerView();
        loadBudgets();

        return view;
    }

    private void initViews(View view) {
        recyclerViewBudgets = view.findViewById(R.id.recyclerViewBudgets);
        btnAddBudget = view.findViewById(R.id.btnAddBudget);
        tvEmptyState = view.findViewById(R.id.tvEmptyState);
        tvBudgetSummary = view.findViewById(R.id.tvBudgetSummary);

        btnAddBudget.setOnClickListener(v -> showAddDialog());
    }

    private void setupRecyclerView() {
        adapter = new BudgetAdapter(this);
        recyclerViewBudgets.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerViewBudgets.setAdapter(adapter);
    }

    private void loadBudgets() {
        List<DatabaseHelper.Budget> budgets = dbHelper.getBudgets(userEmail);

        if (budgets.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            recyclerViewBudgets.setVisibility(View.GONE);
            tvBudgetSummary.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            recyclerViewBudgets.setVisibility(View.VISIBLE);
            tvBudgetSummary.setVisibility(View.VISIBLE);
        }

        // Calculate spending for each budget
        List<BudgetAdapter.BudgetWithProgress> budgetsWithProgress = new ArrayList<>();
        int onTrack = 0, warning = 0, overBudget = 0;

        for (DatabaseHelper.Budget budget : budgets) {
            String categoryName = dbHelper.getCategoryName(budget.categoryId);
            double spent = dbHelper.getSpendingByCategory(userEmail, budget.categoryId, budget.period);

            budgetsWithProgress.add(new BudgetAdapter.BudgetWithProgress(budget, categoryName, spent));

            // Count status
            double percentage = (spent / budget.limit) * 100;
            if (percentage >= 100) {
                overBudget++;
            } else if (percentage >= 75) {
                warning++;
            } else {
                onTrack++;
            }
        }

        adapter.setBudgets(budgetsWithProgress);

        // Update summary
        if (!budgets.isEmpty()) {
            String summary = String.format("📊 %d On Track | ⚠️ %d Warning | 🚨 %d Over Budget",
                    onTrack, warning, overBudget);
            tvBudgetSummary.setText(summary);
        }
    }

    private void showAddDialog() {
        AddBudgetDialog dialog = AddBudgetDialog.newInstance(userEmail);
        dialog.show(getChildFragmentManager(), "AddBudgetDialog");
    }

    @Override
    public void onBudgetSaved() {
        loadBudgets();
    }

    @Override
    public void onEditBudget(DatabaseHelper.Budget budget) {
        AddBudgetDialog dialog = AddBudgetDialog.newInstanceForEdit(budget, userEmail);
        dialog.show(getChildFragmentManager(), "EditBudgetDialog");
    }

    @Override
    public void onDeleteBudget(DatabaseHelper.Budget budget) {
        boolean success = dbHelper.deleteBudget(budget.id);
        if (success) {
            Toast.makeText(requireContext(), "Budget deleted", Toast.LENGTH_SHORT).show();
            loadBudgets();
        } else {
            Toast.makeText(requireContext(), "Failed to delete budget", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh data when returning to this fragment
        loadBudgets();
    }
}

