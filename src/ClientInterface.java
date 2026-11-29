import exceptions.AccountException;
import exceptions.AuthenticationException;
import exceptions.InvalidAccountDataException;
import exceptions.TransactionException;
import model.CheckingAccount;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class ClientInterface {
    private final Map<Long, CheckingAccount> accounts = new HashMap<>();
    private final Scanner scanner = new Scanner(System.in);
    private long nextAccountNumber = 1;

    public void start() {
        while (true) {
            printMainMenu();
            try {
                switch (read(">>> Choose your option: ").trim()) {
                    case "1" -> addNewAccount();
                    case "2" -> deleteAccount();
                    case "3" -> deposit();
                    case "4" -> withdraw();
                    case "5" -> printInfo();
                    case "6" -> { return; }
                    default -> throw new InvalidAccountDataException("Choose an option from 1 to 6.");
                }
            } catch (AccountException e) {
                System.err.println("Error: " + e.getMessage());
            } catch (NoSuchElementException e) {
                return;
            }
        }
    }

    private void printMainMenu() {
        System.out.println("""

                Banking system
                1 - Create account
                2 - Delete account
                3 - Make account deposit
                4 - Make account withdrawal
                5 - Print account info
                6 - Exit""");
    }

    private void addNewAccount() {
        String name = read(">>> Enter customer name: ").trim();
        long userId = readUserId();
        String password = read(">>> Enter user password: ");
        String confirmation = read(">>> Confirm password: ");

        if (accounts.containsKey(userId)) {
            throw new InvalidAccountDataException("This user ID is already in use.");
        }
        if (!password.equals(confirmation)) {
            throw new InvalidAccountDataException("Passwords do not match.");
        }

        CheckingAccount account = new CheckingAccount(name, nextAccountNumber, userId, password);
        accounts.put(userId, account);
        nextAccountNumber++;
        System.out.println("Account created.");
    }

    private void deleteAccount() {
        CheckingAccount account = readAccount();
        if (account.getAccountBalance() != 0) {
            throw new TransactionException("Only an account with zero balance can be deleted.");
        }
        accounts.remove(account.getUserId());
        System.out.println("Account deleted.");
    }

    private void deposit() {
        CheckingAccount account = readAccount();
        account.deposit(readAmount());
        System.out.println("Deposit completed.");
    }

    private void withdraw() {
        CheckingAccount account = readAccount();
        account.withdraw(readAmount());
        System.out.println("Withdrawal completed.");
    }

    private void printInfo() {
        CheckingAccount account = readAccount();
        System.out.println("Account info:");
        System.out.println(" - customer name: " + account.getCustomerName());
        System.out.println(" - account number: " + account.getAccountNumber());
        System.out.println(" - account balance: " + account.getAccountBalance());
        System.out.println(" - account type: Checking");
        System.out.println(" - account daily withdrawal limit: " + account.getDailyWithdrawalLimit());
    }

    private CheckingAccount readAccount() {
        long userId = readUserId();
        String password = read(">>> Enter user password: ");
        CheckingAccount account = accounts.get(userId);
        if (account == null || !account.getUserPassword().equals(password)) {
            throw new AuthenticationException("Invalid user ID or password.");
        }
        return account;
    }

    private long readUserId() {
        try {
            return Long.parseLong(read(">>> Enter user ID: ").trim());
        } catch (NumberFormatException e) {
            throw new InvalidAccountDataException("Enter a numeric user ID.");
        }
    }

    private double readAmount() {
        try {
            String input = read(">>> Enter amount: ").trim();
            double amount = Double.parseDouble(input);
            if (!Double.isFinite(amount) || amount <= 0) {
                throw new TransactionException("Amount must be a finite number greater than zero.");
            }
            if (BigDecimal.valueOf(amount).compareTo(new BigDecimal(input)) != 0) {
                throw new TransactionException("The amount cannot be stored exactly.");
            }
            return amount;
        } catch (NumberFormatException e) {
            throw new InvalidAccountDataException("Enter a numeric amount.");
        }
    }

    private String read(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }
}
