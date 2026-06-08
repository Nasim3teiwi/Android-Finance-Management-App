package com.example.a1210654_1210442_courseproject;

import android.app.AlertDialog;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private List<DatabaseHelper.Transaction> transactions = new ArrayList<>();
    private List<DatabaseHelper.Category> categories;
    private OnTransactionActionListener listener;

    public interface OnTransactionActionListener {
        void onEditTransaction(DatabaseHelper.Transaction transaction);
        void onDeleteTransaction(DatabaseHelper.Transaction transaction);
    }

    public TransactionAdapter(List<DatabaseHelper.Category> categories, OnTransactionActionListener listener) {
        this.categories = categories;
        this.listener = listener;
    }

    public void setTransactions(List<DatabaseHelper.Transaction> transactions) {
        this.transactions = transactions;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new TransactionViewHolder(view);
    }

    private int lastAnimatedPosition = -1;

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        DatabaseHelper.Transaction transaction = transactions.get(position);
        holder.bind(transaction);

        // Animate items as they appear
        if (position > lastAnimatedPosition) {
            AnimationHelper.animateListItem(holder.itemView, position);
            lastAnimatedPosition = position;
        }
    }

    public void resetAnimations() {
        lastAnimatedPosition = -1;
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    class TransactionViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory, tvAmount, tvDescription, tvDate;
        Button btnEdit, btnDelete;

        public TransactionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvDate = itemView.findViewById(R.id.tvDate);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }

        public void bind(DatabaseHelper.Transaction transaction) {
            // Find category name
            String categoryName = "Unknown";
            for (DatabaseHelper.Category category : categories) {
                if (category.id == transaction.categoryId) {
                    categoryName = category.name;
                    break;
                }
            }
            tvCategory.setText(categoryName);

            // Format amount
            NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
            String formattedAmount = currencyFormat.format(transaction.amount);
            tvAmount.setText(formattedAmount);

            // Color based on type
            if (transaction.type.equals("income")) {
                tvAmount.setTextColor(Color.parseColor("#4CAF50")); // Green
            } else {
                tvAmount.setTextColor(Color.parseColor("#F44336")); // Red
            }

            // Description
            if (transaction.description != null && !transaction.description.isEmpty()) {
                tvDescription.setText(transaction.description);
                tvDescription.setVisibility(View.VISIBLE);
            } else {
                tvDescription.setVisibility(View.GONE);
            }

            // Format date
            try {
                SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                Date date = dbFormat.parse(transaction.date);
                SimpleDateFormat displayFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
                tvDate.setText(displayFormat.format(date));
            } catch (Exception e) {
                tvDate.setText(transaction.date);
            }

            // Edit button
            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditTransaction(transaction);
                }
            });

            // Delete button
            btnDelete.setOnClickListener(v -> {
                new AlertDialog.Builder(itemView.getContext())
                    .setTitle("Delete Transaction")
                    .setMessage("Are you sure you want to delete this transaction?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        if (listener != null) {
                            listener.onDeleteTransaction(transaction);
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            });
        }
    }
}

