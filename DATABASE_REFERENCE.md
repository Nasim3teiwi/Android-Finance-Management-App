# Database Helper - Quick Reference Guide

## DatabaseHelper Methods Reference

### 📧 USER METHODS

#### insertUser()
```java
boolean insertUser(String email, String firstName, String lastName, String password)
```
- Creates new user account
- Automatically adds 13 default categories
- Returns: `true` if successful

**Example:**
```java
DatabaseHelper db = new DatabaseHelper(context);
boolean success = db.insertUser("user@example.com", "John", "Doe", "Pass123");
```

#### validateUser()
```java
boolean validateUser(String email, String password)
```
- Validates login credentials
- Returns: `true` if credentials match

#### emailExists()
```java
boolean emailExists(String email)
```
- Checks if email is already registered
- Returns: `true` if email exists

#### getUserFirstName()
```java
String getUserFirstName(String email)
```
- Gets user's first name
- Returns: First name string

#### updateUserProfile()
```java
boolean updateUserProfile(String email, String firstName, String lastName)
```
- Updates user's name
- Returns: `true` if successful

#### updateUserPassword()
```java
boolean updateUserPassword(String email, String oldPassword, String newPassword)
```
- Changes user password
- Validates old password first
- Returns: `true` if successful

---

### 📁 CATEGORY METHODS

#### insertCategory()
```java
long insertCategory(String name, String type, String userEmail)
```
- Adds new category
- `type`: "income" or "expense"
- Returns: Category ID (>0 if successful)

**Example:**
```java
long categoryId = db.insertCategory("Freelance", "income", userEmail);
```

#### getCategoriesByType()
```java
List<Category> getCategoriesByType(String userEmail, String type)
```
- Gets all categories for a user by type
- `type`: "income" or "expense"
- Returns: List of Category objects

**Example:**
```java
List<DatabaseHelper.Category> incomeCategories = 
    db.getCategoriesByType(userEmail, "income");

for (DatabaseHelper.Category cat : incomeCategories) {
    Log.d("Category", cat.name + " - ID: " + cat.id);
}
```

#### deleteCategory()
```java
boolean deleteCategory(int categoryId)
```
- Removes category
- Returns: `true` if successful

#### updateCategory()
```java
boolean updateCategory(int categoryId, String newName)
```
- Renames category
- Returns: `true` if successful

---

### 💰 TRANSACTION METHODS

#### insertTransaction()
```java
long insertTransaction(double amount, String date, int categoryId, 
                       String description, String type, String userEmail)
```
- Adds new transaction
- `date`: Format "YYYY-MM-DD"
- `type`: "income" or "expense"
- Returns: Transaction ID (>0 if successful)

**Example:**
```java
long transactionId = db.insertTransaction(
    150.50,                    // amount
    "2026-01-15",             // date
    categoryId,               // category
    "Grocery shopping",       // description
    "expense",                // type
    userEmail                 // user
);
```

#### getTransactionsByType()
```java
List<Transaction> getTransactionsByType(String userEmail, String type)
```
- Gets all transactions for a user by type
- Sorted by date (newest first)
- Returns: List of Transaction objects

**Example:**
```java
List<DatabaseHelper.Transaction> expenses = 
    db.getTransactionsByType(userEmail, "expense");

for (DatabaseHelper.Transaction t : expenses) {
    Log.d("Transaction", t.date + ": $" + t.amount);
}
```

#### deleteTransaction()
```java
boolean deleteTransaction(int transactionId)
```
- Removes transaction
- Returns: `true` if successful

#### updateTransaction()
```java
boolean updateTransaction(int transactionId, double amount, String date, 
                         int categoryId, String description)
```
- Edits existing transaction
- Returns: `true` if successful

---

### 🎯 BUDGET METHODS

#### insertBudget()
```java
long insertBudget(int categoryId, double limit, String period, String userEmail)
```
- Creates new budget
- `period`: "daily", "weekly", or "monthly"
- Returns: Budget ID (>0 if successful)

**Example:**
```java
long budgetId = db.insertBudget(
    foodCategoryId,    // category
    500.00,            // limit
    "monthly",         // period
    userEmail          // user
);
```

#### getBudgets()
```java
List<Budget> getBudgets(String userEmail)
```
- Gets all budgets for a user
- Returns: List of Budget objects

**Example:**
```java
List<DatabaseHelper.Budget> budgets = db.getBudgets(userEmail);

for (DatabaseHelper.Budget b : budgets) {
    Log.d("Budget", "Category: " + b.categoryId + 
          ", Limit: $" + b.limit + ", Period: " + b.period);
}
```

#### deleteBudget()
```java
boolean deleteBudget(int budgetId)
```
- Removes budget
- Returns: `true` if successful

#### updateBudget()
```java
boolean updateBudget(int budgetId, double limit, String period)
```
- Edits budget limit and period
- Returns: `true` if successful

---

## 📊 Data Models

### Category Class
```java
public static class Category {
    public int id;
    public String name;
    public String type;        // "income" or "expense"
    public String userEmail;
}
```

