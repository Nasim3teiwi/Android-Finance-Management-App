package com.example.a1210654_1210442_courseproject;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "FinanceApp.db";
    private static final int DATABASE_VERSION = 2;

    // Users table
    private static final String TABLE_USERS = "users";
    private static final String COL_EMAIL = "email";
    private static final String COL_FIRST_NAME = "first_name";
    private static final String COL_LAST_NAME = "last_name";
    private static final String COL_PASSWORD = "password_hash";

    // Categories table
    private static final String TABLE_CATEGORIES = "categories";
    private static final String COL_CATEGORY_ID = "id";
    private static final String COL_CATEGORY_NAME = "name";
    private static final String COL_CATEGORY_TYPE = "type"; // "income" or "expense"
    private static final String COL_CATEGORY_USER_EMAIL = "user_email";

    // Transactions table
    private static final String TABLE_TRANSACTIONS = "transactions";
    private static final String COL_TRANSACTION_ID = "id";
    private static final String COL_TRANSACTION_AMOUNT = "amount";
    private static final String COL_TRANSACTION_DATE = "date";
    private static final String COL_TRANSACTION_CATEGORY_ID = "category_id";
    private static final String COL_TRANSACTION_DESCRIPTION = "description";
    private static final String COL_TRANSACTION_TYPE = "type"; // "income" or "expense"
    private static final String COL_TRANSACTION_USER_EMAIL = "user_email";

    // Budgets table
    private static final String TABLE_BUDGETS = "budgets";
    private static final String COL_BUDGET_ID = "id";
    private static final String COL_BUDGET_CATEGORY_ID = "category_id";
    private static final String COL_BUDGET_LIMIT = "budget_limit";
    private static final String COL_BUDGET_PERIOD = "period"; // "monthly", "weekly", etc.
    private static final String COL_BUDGET_USER_EMAIL = "user_email";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Users table
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_EMAIL + " TEXT PRIMARY KEY, " +
                COL_FIRST_NAME + " TEXT NOT NULL, " +
                COL_LAST_NAME + " TEXT NOT NULL, " +
                COL_PASSWORD + " TEXT NOT NULL)";
        db.execSQL(createUsersTable);

        // Create Categories table
        String createCategoriesTable = "CREATE TABLE " + TABLE_CATEGORIES + " (" +
                COL_CATEGORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CATEGORY_NAME + " TEXT NOT NULL, " +
                COL_CATEGORY_TYPE + " TEXT NOT NULL, " +
                COL_CATEGORY_USER_EMAIL + " TEXT NOT NULL, " +
                "FOREIGN KEY(" + COL_CATEGORY_USER_EMAIL + ") REFERENCES " + TABLE_USERS + "(" + COL_EMAIL + "))";
        db.execSQL(createCategoriesTable);

        // Create Transactions table
        String createTransactionsTable = "CREATE TABLE " + TABLE_TRANSACTIONS + " (" +
                COL_TRANSACTION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TRANSACTION_AMOUNT + " REAL NOT NULL, " +
                COL_TRANSACTION_DATE + " TEXT NOT NULL, " +
                COL_TRANSACTION_CATEGORY_ID + " INTEGER NOT NULL, " +
                COL_TRANSACTION_DESCRIPTION + " TEXT, " +
                COL_TRANSACTION_TYPE + " TEXT NOT NULL, " +
                COL_TRANSACTION_USER_EMAIL + " TEXT NOT NULL, " +
                "FOREIGN KEY(" + COL_TRANSACTION_CATEGORY_ID + ") REFERENCES " + TABLE_CATEGORIES + "(" + COL_CATEGORY_ID + "), " +
                "FOREIGN KEY(" + COL_TRANSACTION_USER_EMAIL + ") REFERENCES " + TABLE_USERS + "(" + COL_EMAIL + "))";
        db.execSQL(createTransactionsTable);

        // Create Budgets table
        String createBudgetsTable = "CREATE TABLE " + TABLE_BUDGETS + " (" +
                COL_BUDGET_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_BUDGET_CATEGORY_ID + " INTEGER NOT NULL, " +
                COL_BUDGET_LIMIT + " REAL NOT NULL, " +
                COL_BUDGET_PERIOD + " TEXT NOT NULL, " +
                COL_BUDGET_USER_EMAIL + " TEXT NOT NULL, " +
                "FOREIGN KEY(" + COL_BUDGET_CATEGORY_ID + ") REFERENCES " + TABLE_CATEGORIES + "(" + COL_CATEGORY_ID + "), " +
                "FOREIGN KEY(" + COL_BUDGET_USER_EMAIL + ") REFERENCES " + TABLE_USERS + "(" + COL_EMAIL + "))";
        db.execSQL(createBudgetsTable);

        // Insert default categories
        insertDefaultCategories(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BUDGETS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    private void insertDefaultCategories(SQLiteDatabase db) {
        // This will be called when new users register
        // Default categories will be added per user
    }

    public void addDefaultCategoriesForUser(String userEmail) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Default Income Categories
        String[] incomeCategories = {"Salary", "Business", "Investments", "Gifts", "Other Income"};
        for (String category : incomeCategories) {
            ContentValues values = new ContentValues();
            values.put(COL_CATEGORY_NAME, category);
            values.put(COL_CATEGORY_TYPE, "income");
            values.put(COL_CATEGORY_USER_EMAIL, userEmail.toLowerCase());
            db.insert(TABLE_CATEGORIES, null, values);
        }

        // Default Expense Categories
        String[] expenseCategories = {"Food", "Transportation", "Entertainment", "Bills", "Shopping", "Healthcare", "Education", "Other Expenses"};
        for (String category : expenseCategories) {
            ContentValues values = new ContentValues();
            values.put(COL_CATEGORY_NAME, category);
            values.put(COL_CATEGORY_TYPE, "expense");
            values.put(COL_CATEGORY_USER_EMAIL, userEmail.toLowerCase());
            db.insert(TABLE_CATEGORIES, null, values);
        }
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            return password;
        }
    }

    // ==================== USER METHODS ====================

    public boolean insertUser(String email, String firstName, String lastName, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_EMAIL, email.toLowerCase());
        values.put(COL_FIRST_NAME, firstName);
        values.put(COL_LAST_NAME, lastName);
        values.put(COL_PASSWORD, hashPassword(password));
        long result = db.insert(TABLE_USERS, null, values);

        if (result != -1) {
            // Add default categories for the new user
            addDefaultCategoriesForUser(email);
            return true;
        }
        return false;
    }

    public boolean emailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE " + COL_EMAIL + " = ?",
                new String[]{email.toLowerCase()});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public boolean validateUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String hashedPassword = hashPassword(password);
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE " + COL_EMAIL + " = ? AND " + COL_PASSWORD + " = ?",
                new String[]{email.toLowerCase(), hashedPassword});
        boolean valid = cursor.getCount() > 0;
        cursor.close();
        return valid;
    }

    public String getUserFirstName(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_FIRST_NAME + " FROM " + TABLE_USERS + " WHERE " + COL_EMAIL + " = ?",
                new String[]{email.toLowerCase()});
        String firstName = "";
        if (cursor.moveToFirst()) {
            firstName = cursor.getString(0);
        }
        cursor.close();
        return firstName;
    }

    public boolean updateUserProfile(String email, String firstName, String lastName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_FIRST_NAME, firstName);
        values.put(COL_LAST_NAME, lastName);
        int rows = db.update(TABLE_USERS, values, COL_EMAIL + " = ?", new String[]{email.toLowerCase()});
        return rows > 0;
    }

    public boolean updateUserPassword(String email, String oldPassword, String newPassword) {
        if (!validateUser(email, oldPassword)) {
            return false;
        }
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PASSWORD, hashPassword(newPassword));
        int rows = db.update(TABLE_USERS, values, COL_EMAIL + " = ?", new String[]{email.toLowerCase()});
        return rows > 0;
    }

    // ==================== CATEGORY METHODS ====================

    public long insertCategory(String name, String type, String userEmail) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_CATEGORY_NAME, name);
        values.put(COL_CATEGORY_TYPE, type);
        values.put(COL_CATEGORY_USER_EMAIL, userEmail.toLowerCase());
        return db.insert(TABLE_CATEGORIES, null, values);
    }

    public List<Category> getCategoriesByType(String userEmail, String type) {
        List<Category> categories = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CATEGORIES +
                " WHERE " + COL_CATEGORY_USER_EMAIL + " = ? AND " + COL_CATEGORY_TYPE + " = ?",
                new String[]{userEmail.toLowerCase(), type});

        if (cursor.moveToFirst()) {
            do {
                Category category = new Category(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3)
                );
                categories.add(category);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return categories;
    }

    public boolean deleteCategory(int categoryId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_CATEGORIES, COL_CATEGORY_ID + " = ?", new String[]{String.valueOf(categoryId)});
        return rows > 0;
    }

    public boolean updateCategory(int categoryId, String newName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_CATEGORY_NAME, newName);
        int rows = db.update(TABLE_CATEGORIES, values, COL_CATEGORY_ID + " = ?", new String[]{String.valueOf(categoryId)});
        return rows > 0;
    }

    // ==================== TRANSACTION METHODS ====================

    public long insertTransaction(double amount, String date, int categoryId, String description, String type, String userEmail) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TRANSACTION_AMOUNT, amount);
        values.put(COL_TRANSACTION_DATE, date);
        values.put(COL_TRANSACTION_CATEGORY_ID, categoryId);
        values.put(COL_TRANSACTION_DESCRIPTION, description);
        values.put(COL_TRANSACTION_TYPE, type);
        values.put(COL_TRANSACTION_USER_EMAIL, userEmail.toLowerCase());
        return db.insert(TABLE_TRANSACTIONS, null, values);
    }

    public List<Transaction> getTransactionsByType(String userEmail, String type) {
        List<Transaction> transactions = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_TRANSACTIONS +
                " WHERE " + COL_TRANSACTION_USER_EMAIL + " = ? AND " + COL_TRANSACTION_TYPE + " = ? ORDER BY " + COL_TRANSACTION_DATE + " DESC",
                new String[]{userEmail.toLowerCase(), type});

        if (cursor.moveToFirst()) {
            do {
                Transaction transaction = new Transaction(
                    cursor.getInt(0),
                    cursor.getDouble(1),
                    cursor.getString(2),
                    cursor.getInt(3),
                    cursor.getString(4),
                    cursor.getString(5),
                    cursor.getString(6)
                );
                transactions.add(transaction);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return transactions;
    }

    public List<Transaction> getTransactionsByTypeAndDate(String userEmail, String type, String startDate, String endDate) {
        List<Transaction> transactions = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_TRANSACTIONS +
                " WHERE " + COL_TRANSACTION_USER_EMAIL + " = ? AND " + COL_TRANSACTION_TYPE + " = ? AND " +
                COL_TRANSACTION_DATE + " BETWEEN ? AND ? ORDER BY " + COL_TRANSACTION_DATE + " DESC",
                new String[]{userEmail.toLowerCase(), type, startDate, endDate});
        if (cursor.moveToFirst()) {
            do {
                Transaction transaction = new Transaction(
                    cursor.getInt(0),
                    cursor.getDouble(1),
                    cursor.getString(2),
                    cursor.getInt(3),
                    cursor.getString(4),
                    cursor.getString(5),
                    cursor.getString(6)
                );
                transactions.add(transaction);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return transactions;
    }

    public boolean deleteTransaction(int transactionId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_TRANSACTIONS, COL_TRANSACTION_ID + " = ?", new String[]{String.valueOf(transactionId)});
        return rows > 0;
    }

    public boolean updateTransaction(int transactionId, double amount, String date, int categoryId, String description) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TRANSACTION_AMOUNT, amount);
        values.put(COL_TRANSACTION_DATE, date);
        values.put(COL_TRANSACTION_CATEGORY_ID, categoryId);
        values.put(COL_TRANSACTION_DESCRIPTION, description);
        int rows = db.update(TABLE_TRANSACTIONS, values, COL_TRANSACTION_ID + " = ?", new String[]{String.valueOf(transactionId)});
        return rows > 0;
    }

    // ==================== BUDGET METHODS ====================

    public long insertBudget(int categoryId, double limit, String period, String userEmail) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_BUDGET_CATEGORY_ID, categoryId);
        values.put(COL_BUDGET_LIMIT, limit);
        values.put(COL_BUDGET_PERIOD, period);
        values.put(COL_BUDGET_USER_EMAIL, userEmail.toLowerCase());
        return db.insert(TABLE_BUDGETS, null, values);
    }

    public List<Budget> getBudgets(String userEmail) {
        List<Budget> budgets = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BUDGETS +
                " WHERE " + COL_BUDGET_USER_EMAIL + " = ?",
                new String[]{userEmail.toLowerCase()});

        if (cursor.moveToFirst()) {
            do {
                Budget budget = new Budget(
                    cursor.getInt(0),
                    cursor.getInt(1),
                    cursor.getDouble(2),
                    cursor.getString(3),
                    cursor.getString(4)
                );
                budgets.add(budget);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return budgets;
    }

    public boolean deleteBudget(int budgetId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_BUDGETS, COL_BUDGET_ID + " = ?", new String[]{String.valueOf(budgetId)});
        return rows > 0;
    }

    public boolean updateBudget(int budgetId, double limit, String period) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_BUDGET_LIMIT, limit);
        values.put(COL_BUDGET_PERIOD, period);
        int rows = db.update(TABLE_BUDGETS, values, COL_BUDGET_ID + " = ?", new String[]{String.valueOf(budgetId)});
        return rows > 0;
    }

    public double getSpendingByCategory(String userEmail, int categoryId, String period) {
        SQLiteDatabase db = this.getReadableDatabase();

        // Calculate date range based on period
        String startDate;
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
        String endDate = sdf.format(calendar.getTime());

        switch (period.toLowerCase()) {
            case "daily":
                startDate = endDate;
                break;
            case "weekly":
                calendar.add(java.util.Calendar.DAY_OF_YEAR, -7);
                startDate = sdf.format(calendar.getTime());
                break;
            case "monthly":
            default:
                calendar.set(java.util.Calendar.DAY_OF_MONTH, 1);
                startDate = sdf.format(calendar.getTime());
                break;
        }

        Cursor cursor = db.rawQuery(
            "SELECT SUM(" + COL_TRANSACTION_AMOUNT + ") FROM " + TABLE_TRANSACTIONS +
            " WHERE " + COL_TRANSACTION_USER_EMAIL + " = ? AND " +
            COL_TRANSACTION_CATEGORY_ID + " = ? AND " +
            COL_TRANSACTION_TYPE + " = 'expense' AND " +
            COL_TRANSACTION_DATE + " BETWEEN ? AND ?",
            new String[]{userEmail.toLowerCase(), String.valueOf(categoryId), startDate, endDate}
        );

        double total = 0;
        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }

    public String getCategoryName(int categoryId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_CATEGORY_NAME + " FROM " + TABLE_CATEGORIES +
                " WHERE " + COL_CATEGORY_ID + " = ?", new String[]{String.valueOf(categoryId)});
        String name = "Unknown";
        if (cursor.moveToFirst()) {
            name = cursor.getString(0);
        }
        cursor.close();
        return name;
    }

    // Inner classes for data models
    public static class Category {
        public int id;
        public String name;
        public String type;
        public String userEmail;

        public Category(int id, String name, String type, String userEmail) {
            this.id = id;
            this.name = name;
            this.type = type;
            this.userEmail = userEmail;
        }
    }

    public static class Transaction {
        public int id;
        public double amount;
        public String date;
        public int categoryId;
        public String description;
        public String type;
        public String userEmail;

        public Transaction(int id, double amount, String date, int categoryId, String description, String type, String userEmail) {
            this.id = id;
            this.amount = amount;
            this.date = date;
            this.categoryId = categoryId;
            this.description = description;
            this.type = type;
            this.userEmail = userEmail;
        }
    }

    public static class Budget {
        public int id;
        public int categoryId;
        public double limit;
        public String period;
        public String userEmail;

        public Budget(int id, int categoryId, double limit, String period, String userEmail) {
            this.id = id;
            this.categoryId = categoryId;
            this.limit = limit;
            this.period = period;
            this.userEmail = userEmail;
        }
    }
}
