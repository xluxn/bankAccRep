
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class FileManager {

    private final File dataFolder;

    public FileManager() {

        dataFolder = new File("data");

        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }
    }

    // Read customer information
    public ArrayList<Customer> loadCustomers() {

        ArrayList<Customer> customers = new ArrayList<>();

        File file = new File(dataFolder, "users.txt");

        if (!file.exists()) {
            return customers;
        }

        try (Scanner reader = new Scanner(file)) {

            while (reader.hasNextLine()) {

                String line = reader.nextLine();

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split("\\|", -1);

                if (data.length != 4) {
                    continue;
                }

                try {
                    Customer customer = new Customer(
                        data[1],
                        data[2],
                        data[3],
                        Integer.parseInt(data[0])
                    );

                    customers.add(customer);

                } catch (NumberFormatException e) {
                    System.out.println("Invalid customer record skipped.");
                }
            }

        } catch (IOException e) {
            System.out.println("Error loading customers: " + e.getMessage());
        }

        return customers;
    }

    // Read account information
    public ArrayList<BankAccount> loadAccounts() {

        ArrayList<BankAccount> accounts = new ArrayList<>();

        File file = new File(dataFolder, "accounts.txt");

        if (!file.exists()) {
            return accounts;
        }

        try (Scanner reader = new Scanner(file)) {

            while (reader.hasNextLine()) {

                String line = reader.nextLine();

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split("\\|", -1);

                if (data.length != 2) {
                    continue;
                }

                try {
                    BankAccount account = new BankAccount(
                        Integer.parseInt(data[0]),
                        new BigDecimal(data[1])
                    );

                    accounts.add(account);

                } catch (NumberFormatException e) {
                    System.out.println("Invalid account record skipped.");
                }
            }

        } catch (IOException e) {
            System.out.println("Error loading accounts: " + e.getMessage());
        }

        return accounts;
    }

    // Read transaction history
    public ArrayList<Transaction> loadTransactions() {

        ArrayList<Transaction> transactions = new ArrayList<>();

        File file = new File(dataFolder, "transactions.txt");

        if (!file.exists()) {
            return transactions;
        }

        try (Scanner reader = new Scanner(file)) {

            while (reader.hasNextLine()) {

                String line = reader.nextLine();

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split("\\|", -1);

                if (data.length != 6) {
                    continue;
                }

                try {
                    Transaction transaction = new Transaction(
                        Integer.parseInt(data[0]),
                        Integer.parseInt(data[1]),
                        data[2],
                        new BigDecimal(data[3]),
                        data[4],
                        data[5]
                    );

                    transactions.add(transaction);

                } catch (NumberFormatException e) {
                    System.out.println("Invalid transaction record skipped.");
                }
            }

        } catch (IOException e) {
            System.out.println("Error loading transactions: " + e.getMessage());
        }

        return transactions;
    }

    // Save all application information
    public void saveAll(List<Customer> customers,
                        List<BankAccount> accounts,
                        List<Transaction> transactions) {

        saveCustomers(customers);
        saveAccounts(accounts);
        saveTransactions(transactions);
    }

    private String clean(String value) {
        return value.replace("|", "/")
                    .replace("\n", " ")
                    .replace("\r", " ");
    }

    private void saveCustomers(List<Customer> customers) {

        File file = new File(dataFolder, "users.txt");

        try (BufferedWriter writer =
                 new BufferedWriter(new FileWriter(file))) {

            for (Customer customer : customers) {

                writer.write(
                    customer.getAccountNumber() + "|" +
                    clean(customer.getName()) + "|" +
                    clean(customer.getUsername()) + "|" +
                    customer.getPasswordHash()
                );

                writer.newLine();
            }

        } catch (IOException e) {
            System.out.println("Error saving customers: " + e.getMessage());
        }
    }

    private void saveAccounts(List<BankAccount> accounts) {

        File file = new File(dataFolder, "accounts.txt");

        try (BufferedWriter writer =
                 new BufferedWriter(new FileWriter(file))) {

            for (BankAccount account : accounts) {

                writer.write(
                    account.getAccountNumber() + "|" +
                    account.getBalance().toPlainString()
                );

                writer.newLine();
            }

        } catch (IOException e) {
            System.out.println("Error saving accounts: " + e.getMessage());
        }
    }

    private void saveTransactions(List<Transaction> transactions) {

        File file = new File(dataFolder, "transactions.txt");

        try (BufferedWriter writer =
                 new BufferedWriter(new FileWriter(file))) {

            for (Transaction transaction : transactions) {

                writer.write(
                    transaction.getTransactionId() + "|" +
                    transaction.getAccountNumber() + "|" +
                    transaction.getType() + "|" +
                    transaction.getAmount().toPlainString() + "|" +
                    clean(transaction.getDate()) + "|" +
                    clean(transaction.getDescription())
                );

                writer.newLine();
            }

        } catch (IOException e) {
            System.out.println("Error saving transactions: " + e.getMessage());
        }
    }
}
