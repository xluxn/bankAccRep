
import java.math.BigDecimal;
import java.util.ArrayList;

public class Bank {

    private ArrayList<Customer> customers;
    private ArrayList<BankAccount> accounts;
    private ArrayList<Transaction> transactions;

    private FileManager fileManager;

    private int nextAccountNumber = 1001;
    private int nextTransactionId = 1;

    public Bank() {

        fileManager = new FileManager();

        // Restore objects from text files
        accounts = fileManager.loadAccounts();
        customers = fileManager.loadCustomers();
        transactions = fileManager.loadTransactions();

        // Determine the next available account number
        for (BankAccount account : accounts) {
            nextAccountNumber = Math.max(
                nextAccountNumber,
                account.getAccountNumber() + 1
            );
        }

        // Determine the next transaction ID
        for (Transaction transaction : transactions) {
            nextTransactionId = Math.max(
                nextTransactionId,
                transaction.getTransactionId() + 1
            );
        }

        System.out.println("Bank data loaded successfully.");
    }

    // Create a new customer and bank account
    public Customer createAccount(String name, String username,
                                  String password, BigDecimal initialDeposit) {

        if (name == null || name.trim().isEmpty() ||
            username == null || username.trim().isEmpty() ||
            password == null || password.isEmpty()) {

            throw new IllegalArgumentException(
                "All customer information is required."
            );
        }

        if (username.contains("|") || username.contains("\n") ||
            username.contains("\r")) {

            throw new IllegalArgumentException("Invalid username.");
        }

        if (password.contains("\n") || password.contains("\r")) {
            throw new IllegalArgumentException("Invalid password.");
        }

        if (initialDeposit == null ||
            initialDeposit.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                "Initial deposit cannot be negative."
            );
        }

        if (initialDeposit.scale() > 2) {
            throw new IllegalArgumentException(
                "Maximum two decimal places allowed."
            );
        }

        if (usernameExists(username)) {
            throw new IllegalArgumentException(
                "Username already exists."
            );
        }

        int accountNumber = nextAccountNumber++;

        Customer customer = new Customer(
            name.trim(),
            username.trim(),
            Customer.hashPassword(password),
            accountNumber
        );

        BankAccount account = new BankAccount(
            accountNumber,
            initialDeposit
        );

        customers.add(customer);
        accounts.add(account);

        if (initialDeposit.compareTo(BigDecimal.ZERO) > 0) {

            addTransaction(
                accountNumber,
                "INITIAL_DEPOSIT",
                initialDeposit,
                "Initial account deposit"
            );
        }

        saveData();

        return customer;
    }

    // Check whether a username already exists
    private boolean usernameExists(String username) {

        for (Customer customer : customers) {

            if (customer.getUsername().equalsIgnoreCase(username)) {
                return true;
            }
        }

        return false;
    }

    // Authenticate a customer
    public Customer login(String username, String password) {

        for (Customer customer : customers) {

            if (customer.getUsername().equalsIgnoreCase(username) &&
                customer.checkPassword(password)) {

                return customer;
            }
        }

        return null;
    }

    // Find an account using its account number
    public BankAccount findAccount(int accountNumber) {

        for (BankAccount account : accounts) {

            if (account.getAccountNumber() == accountNumber) {
                return account;
            }
        }

        return null;
    }

    // Get the account belonging to a customer
    public BankAccount getAccountFor(Customer customer) {

        if (customer == null) {
            return null;
        }

        return findAccount(customer.getAccountNumber());
    }

    // Deposit money
    public void deposit(Customer customer, BigDecimal amount) {

        BankAccount account = getAccountFor(customer);

        if (account == null) {
            throw new IllegalArgumentException("Account not found.");
        }

        account.deposit(amount);

        addTransaction(
            account.getAccountNumber(),
            "DEPOSIT",
            amount,
            "Money deposited"
        );

        saveData();
    }

    // Withdraw money
    public void withdraw(Customer customer, BigDecimal amount) {

        BankAccount account = getAccountFor(customer);

        if (account == null) {
            throw new IllegalArgumentException("Account not found.");
        }

        account.withdraw(amount);

        addTransaction(
            account.getAccountNumber(),
            "WITHDRAWAL",
            amount,
            "Money withdrawn"
        );

        saveData();
    }

    // Transfer money between two accounts
    public void transfer(Customer sender, int recipientAccountNumber,
                         BigDecimal amount) {

        BankAccount senderAccount = getAccountFor(sender);
        BankAccount recipientAccount = findAccount(recipientAccountNumber);

        if (senderAccount == null || recipientAccount == null) {
            throw new IllegalArgumentException("Account not found.");
        }

        if (senderAccount.getAccountNumber() == recipientAccountNumber) {
            throw new IllegalArgumentException(
                "You cannot transfer money to your own account."
            );
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Transfer amount must be greater than zero."
            );
        }

        if (senderAccount.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient funds.");
        }

        // Execute transfer
        senderAccount.withdraw(amount);
        recipientAccount.deposit(amount);

        // Record both sides of the transfer
        addTransaction(
            senderAccount.getAccountNumber(),
            "TRANSFER_SENT",
            amount,
            "Transfer to account " + recipientAccountNumber
        );

        addTransaction(
            recipientAccount.getAccountNumber(),
            "TRANSFER_RECEIVED",
            amount,
            "Transfer from account " + senderAccount.getAccountNumber()
        );

        saveData();
    }

    // Add a transaction to the transaction list
    private void addTransaction(int accountNumber, String type,
                                BigDecimal amount, String description) {

        Transaction transaction = new Transaction(
            nextTransactionId++,
            accountNumber,
            type,
            amount,
            Transaction.currentDate(),
            description
        );

        transactions.add(transaction);
    }

    // Return transaction history for a specific customer
    public ArrayList<Transaction> getTransactionHistory(Customer customer) {

        ArrayList<Transaction> history = new ArrayList<>();

        if (customer == null) {
            return history;
        }

        for (Transaction transaction : transactions) {

            if (transaction.getAccountNumber() ==
                customer.getAccountNumber()) {

                history.add(transaction);
            }
        }

        return history;
    }

    // Save all information
    public void saveData() {

        fileManager.saveAll(customers, accounts, transactions);
    }
}
