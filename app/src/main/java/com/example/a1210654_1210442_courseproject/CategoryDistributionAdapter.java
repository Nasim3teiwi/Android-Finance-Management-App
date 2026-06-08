package com.example.a1210654_1210442_courseproject;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class CategoryDistributionAdapter extends RecyclerView.Adapter<CategoryDistributionAdapter.ViewHolder> {
    public static class CategoryDistributionItem {
        public final String categoryName;
        public final double amount;
        public final double percent;
        public CategoryDistributionItem(String categoryName, double amount, double percent) {
            this.categoryName = categoryName;
            this.amount = amount;
            this.percent = percent;
        }
    }

    private final List<CategoryDistributionItem> items;

    public CategoryDistributionAdapter(List<CategoryDistributionItem> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category_distribution, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategoryDistributionItem item = items.get(position);
        holder.tvCategory.setText(item.categoryName);
        holder.tvAmount.setText(String.format(Locale.US, "$%.2f", item.amount));
        holder.tvPercent.setText(String.format(Locale.US, "%.0f%%", item.percent));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory, tvAmount, tvPercent;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvCategoryName);
            tvAmount = itemView.findViewById(R.id.tvCategoryAmount);
            tvPercent = itemView.findViewById(R.id.tvCategoryPercent);
        }
    }
}
