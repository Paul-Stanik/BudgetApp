import java.util.ArrayList;
import java.util.List;

public class Account {
    private List<Transaction> transactions = new ArrayList<>();

    public void addTransaction(Transaction t) {
        transactions.add(t);
    }

    public void removeTransaction(int index) {
        if(index >= 0 && index < transactions.size()) {
            transactions.remove(index);
        }
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    // Add this so JSON loader can set the list
    public void setTransactions(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    public double getBalance() {
        double balance = 0;
        for(Transaction t : transactions) {
            if("Income".equalsIgnoreCase(t.getType())) balance += t.getAmount();
            else if("Expense".equalsIgnoreCase(t.getType())) balance -= t.getAmount();
        }
        return balance;
    }
}