### Transaction Class
```java
public static class Transaction {
    public int id;
    public double amount;
    public String date;        // "YYYY-MM-DD"
    public int categoryId;
    public String description;
    public String type;        // "income" or "expense"
    public String userEmail;
}
```

### Budget Class
```java
public static class Budget {
    public int id;
    public int categoryId;
    public double limit;
    public String period;      // "daily", "weekly", "monthly"
    public String userEmail;
}
```

---

## 🎯 Common Usage Patterns

### 1. Add Income Transaction
```java
DatabaseHelper db = new DatabaseHelper(this);
String userEmail = getCurrentUserEmail();

// Get income categories
List<DatabaseHelper.Category> incomeCategories = 
    db.getCategoriesByType(userEmail, "income");

// Add transaction
long transactionId = db.insertTransaction(
    1500.00,
    "2026-01-15",
    incomeCategories.get(0).id,  // Salary category
    "Monthly salary",
    "income",
    userEmail
);

if (transactionId > 0) {
    Toast.makeText(this, "Income added!", Toast.LENGTH_SHORT).show();
}
```

### 2. Add Expense Transaction
```java
// Get expense categories
List<DatabaseHelper.Category> expenseCategories = 
    db.getCategoriesByType(userEmail, "expense");

// Add transaction
long transactionId = db.insertTransaction(
    50.00,
    "2026-01-15",
    expenseCategories.get(0).id,  // Food category
    "Lunch",
    "expense",
    userEmail
);
```

### 3. Create Budget for Category
```java
// Get expense categories
List<DatabaseHelper.Category> categories = 
    db.getCategoriesByType(userEmail, "expense");

// Find "Food" category
DatabaseHelper.Category foodCategory = null;
for (DatabaseHelper.Category cat : categories) {
    if (cat.name.equals("Food")) {
        foodCategory = cat;
        break;
    }
}

// Create monthly budget
if (foodCategory != null) {
    long budgetId = db.insertBudget(
        foodCategory.id,
        300.00,
        "monthly",
        userEmail
    );
}
```

### 4. Get All Transactions
```java
// Get income
List<DatabaseHelper.Transaction> income = 
    db.getTransactionsByType(userEmail, "income");

// Get expenses
List<DatabaseHelper.Transaction> expenses = 
    db.getTransactionsByType(userEmail, "expense");

// Calculate totals
double totalIncome = 0;
for (DatabaseHelper.Transaction t : income) {
    totalIncome += t.amount;
}

double totalExpenses = 0;
for (DatabaseHelper.Transaction t : expenses) {
    totalExpenses += t.amount;
}

double balance = totalIncome - totalExpenses;
```

### 5. Update User Profile
```java
// Update name
boolean success = db.updateUserProfile(
    userEmail,
    "NewFirstName",
    "NewLastName"
);

// Change password
boolean passwordChanged = db.updateUserPassword(
    userEmail,
    "OldPass123",
    "NewPass456"
);
```

### 6. Add Custom Category
```java
// Add custom income category
long categoryId = db.insertCategory(
    "Rental Income",
    "income",
    userEmail
);

// Add custom expense category
long expenseCategoryId = db.insertCategory(
    "Pet Care",
    "expense",
    userEmail
);
```

---

## 🔐 Security Features

1. **Password Hashing**: All passwords stored as SHA-256 hashes
2. **Email Normalization**: Emails converted to lowercase for consistency
3. **Parameterized Queries**: Protection against SQL injection
4. **Foreign Key Constraints**: Data integrity maintained

---

## 📝 Default Categories

**Income (5):**
1. Salary
2. Business
3. Investments
4. Gifts
5. Other Income

**Expense (8):**
1. Food
2. Transportation
3. Entertainment
4. Bills
5. Shopping
6. Healthcare
7. Education
8. Other Expenses

---

## 🎯 Best Practices

1. **Always check return values**:
   ```java
   if (db.insertTransaction(...) > 0) {
       // Success
   } else {
       // Failed
   }
   ```

2. **Use proper date format**:
   ```java
   SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
   String date = sdf.format(new Date());
   ```

3. **Close cursors** (handled automatically in helper methods)

4. **Handle null users**:
   ```java
   String userEmail = getCurrentUserEmail();
   if (userEmail == null || userEmail.isEmpty()) {
       // Redirect to login
       return;
   }
   ```

5. **Validate before database operations**:
   ```java
   if (!ValidationHelper.isValidEmail(email)) {
       return;
   }
   ```

---

## 🚀 Quick Start Checklist

- [ ] Initialize DatabaseHelper in Activity/Fragment
- [ ] Get current user email from SharedPreferences
- [ ] Load categories using `getCategoriesByType()`
- [ ] Display categories in Spinner/RecyclerView
- [ ] On submit, call `insertTransaction()` or `insertBudget()`
- [ ] Refresh UI with new data
- [ ] Show success/error message to user

---

This reference guide will be essential for Phase 3 implementation!

