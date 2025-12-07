import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDate;

public class Transaction {
    private String category;
    private double amount;
    private String type;
    private LocalDate date;

    // Default constructor required by Jackson
    public Transaction() {}

    public Transaction(String category, double amount, String type, LocalDate date) {
        this.category = category;
        this.amount = amount;
        this.type = type;
        this.date = date;
    }

    // --- Getters and setters ---
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    // --- Computed property for GUI display, ignored in JSON ---
    @JsonIgnore
    public String getDateString() {
        return date.toString();
    }
}


