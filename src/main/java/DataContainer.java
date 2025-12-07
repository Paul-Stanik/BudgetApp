import java.util.List;

public class DataContainer {
    private List<Transaction> transactions;
    private List<String> expenseCategories;
    private List<String> incomeCategories;

    public DataContainer() {}

    // Transactions
    public List<Transaction> getTransactions() { return transactions; }
    public void setTransactions(List<Transaction> transactions) { this.transactions = transactions; }

    // Expense categories
    public List<String> getExpenseCategories() { return expenseCategories; }
    public void setExpenseCategories(List<String> expenseCategories) { this.expenseCategories = expenseCategories; }

    // Income categories
    public List<String> getIncomeCategories() { return incomeCategories; }
    public void setIncomeCategories(List<String> incomeCategories) { this.incomeCategories = incomeCategories; }
}

