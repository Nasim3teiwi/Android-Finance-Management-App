package com.example.a1210654_1210442_courseproject;

import android.app.DatePickerDialog;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputLayout;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HomeFragment extends Fragment implements AddTransactionDialog.OnTransactionSavedListener {

    private TextView tvSummary, tvRecentTransactions, tvBudgetAlerts;
    private MaterialCardView cardBudgetAlerts;
    private MaterialButton btnQuickIncome, btnQuickExpense;
    private DatabaseHelper dbHelper;
    private String userEmail;
    private RadioGroup rgPeriodSelector;
    private LinearLayout layoutCategoryDistribution;
    private String selectedPeriod = "monthly";
    private String customStartDate = null;
    private String customEndDate = null;
    private final SimpleDateFormat dbDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    private AutoCompleteTextView actvPeriodSelector;
    private TextInputLayout tilPeriodSelector;
    private RecyclerView rvCategoryDistribution;
    private TextView tvNoDistribution;
    private CategoryDistributionAdapter categoryDistributionAdapter;
    private List<CategoryDistributionAdapter.CategoryDistributionItem> distributionItems;
    private ChipGroup chipGroupDistributionType;
    private Chip chipExpenses, chipIncome;
    private TextView tvSelectedPeriodLabel;
    private boolean showExpenses = true;
    private SharedPreferences prefs;
    private SharedPreferences.OnSharedPreferenceChangeListener prefsListener;
    private ExecutorService executor = Executors.newSingleThreadExecutor();
    private Handler mainHandler = new Handler(Looper.getMainLooper());
    private static final String PREFS_NAME = "app_prefs";
    private static final String KEY_DEFAULT_PERIOD = "default_period";
    private boolean isProgrammaticUpdate = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        // Listen for changes from Settings
        prefsListener = (sharedPreferences, key) -> {
            if (KEY_DEFAULT_PERIOD.equals(key)) {
                String prefPeriod = sharedPreferences.getString(KEY_DEFAULT_PERIOD, "Monthly");
                isProgrammaticUpdate = true;
                setDropdownSelection(prefPeriod);
                isProgrammaticUpdate = false;
                if (!selectedPeriod.equalsIgnoreCase(prefPeriod)) {
                    selectedPeriod = prefPeriod;
                    loadSummaryAndDistribution();
                }
            }
        };
        prefs.registerOnSharedPreferenceChangeListener(prefsListener);

        if (getActivity() instanceof HomeActivity) {
            HomeActivity homeActivity = (HomeActivity) getActivity();
            dbHelper = homeActivity.getDbHelper();
            userEmail = homeActivity.getCurrentUserEmail();
        }

        initViews(view);
        setupQuickActions();
        loadAndSyncPeriodFromPrefs();
        setupPeriodSelector(view);
        loadSummaryAndDistribution();

        return view;
    }

    private void loadAndSyncPeriodFromPrefs() {
        String prefPeriod = prefs.getString(KEY_DEFAULT_PERIOD, "Monthly");
        isProgrammaticUpdate = true;
        setDropdownSelection(prefPeriod);
        isProgrammaticUpdate = false;
        selectedPeriod = prefPeriod;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (prefs != null && prefsListener != null) {
            prefs.unregisterOnSharedPreferenceChangeListener(prefsListener);
        }
    }

    private void setDropdownSelection(String period) {
        String[] periodOptions = {"Daily", "Weekly", "Monthly", "Custom"};
        for (int i = 0; i < periodOptions.length; i++) {
            if (periodOptions[i].equals(period)) {
                actvPeriodSelector.setText(periodOptions[i], false);
                break;
            }
        }
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }

    private void initViews(View view) {
        tvSummary = view.findViewById(R.id.tvSummary);
        tvRecentTransactions = view.findViewById(R.id.tvRecentTransactions);
        tvBudgetAlerts = view.findViewById(R.id.tvBudgetAlerts);
        cardBudgetAlerts = view.findViewById(R.id.cardBudgetAlerts);
        btnQuickIncome = view.findViewById(R.id.btnQuickIncome);
        btnQuickExpense = view.findViewById(R.id.btnQuickExpense);
        actvPeriodSelector = view.findViewById(R.id.actvPeriodSelector);
        tilPeriodSelector = view.findViewById(R.id.tilPeriodSelector);
        rvCategoryDistribution = view.findViewById(R.id.rvCategoryDistribution);
        tvNoDistribution = view.findViewById(R.id.tvNoDistribution);
        chipGroupDistributionType = view.findViewById(R.id.chipGroupDistributionType);
        chipExpenses = view.findViewById(R.id.chipExpenses);
        chipIncome = view.findViewById(R.id.chipIncome);
        tvSelectedPeriodLabel = view.findViewById(R.id.tvSelectedPeriodLabel);
        rvCategoryDistribution.setLayoutManager(new LinearLayoutManager(getContext()));
        chipGroupDistributionType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chipExpenses) {
                showExpenses = true;
            } else {
                showExpenses = false;
            }
            loadSummaryAndDistribution();
        });

        // Apply entrance animations
        animateViews(view);
    }

    private void animateViews(View view) {
        // Animate cards with staggered delay
        View cardSummary = view.findViewById(R.id.cardSummary);
        if (cardSummary != null) {
            AnimationHelper.fadeInUp(cardSummary, 400, 100);
        }
        if (cardBudgetAlerts != null) {
            AnimationHelper.fadeInUp(cardBudgetAlerts, 400, 200);
        }
        // Animate buttons
        if (btnQuickIncome != null) {
            AnimationHelper.scaleUp(btnQuickIncome, 300, 300);
        }
        if (btnQuickExpense != null) {
            AnimationHelper.scaleUp(btnQuickExpense, 300, 350);
        }
    }

    private void setupQuickActions() {
        btnQuickIncome.setOnClickListener(v -> {
            AddTransactionDialog dialog = AddTransactionDialog.newInstance("income", userEmail);
            dialog.show(getChildFragmentManager(), "QuickIncomeDialog");
        });

        btnQuickExpense.setOnClickListener(v -> {
            AddTransactionDialog dialog = AddTransactionDialog.newInstance("expense", userEmail);
            dialog.show(getChildFragmentManager(), "QuickExpenseDialog");
        });
    }

    private void setupPeriodSelector(View view) {
        String[] periodOptions = {"Daily", "Weekly", "Monthly", "Custom"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_list_item_1, periodOptions);
        actvPeriodSelector.setAdapter(adapter);
        actvPeriodSelector.setOnItemClickListener((parent, v, position, id) -> {
            if (isProgrammaticUpdate) return;
            String selected = periodOptions[position];
            selectedPeriod = selected;
            customStartDate = null;
            customEndDate = null;
            // Update default period in prefs for 2-way sync
            prefs.edit().putString(KEY_DEFAULT_PERIOD, selected).apply();
            if (selected.equals("Daily")) {
                showDayPicker();
            } else if (selected.equals("Weekly")) {
                showWeekPicker();
            } else if (selected.equals("Monthly")) {
                showMonthPicker();
            } else if (selected.equals("Custom")) {
                showCustomDatePicker();
            }
            loadSummaryAndDistribution();
        });
    }

    private void showDayPicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog picker = new DatePickerDialog(getContext(), (view, year, month, dayOfMonth) -> {
            Calendar picked = Calendar.getInstance();
            picked.set(year, month, dayOfMonth);
            String date = dbDateFormat.format(picked.getTime());
            customStartDate = date;
            customEndDate = date;
            selectedPeriod = "daily";
            setDropdownSelection(selectedPeriod);
            loadSummaryAndDistribution();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        picker.setTitle("Select Day");
        picker.show();
    }

    private void showWeekPicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog picker = new DatePickerDialog(getContext(), (view, year, month, dayOfMonth) -> {
            Calendar picked = Calendar.getInstance();
            picked.set(year, month, dayOfMonth);
            // Compute week range (Monday-Sunday)
            int dayOfWeek = picked.get(Calendar.DAY_OF_WEEK);
            int diffToMonday = (dayOfWeek + 5) % 7; // Monday=2, Sunday=1
            picked.add(Calendar.DAY_OF_MONTH, -diffToMonday);
            String start = dbDateFormat.format(picked.getTime());
            picked.add(Calendar.DAY_OF_MONTH, 6);
            String end = dbDateFormat.format(picked.getTime());
            customStartDate = start;
            customEndDate = end;
            selectedPeriod = "weekly";
            setDropdownSelection(selectedPeriod);
            loadSummaryAndDistribution();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        picker.setTitle("Select Week (pick any day)");
        picker.show();
    }

    private void showMonthPicker() {
        Calendar calendar = Calendar.getInstance();
        // Use a custom dialog for month-year picking
        MonthYearPickerDialog dialog = new MonthYearPickerDialog();
        dialog.setListener((year, month) -> {
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.YEAR, year);
            cal.set(Calendar.MONTH, month);
            cal.set(Calendar.DAY_OF_MONTH, 1);
            String start = dbDateFormat.format(cal.getTime());
            cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
            String end = dbDateFormat.format(cal.getTime());
            customStartDate = start;
            customEndDate = end;
            selectedPeriod = "monthly";
            setDropdownSelection(selectedPeriod);
            loadSummaryAndDistribution();
        });
        dialog.show(getChildFragmentManager(), "MonthYearPickerDialog");
    }

    private void showCustomDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog startPicker = new DatePickerDialog(getContext(), (view, year, month, dayOfMonth) -> {
            Calendar startCal = Calendar.getInstance();
            startCal.set(year, month, dayOfMonth);
            String start = dbDateFormat.format(startCal.getTime());
            DatePickerDialog endPicker = new DatePickerDialog(getContext(), (view2, year2, month2, day2) -> {
                Calendar endCal = Calendar.getInstance();
                endCal.set(year2, month2, day2);
                String end = dbDateFormat.format(endCal.getTime());
                if (start.compareTo(end) > 0) {
                    new AlertDialog.Builder(getContext())
                        .setTitle("Invalid Range")
                        .setMessage("End date must be after start date.")
                        .setPositiveButton("OK", null)
                        .show();
                } else {
                    customStartDate = start;
                    customEndDate = end;
                    selectedPeriod = "custom";
                    setDropdownSelection(selectedPeriod);
                    loadSummaryAndDistribution();
                }
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
            endPicker.setTitle("Select End Date");
            endPicker.show();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        startPicker.setTitle("Select Start Date");
        startPicker.show();
    }

    private String[] getDateRangeForPeriod() {
        if (selectedPeriod.equals("daily") && customStartDate != null) {
            return new String[]{customStartDate, customEndDate};
        } else if (selectedPeriod.equals("weekly") && customStartDate != null && customEndDate != null) {
            return new String[]{customStartDate, customEndDate};
        } else if (selectedPeriod.equals("monthly") && customStartDate != null && customEndDate != null) {
            return new String[]{customStartDate, customEndDate};
        } else if (selectedPeriod.equals("custom") && customStartDate != null && customEndDate != null) {
            return new String[]{customStartDate, customEndDate};
        } else {
            // fallback: current month
            Calendar calendar = Calendar.getInstance();
            String endDate = dbDateFormat.format(calendar.getTime());
            calendar.set(Calendar.DAY_OF_MONTH, 1);
            String startDate = dbDateFormat.format(calendar.getTime());
            return new String[]{startDate, endDate};
        }
    }

    private void loadSummaryAndDistribution() {
        String[] dateRange = getDateRangeForPeriod();
        executor.execute(() -> {
            List<DatabaseHelper.Transaction> incomeTransactions = dbHelper.getTransactionsByTypeAndDate(userEmail, "income", dateRange[0], dateRange[1]);
            List<DatabaseHelper.Transaction> expenseTransactions = dbHelper.getTransactionsByTypeAndDate(userEmail, "expense", dateRange[0], dateRange[1]);
            mainHandler.post(() -> {
                updateSummary(incomeTransactions, expenseTransactions);
                updateCategoryDistribution(incomeTransactions, expenseTransactions, dateRange[0], dateRange[1]);
                loadRecentTransactions(incomeTransactions, expenseTransactions);
                loadBudgetAlerts();
                updateSelectedPeriodLabel(dateRange[0], dateRange[1]);
            });
        });
    }

    private void updateSummary(List<DatabaseHelper.Transaction> incomeTransactions, List<DatabaseHelper.Transaction> expenseTransactions) {
        double totalIncome = 0;
        for (DatabaseHelper.Transaction transaction : incomeTransactions) {
            totalIncome += transaction.amount;
        }
        double totalExpenses = 0;
        for (DatabaseHelper.Transaction transaction : expenseTransactions) {
            totalExpenses += transaction.amount;
        }
        double balance = totalIncome - totalExpenses;
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
        StringBuilder summary = new StringBuilder();
        summary.append("💰 Financial Summary\n\n");
        summary.append("Total Income: ").append(currencyFormat.format(totalIncome)).append("\n");
        summary.append("Total Expenses: ").append(currencyFormat.format(totalExpenses)).append("\n");
        summary.append("─────────────────────\n");
        summary.append("Balance: ").append(currencyFormat.format(balance)).append("\n\n");
        if (balance > 0) {
            summary.append("✓ You're in the green! Keep it up!");
        } else if (balance < 0) {
            summary.append("⚠ You're spending more than earning.");
        } else {
            summary.append("⚖ Your income matches your expenses.");
        }
        tvSummary.setText(summary.toString());
    }

    private void updateCategoryDistribution(List<DatabaseHelper.Transaction> incomeTransactions, List<DatabaseHelper.Transaction> expenseTransactions, String startDate, String endDate) {
        // Prepare data for RecyclerView
        List<DatabaseHelper.Transaction> transactions = showExpenses ? expenseTransactions : incomeTransactions;
        Map<Integer, Double> categoryTotals = new HashMap<>();
        double total = 0;
        for (DatabaseHelper.Transaction transaction : transactions) {
            double prev = categoryTotals.getOrDefault(transaction.categoryId, 0.0);
            categoryTotals.put(transaction.categoryId, prev + transaction.amount);
            total += transaction.amount;
        }
        String type = showExpenses ? "expense" : "income";
        List<DatabaseHelper.Category> categories = dbHelper.getCategoriesByType(userEmail, type);
        distributionItems = new java.util.ArrayList<>();
        for (DatabaseHelper.Category category : categories) {
            double catTotal = categoryTotals.getOrDefault(category.id, 0.0);
            if (catTotal > 0) {
                double percent = total > 0 ? (catTotal / total) * 100 : 0;
                distributionItems.add(new CategoryDistributionAdapter.CategoryDistributionItem(category.name, catTotal, percent));
            }
        }
        // Sort by amount desc
        java.util.Collections.sort(distributionItems, (a, b) -> Double.compare(b.amount, a.amount));
        if (distributionItems.isEmpty()) {
            rvCategoryDistribution.setVisibility(View.GONE);
            tvNoDistribution.setVisibility(View.VISIBLE);
            tvNoDistribution.setText(showExpenses ? "No expenses in this period." : "No income in this period.");
        } else {
            rvCategoryDistribution.setVisibility(View.VISIBLE);
            tvNoDistribution.setVisibility(View.GONE);
            categoryDistributionAdapter = new CategoryDistributionAdapter(distributionItems);
            rvCategoryDistribution.setAdapter(categoryDistributionAdapter);
        }
    }

    private void loadRecentTransactions(List<DatabaseHelper.Transaction> income, List<DatabaseHelper.Transaction> expenses) {
        StringBuilder recent = new StringBuilder();

        int count = 0;
        int maxRecent = 5;

        List<DatabaseHelper.Category> allCategories = dbHelper.getCategoriesByType(userEmail, "income");
        allCategories.addAll(dbHelper.getCategoriesByType(userEmail, "expense"));

        for (DatabaseHelper.Transaction transaction : income) {
            if (count >= maxRecent) break;
            String categoryName = getCategoryName(transaction.categoryId, allCategories);
            NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
            recent.append("💵 +").append(currencyFormat.format(transaction.amount))
                  .append(" (").append(categoryName).append(")\n");
            count++;
        }

        count = 0;
        for (DatabaseHelper.Transaction transaction : expenses) {
            if (count >= maxRecent) break;
            String categoryName = getCategoryName(transaction.categoryId, allCategories);
            NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
            recent.append("💸 -").append(currencyFormat.format(transaction.amount))
                  .append(" (").append(categoryName).append(")\n");
            count++;
        }

        if (recent.length() == 0) {
            recent.append("No transactions yet.\nTap the quick action buttons below to get started!");
        }

        tvRecentTransactions.setText(recent.toString());
    }

    private void loadBudgetAlerts() {
        List<DatabaseHelper.Budget> budgets = dbHelper.getBudgets(userEmail);

        if (budgets.isEmpty()) {
            cardBudgetAlerts.setVisibility(View.GONE);
            return;
        }

        StringBuilder alerts = new StringBuilder();
        int alertCount = 0;

        for (DatabaseHelper.Budget budget : budgets) {
            String categoryName = dbHelper.getCategoryName(budget.categoryId);
            double spent = dbHelper.getSpendingByCategory(userEmail, budget.categoryId, budget.period);
            double percentage = (spent / budget.limit) * 100;

            if (percentage >= 100) {
                alerts.append("🚨 ").append(categoryName).append(": OVER BUDGET!\n");
                alertCount++;
            } else if (percentage >= 75) {
                alerts.append("⚠️ ").append(categoryName).append(": ").append(String.format("%.0f%%", percentage)).append(" spent\n");
                alertCount++;
            }
        }

        if (alertCount > 0) {
            cardBudgetAlerts.setVisibility(View.VISIBLE);
            tvBudgetAlerts.setText("⚠️ Budget Alerts:\n" + alerts.toString());
        } else {
            cardBudgetAlerts.setVisibility(View.GONE);
        }
    }

    private String getCategoryName(int categoryId, List<DatabaseHelper.Category> categories) {
        for (DatabaseHelper.Category category : categories) {
            if (category.id == categoryId) {
                return category.name;
            }
        }
        return "Unknown";
    }

    private void updateSelectedPeriodLabel(String startDate, String endDate) {
        String label = "";
        if (selectedPeriod.equals("daily")) {
            label = "Daily • " + startDate;
        } else if (selectedPeriod.equals("weekly")) {
            label = "Weekly • " + startDate + " to " + endDate;
        } else if (selectedPeriod.equals("monthly")) {
            java.text.SimpleDateFormat monthFormat = new java.text.SimpleDateFormat("MMM yyyy", java.util.Locale.US);
            try {
                java.util.Date d = dbDateFormat.parse(startDate);
                label = "Monthly • " + monthFormat.format(d);
            } catch (Exception e) {
                label = "Monthly • " + startDate;
            }
        } else if (selectedPeriod.equals("custom")) {
            label = "Custom • " + startDate + " to " + endDate;
        }
        tvSelectedPeriodLabel.setText(label);
    }

    @Override
    public void onTransactionSaved() {
        loadSummaryAndDistribution();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadSummaryAndDistribution();
    }
}
