package com.example.a1210654_1210442_courseproject;

import android.app.AlertDialog;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BudgetAdapter extends RecyclerView.Adapter<BudgetAdapter.BudgetViewHolder> {

    private List<BudgetWithProgress> budgetsWithProgress = new ArrayList<>();
    private OnBudgetActionListener listener;

    public interface OnBudgetActionListener {
        void onEditBudget(DatabaseHelper.Budget budget);
        void onDeleteBudget(DatabaseHelper.Budget budget);
    }

    public BudgetAdapter(OnBudgetActionListener listener) {
        this.listener = listener;
    }

    public void setBudgets(List<BudgetWithProgress> budgetsWithProgress) {
        this.budgetsWithProgress = budgetsWithProgress;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BudgetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_budget, parent, false);
        return new BudgetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BudgetViewHolder holder, int position) {
        BudgetWithProgress budgetWithProgress = budgetsWithProgress.get(position);
        holder.bind(budgetWithProgress);
    }

    @Override
    public int getItemCount() {
        return budgetsWithProgress.size();
    }

    class BudgetViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoryName, tvBudgetLimit, tvSpentAmount, tvRemainingAmount, tvPeriod, tvStatus;
        ProgressBar progressBar;
        Button btnEdit, btnDelete;

        public BudgetViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
            tvBudgetLimit = itemView.findViewById(R.id.tvBudgetLimit);
            tvSpentAmount = itemView.findViewById(R.id.tvSpentAmount);
            tvRemainingAmount = itemView.findViewById(R.id.tvRemainingAmount);
            tvPeriod = itemView.findViewById(R.id.tvPeriod);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            progressBar = itemView.findViewById(R.id.progressBar);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }

        public void bind(BudgetWithProgress bwp) {
            NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);

            // Category name
            tvCategoryName.setText(bwp.categoryName);

            // Budget limit
            tvBudgetLimit.setText("Budget: " + currencyFormat.format(bwp.budget.limit));

            // Spent amount
            tvSpentAmount.setText("Spent: " + currencyFormat.format(bwp.spentAmount));

            // Remaining amount
            double remaining = bwp.budget.limit - bwp.spentAmount;
            tvRemainingAmount.setText("Remaining: " + currencyFormat.format(Math.max(0, remaining)));

            // Period
            String period = bwp.budget.period.substring(0, 1).toUpperCase() +
                           bwp.budget.period.substring(1);
            tvPeriod.setText(period);

            // Progress bar
            int progress = (int) ((bwp.spentAmount / bwp.budget.limit) * 100);
            progress = Math.min(progress, 100);
            progressBar.setProgress(progress);

            // Status and colors
            if (progress >= 100) {
                tvStatus.setText("⚠️ OVER BUDGET!");
                tvStatus.setTextColor(Color.parseColor("#F44336"));
                tvRemainingAmount.setTextColor(Color.parseColor("#F44336"));
                progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#F44336")));
            } else if (progress >= 75) {
                tvStatus.setText("⚠️ 75% used - Caution!");
                tvStatus.setTextColor(Color.parseColor("#FF9800"));
                tvRemainingAmount.setTextColor(Color.parseColor("#FF9800"));
                progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#FF9800")));
            } else if (progress >= 50) {
                tvStatus.setText("📊 50% used");
                tvStatus.setTextColor(Color.parseColor("#2196F3"));
                tvRemainingAmount.setTextColor(Color.parseColor("#2196F3"));
                progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#2196F3")));
            } else {
                tvStatus.setText("✓ On track");
                tvStatus.setTextColor(Color.parseColor("#4CAF50"));
                tvRemainingAmount.setTextColor(Color.parseColor("#4CAF50"));
                progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#4CAF50")));
            }

            // Edit button
            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditBudget(bwp.budget);
                }
            });

            // Delete button
            btnDelete.setOnClickListener(v -> {
                new AlertDialog.Builder(itemView.getContext())
                    .setTitle("Delete Budget")
                    .setMessage("Are you sure you want to delete this budget for " + bwp.categoryName + "?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        if (listener != null) {
                            listener.onDeleteBudget(bwp.budget);
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            });
        }
    }

    // Helper class to hold budget with calculated progress
    public static class BudgetWithProgress {
        public DatabaseHelper.Budget budget;
        public String categoryName;
        public double spentAmount;

        public BudgetWithProgress(DatabaseHelper.Budget budget, String categoryName, double spentAmount) {
            this.budget = budget;
            this.categoryName = categoryName;
            this.spentAmount = spentAmount;
        }
    }
}

