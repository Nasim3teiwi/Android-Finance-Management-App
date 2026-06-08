package com.example.a1210654_1210442_courseproject;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ReportsFragment extends Fragment {

    private AutoCompleteTextView actvReportPeriod;
    private TextView tvReportSummary, tvNoData;
    private TextView tvIncomeExpenseBreakdown, tvCategoryBreakdown, tvMonthlyComparison;
    private LinearLayout layoutCharts;

    private DatabaseHelper dbHelper;
    private String userEmail;

    private String customStartDate = null;
    private String customEndDate = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_reports, container, false);

        if (getActivity() instanceof HomeActivity) {
            HomeActivity homeActivity = (HomeActivity) getActivity();
            dbHelper = homeActivity.getDbHelper();
            userEmail = homeActivity.getCurrentUserEmail();
        }

        actvReportPeriod = view.findViewById(R.id.actvReportPeriod);
        tvReportSummary = view.findViewById(R.id.tvReportSummary);
        tvNoData = view.findViewById(R.id.tvNoData);
        tvIncomeExpenseBreakdown = view.findViewById(R.id.tvIncomeExpenseBreakdown);
        tvCategoryBreakdown = view.findViewById(R.id.tvCategoryBreakdown);
        tvMonthlyComparison = view.findViewById(R.id.tvMonthlyComparison);
        layoutCharts = view.findViewById(R.id.layoutCharts);

        setupPeriodDropdown();
        actvReportPeriod.setText("Total", false);
        customStartDate = customEndDate = null;
        loadAndDisplayReport();

        return view;
    }

    private void setupPeriodDropdown() {
        String[] periodOptions = {"Total", "Daily", "Weekly", "Monthly", "Yearly"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, periodOptions);
        actvReportPeriod.setAdapter(adapter);
        actvReportPeriod.setOnItemClickListener((parent, v, position, id) -> {
            String selected = periodOptions[position];
            actvReportPeriod.setText(selected, false);
            switch (selected) {
                case "Total":
                    customStartDate = customEndDate = null;
                    loadAndDisplayReport();
                    break;
                case "Daily":
                    showDayPicker();
                    break;
                case "Weekly":
                    showWeekPicker();
                    break;
                case "Monthly":
                    showMonthPicker();
                    break;
                case "Yearly":
                    showYearPicker();
                    break;
            }
        });
    }

    private void loadReports(String period) {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        String endDate = sdf.format(calendar.getTime());
        String startDate;

        switch (period) {
            case "daily":
                startDate = endDate;
                break;
            case "weekly":
                calendar.add(Calendar.DAY_OF_YEAR, -7);
                startDate = sdf.format(calendar.getTime());
                break;
            case "quarterly":
                calendar.add(Calendar.MONTH, -3);
                startDate = sdf.format(calendar.getTime());
                break;
            case "yearly":
                calendar.set(Calendar.DAY_OF_YEAR, 1);
                startDate = sdf.format(calendar.getTime());
                break;
            case "monthly":
            default:
                calendar.set(Calendar.DAY_OF_MONTH, 1);
                startDate = sdf.format(calendar.getTime());
                break;
        }

        List<DatabaseHelper.Transaction> incomeList = dbHelper.getTransactionsByType(userEmail, "income");
        List<DatabaseHelper.Transaction> expenseList = dbHelper.getTransactionsByType(userEmail, "expense");

        List<DatabaseHelper.Transaction> filteredIncome = filterByDateRange(incomeList, startDate, endDate);
        List<DatabaseHelper.Transaction> filteredExpenses = filterByDateRange(expenseList, startDate, endDate);

        double totalIncome = calculateTotal(filteredIncome);
        double totalExpenses = calculateTotal(filteredExpenses);

        if (totalIncome == 0 && totalExpenses == 0) {
            showNoData();
            return;
        }

        hideNoData();

        updateSummary(totalIncome, totalExpenses, period);
        updateIncomeExpenseBreakdown(totalIncome, totalExpenses);
        updateCategoryBreakdown(filteredExpenses);
        updateMonthlyComparison();
    }

    private List<DatabaseHelper.Transaction> filterByDateRange(List<DatabaseHelper.Transaction> transactions, String startDate, String endDate) {
        java.util.ArrayList<DatabaseHelper.Transaction> filtered = new java.util.ArrayList<>();
        for (DatabaseHelper.Transaction t : transactions) {
            if (t.date.compareTo(startDate) >= 0 && t.date.compareTo(endDate) <= 0) {
                filtered.add(t);
            }
        }
        return filtered;
    }

    private double calculateTotal(List<DatabaseHelper.Transaction> transactions) {
        double total = 0;
        for (DatabaseHelper.Transaction t : transactions) {
            total += t.amount;
        }
        return total;
    }

    private void updateSummary(double totalIncome, double totalExpenses, String period) {
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
        double balance = totalIncome - totalExpenses;
        double savingsRate = totalIncome > 0 ? ((totalIncome - totalExpenses) / totalIncome) * 100 : 0;

        StringBuilder summary = new StringBuilder();
        summary.append("📊 ").append(getPeriodDisplayName(period)).append(" Report\n\n");
        summary.append("💰 Income: ").append(currencyFormat.format(totalIncome)).append("\n");
        summary.append("💸 Expenses: ").append(currencyFormat.format(totalExpenses)).append("\n");
        summary.append("📈 Balance: ").append(currencyFormat.format(balance)).append("\n");
        summary.append("💹 Savings Rate: ").append(String.format(Locale.US, "%.1f%%", savingsRate));

        tvReportSummary.setText(summary.toString());
    }

    private String getPeriodDisplayName(String period) {
        String selected = actvReportPeriod.getText().toString();
        switch (selected) {
            case "Total": return "All Time";
            case "Daily": return "Daily";
            case "Weekly": return "Weekly";
            case "Monthly": return "Monthly";
            case "Yearly": return "Yearly";
            default: return "Custom";
        }
    }

    private void updateIncomeExpenseBreakdown(double totalIncome, double totalExpenses) {
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
        double total = totalIncome + totalExpenses;

        int incomePercent = total > 0 ? (int) ((totalIncome / total) * 100) : 0;
        int expensePercent = total > 0 ? (int) ((totalExpenses / total) * 100) : 0;

        StringBuilder breakdown = new StringBuilder();
        breakdown.append("Income vs Expenses\n\n");
        breakdown.append("🟢 Income: ").append(currencyFormat.format(totalIncome));
        breakdown.append(" (").append(incomePercent).append("%)\n");
        breakdown.append(createProgressBar(incomePercent, "🟢")).append("\n\n");
        breakdown.append("🔴 Expenses: ").append(currencyFormat.format(totalExpenses));
        breakdown.append(" (").append(expensePercent).append("%)\n");
        breakdown.append(createProgressBar(expensePercent, "🔴"));

        tvIncomeExpenseBreakdown.setText(breakdown.toString());
    }

    private String createProgressBar(int percent, String emoji) {
        StringBuilder bar = new StringBuilder();
        int filled = percent / 5;
        for (int i = 0; i < 20; i++) {
            if (i < filled) {
                bar.append("█");
            } else {
                bar.append("░");
            }
        }
        return bar.toString();
    }

    private void updateCategoryBreakdown(List<DatabaseHelper.Transaction> expenses) {
        Map<Integer, Double> categoryTotals = new HashMap<>();
        for (DatabaseHelper.Transaction t : expenses) {
            double current = categoryTotals.containsKey(t.categoryId) ? categoryTotals.get(t.categoryId) : 0.0;
            categoryTotals.put(t.categoryId, current + t.amount);
        }

        if (categoryTotals.isEmpty()) {
            tvCategoryBreakdown.setText("Expense Breakdown by Category\n\nNo expenses in this period.");
            return;
        }

        double totalExpenses = calculateTotal(expenses);
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);

        StringBuilder breakdown = new StringBuilder();
        breakdown.append("Expense Breakdown by Category\n\n");

        for (Map.Entry<Integer, Double> entry : categoryTotals.entrySet()) {
            String categoryName = dbHelper.getCategoryName(entry.getKey());
            double amount = entry.getValue();
            int percent = (int) ((amount / totalExpenses) * 100);

            breakdown.append("• ").append(categoryName).append(": ");
            breakdown.append(currencyFormat.format(amount));
            breakdown.append(" (").append(percent).append("%)\n");
        }

        tvCategoryBreakdown.setText(breakdown.toString());
    }

    private void updateMonthlyComparison() {
        SimpleDateFormat monthFormat = new SimpleDateFormat("MMM yyyy", Locale.US);
        SimpleDateFormat dbFormat = new SimpleDateFormat("yyyy-MM", Locale.US);
        Calendar calendar = Calendar.getInstance();
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);

        StringBuilder comparison = new StringBuilder();
        comparison.append("Last 6 Months Comparison\n\n");

        for (int i = 5; i >= 0; i--) {
            Calendar monthCal = (Calendar) calendar.clone();
            monthCal.add(Calendar.MONTH, -i);

            String monthLabel = monthFormat.format(monthCal.getTime());
            String monthPrefix = dbFormat.format(monthCal.getTime());

            double monthIncome = getMonthlyTotal("income", monthPrefix);
            double monthExpenses = getMonthlyTotal("expense", monthPrefix);

            comparison.append(monthLabel).append(":\n");
            comparison.append("  💰 ").append(currencyFormat.format(monthIncome));
            comparison.append("  💸 ").append(currencyFormat.format(monthExpenses)).append("\n");
        }

        tvMonthlyComparison.setText(comparison.toString());
    }

    private double getMonthlyTotal(String type, String monthPrefix) {
        List<DatabaseHelper.Transaction> transactions = dbHelper.getTransactionsByType(userEmail, type);
        double total = 0;
        for (DatabaseHelper.Transaction t : transactions) {
            if (t.date.startsWith(monthPrefix)) {
                total += t.amount;
            }
        }
        return total;
    }

    private void showNoData() {
        tvNoData.setVisibility(View.VISIBLE);
        layoutCharts.setVisibility(View.GONE);
        tvReportSummary.setVisibility(View.GONE);
    }

    private void hideNoData() {
        tvNoData.setVisibility(View.GONE);
        layoutCharts.setVisibility(View.VISIBLE);
        tvReportSummary.setVisibility(View.VISIBLE);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadReports("monthly");
    }

    private void showDayPicker() {
        Calendar calendar = Calendar.getInstance();
        android.app.DatePickerDialog picker = new android.app.DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
            Calendar picked = Calendar.getInstance();
            picked.set(year, month, dayOfMonth);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            customStartDate = customEndDate = sdf.format(picked.getTime());
            loadAndDisplayReport();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        picker.setTitle("Select Day");
        picker.show();
    }

    private void showWeekPicker() {
        Calendar calendar = Calendar.getInstance();
        android.app.DatePickerDialog picker = new android.app.DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
            Calendar picked = Calendar.getInstance();
            picked.set(year, month, dayOfMonth);
            int dayOfWeek = picked.get(Calendar.DAY_OF_WEEK);
            int diffToMonday = (dayOfWeek + 5) % 7;
            picked.add(Calendar.DAY_OF_MONTH, -diffToMonday);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            customStartDate = sdf.format(picked.getTime());
            picked.add(Calendar.DAY_OF_MONTH, 6);
            customEndDate = sdf.format(picked.getTime());
            loadAndDisplayReport();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        picker.setTitle("Select Week (pick any day)");
        picker.show();
    }

    private void showMonthPicker() {
        MonthYearPickerDialog dialog = new MonthYearPickerDialog();
        dialog.setListener((year, month) -> {
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.YEAR, year);
            cal.set(Calendar.MONTH, month);
            cal.set(Calendar.DAY_OF_MONTH, 1);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            customStartDate = sdf.format(cal.getTime());
            cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
            customEndDate = sdf.format(cal.getTime());
            loadAndDisplayReport();
        });
        dialog.show(getChildFragmentManager(), "MonthYearPickerDialog");
    }

    private void showYearPicker() {
        YearPickerDialog dialog = new YearPickerDialog();
        dialog.setListener(year -> {
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.YEAR, year);
            cal.set(Calendar.MONTH, 0);
            cal.set(Calendar.DAY_OF_MONTH, 1);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            customStartDate = sdf.format(cal.getTime());
            cal.set(Calendar.MONTH, 11);
            cal.set(Calendar.DAY_OF_MONTH, 31);
            customEndDate = sdf.format(cal.getTime());
            loadAndDisplayReport();
        });
        dialog.show(getChildFragmentManager(), "YearPickerDialog");
    }

    private void loadAndDisplayReport() {
        String startDate = null, endDate = null;
        boolean isTotal = false;
        if (actvReportPeriod.getText().toString().equals("Total")) {
            isTotal = true;
        } else if (customStartDate != null && customEndDate != null) {
            startDate = customStartDate;
            endDate = customEndDate;
        } else {
            Calendar calendar = Calendar.getInstance();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            endDate = sdf.format(calendar.getTime());
            calendar.set(Calendar.DAY_OF_MONTH, 1);
            startDate = sdf.format(calendar.getTime());
        }
        List<DatabaseHelper.Transaction> incomeList = dbHelper.getTransactionsByType(userEmail, "income");
        List<DatabaseHelper.Transaction> expenseList = dbHelper.getTransactionsByType(userEmail, "expense");
        List<DatabaseHelper.Transaction> filteredIncome;
        List<DatabaseHelper.Transaction> filteredExpenses;
        if (isTotal) {
            filteredIncome = incomeList;
            filteredExpenses = expenseList;
        } else {
            filteredIncome = filterByDateRange(incomeList, startDate, endDate);
            filteredExpenses = filterByDateRange(expenseList, startDate, endDate);
        }
        double totalIncome = calculateTotal(filteredIncome);
        double totalExpenses = calculateTotal(filteredExpenses);
        if (totalIncome == 0 && totalExpenses == 0) {
            showNoData();
            return;
        }
        hideNoData();
        updateSummary(totalIncome, totalExpenses, isTotal ? "total" : "custom");
        updateIncomeExpenseBreakdown(totalIncome, totalExpenses);
        updateCategoryBreakdown(filteredExpenses);
        updateMonthlyComparison();
    }
}
