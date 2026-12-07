
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {

    private int transactionId;
    private int accountNumber;
    private String type;
    private BigDecimal amount;
    private String date;
    private String description;

    public Transaction(int transactionId, int accountNumber,
                       String type, BigDecimal amount,
                       String date, String description) {

        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.date = date;
        this.description = description;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public int getAccountNumber() {
        return accountNumber;
    }

    public String getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }

    public void displayTransaction() {

        System.out.println("--------------------------------");

        System.out.println("Transaction ID: " + transactionId);
        System.out.println("Type: " + type);
        System.out.println("Amount: $" + amount.toPlainString());
        System.out.println("Date: " + date);
        System.out.println("Description: " + description);
    }

    public static String currentDate() {
        return LocalDateTime.now().toString();
    }
}
