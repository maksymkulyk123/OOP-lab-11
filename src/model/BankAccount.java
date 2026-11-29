package model;

import exceptions.InvalidAccountDataException;
import exceptions.TransactionException;

public abstract class BankAccount {
    private String customerName;
    private final Long accountNumber;
    private Long userId;
    private String userPassword;
    private Double accountBalance;

    public BankAccount(String customerName, Long accountNumber, Long userId, String userPassword) {
        setCustomerName(customerName);
        this.accountNumber = accountNumber;
        setUserId(userId);
        setUserPassword(userPassword);
        accountBalance = 0.0;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        if (customerName == null || customerName.isBlank()) {
            throw new InvalidAccountDataException("Customer name cannot be empty.");
        }
        this.customerName = customerName;
    }

    public Long getAccountNumber() {
        return accountNumber;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        if (userId == null) {
            throw new InvalidAccountDataException("Enter a numeric user ID.");
        }
        this.userId = userId;
    }

    public String getUserPassword() {
        return userPassword;
    }

    public void setUserPassword(String userPassword) {
        if (userPassword == null || userPassword.length() < 8
                || !userPassword.chars().anyMatch(Character::isDigit)) {
            throw new InvalidAccountDataException("Password must have at least 8 characters and a digit.");
        }
        this.userPassword = userPassword;
    }

    public Double getAccountBalance() {
        return accountBalance;
    }

    public void setAccountBalance(Double accountBalance) {
        if (accountBalance == null || !Double.isFinite(accountBalance) || accountBalance < 0) {
            throw new TransactionException("Balance must be a finite, non-negative number.");
        }
        this.accountBalance = accountBalance;
    }

    protected void checkAmount(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new TransactionException("Amount must be a finite number greater than zero.");
        }
    }

    public abstract void deposit(double amount);

    public abstract void withdraw(double amount);
}
