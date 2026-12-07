
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    private static Scanner input = new Scanner(System.in);
    private static Bank bank = new Bank();

    public static void main(String[] args) {

        boolean running = true;

        System.out.println("\n================================");
        System.out.println("       WELCOME TO MYBANK");
        System.out.println("================================");

        while (running) {

            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("1. Create an Account");
            System.out.println("2. Login");
            System.out.println("3. Exit");

            int choice = readInt("Choose an option: ");

            switch (choice) {

                case 1:
                    createAccount();
                    break;

                case 2:
                    login();
                    break;

                case 3:
                    bank.saveData();
                    System.out.println("\nThank you for using MyBank!");
                    running = false;
                    break;

                default:
                    System.out.println("Invalid option. Try again.");
            }
        }

        input.close();
    }

    // Account registration
    private static void createAccount() {

        System.out.println("\n========== CREATE ACCOUNT ==========");

        System.out.print("Enter your full name: ");
        String name = input.nextLine().trim();

        System.out.print("Create username: ");
        String username = input.nextLine().trim();

        System.out.print("Create password: ");
        String password = input.nextLine();

        BigDecimal initialDeposit = readMoney(
            "Initial deposit ($): "
        );

        try {

            Customer customer = bank.createAccount(
                name,
                username,
                password,
                initialDeposit
            );

            System.out.println("\nAccount successfully created!");
            System.out.println(
                "Your account number: " + customer.getAccountNumber()
            );

            System.out.println(
                "Welcome to MyBank, " + customer.getName() + "!"
            );

        } catch (IllegalArgumentException e) {

            System.out.println("\nError: " + e.getMessage());
        }
    }

    // Customer login
    private static void login() {

        System.out.println("\n========== MYBANK LOGIN ==========");

        System.out.print("Username: ");
        String username = input.nextLine().trim();

        System.out.print("Password: ");
        String password = input.nextLine();

        Customer customer = bank.login(username, password);

        if (customer == null) {

            System.out.println("\nInvalid username or password.");
            return;
        }

        System.out.println("\nLogin successful!");
        System.out.println("Welcome, " + customer.getName() + "!");

        customerMenu(customer);
    }

    // Customer dashboard
    private static void customerMenu(Customer customer) {

        boolean loggedIn = true;

        while (loggedIn) {

            System.out.println("\n================================");
            System.out.println("         MYBANK DASHBOARD");
            System.out.println("================================");

            System.out.println("Account: " + customer.getAccountNumber());

            System.out.println("\n1. Check Balance");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Transfer Money");
            System.out.println("5. Transaction History");
            System.out.println("6. Logout");

            int choice = readInt("\nChoose an option: ");

            switch (choice) {

                case 1:
                    checkBalance(customer);
                    break;

                case 2:
                    depositMoney(customer);
                    break;

                case 3:
                    withdrawMoney(customer);
                    break;

                case 4:
                    transferMoney(customer);
                    break;

                case 5:
                    showHistory(customer);
                    break;

                case 6:
                    System.out.println("\nYou have been logged out.");
                    loggedIn = false;
                    break;

                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    // Display account balance
    private static void checkBalance(Customer customer) {

        BankAccount account = bank.getAccountFor(customer);

        if (account == null) {
            System.out.println("Account not found.");
            return;
        }

        System.out.println("\n========== ACCOUNT BALANCE ==========");

        System.out.println(
            "Current balance: $" +
            account.getBalance().toPlainString()
        );
    }

    // Deposit money
    private static void depositMoney(Customer customer) {

        System.out.println("\n========== DEPOSIT MONEY ==========");

        BigDecimal amount = readMoney("Enter deposit amount: ");

        try {

            bank.deposit(customer, amount);

            System.out.println("\nDeposit successful!");

            checkBalance(customer);

        } catch (IllegalArgumentException e) {

            System.out.println("\nError: " + e.getMessage());
        }
    }

    // Withdraw money
    private static void withdrawMoney(Customer customer) {

        System.out.println("\n========== WITHDRAW MONEY ==========");

        BigDecimal amount = readMoney("Enter withdrawal amount: ");

        try {

            bank.withdraw(customer, amount);

            System.out.println("\nWithdrawal successful!");

            checkBalance(customer);

        } catch (IllegalArgumentException e) {

            System.out.println("\nError: " + e.getMessage());
        }
    }

    // Transfer money
    private static void transferMoney(Customer customer) {

        System.out.println("\n========== TRANSFER MONEY ==========");

        int recipient = readInt("Enter recipient account number: ");

        BigDecimal amount = readMoney("Enter transfer amount: ");

        try {

            bank.transfer(customer, recipient, amount);

            System.out.println("\nTransfer successful!");

            checkBalance(customer);

        } catch (IllegalArgumentException e) {

            System.out.println("\nError: " + e.getMessage());
        }
    }

    // Display transaction history
    private static void showHistory(Customer customer) {

        System.out.println("\n========== TRANSACTION HISTORY ==========");

        ArrayList<Transaction> history =
            bank.getTransactionHistory(customer);

        if (history.isEmpty()) {

            System.out.println("No transactions found.");
            return;
        }

        for (Transaction transaction : history) {

            transaction.displayTransaction();
        }

        System.out.println("--------------------------------");
    }

    // Read an integer safely
    private static int readInt(String message) {

        while (true) {

            System.out.print(message);

            String value = input.nextLine();

            try {

                return Integer.parseInt(value.trim());

            } catch (NumberFormatException e) {

                System.out.println("Please enter a valid number.");
            }
        }
    }

    // Read money safely, allowing zero for initial deposits
    private static BigDecimal readMoney(String message) {

        while (true) {

            System.out.print(message);

            String value = input.nextLine().trim();

            try {

                BigDecimal amount = new BigDecimal(value)
                    .setScale(2, RoundingMode.UNNECESSARY);

                if (amount.compareTo(BigDecimal.ZERO) < 0) {
                    System.out.println("Amount cannot be negative.");
                    continue;
                }

                return amount;

            } catch (NumberFormatException |
                     ArithmeticException e) {

                System.out.println(
                    "Please enter a valid amount with up to 2 decimal places."
                );
            }
        }
    }
}
