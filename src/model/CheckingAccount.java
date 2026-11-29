package model;

import exceptions.TransactionException;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CheckingAccount extends BankAccount {
    private double dailyWithdrawalLimit = 300;
    private LocalDate withdrawalDate;
    private BigDecimal withdrawnToday = BigDecimal.ZERO;

    public CheckingAccount(String customerName, Long accountNumber, Long userId, String userPassword) {
        super(customerName, accountNumber, userId, userPassword);
    }

    public double getDailyWithdrawalLimit() {
        return dailyWithdrawalLimit;
    }

    public void setDailyWithdrawalLimit(double dailyWithdrawalLimit) {
        if (!Double.isFinite(dailyWithdrawalLimit) || dailyWithdrawalLimit < 0) {
            throw new TransactionException("Daily withdrawal limit must be finite and non-negative.");
        }
        this.dailyWithdrawalLimit = dailyWithdrawalLimit;
    }

    @Override
    public void deposit(double amount) {
        checkAmount(amount);
        BigDecimal balance = BigDecimal.valueOf(getAccountBalance());
        updateBalance(balance.add(BigDecimal.valueOf(amount)));
    }

    @Override
    public void withdraw(double amount) {
        checkAmount(amount);
        if (amount > getAccountBalance()) {
            throw new TransactionException("Insufficient funds.");
        }

        LocalDate today = LocalDate.now();
        BigDecimal value = BigDecimal.valueOf(amount);
        BigDecimal previous = today.equals(withdrawalDate) ? withdrawnToday : BigDecimal.ZERO;
        BigDecimal total = previous.add(value);
        if (total.compareTo(BigDecimal.valueOf(dailyWithdrawalLimit)) > 0) {
            throw new TransactionException("Daily withdrawal limit exceeded.");
        }

        BigDecimal balance = BigDecimal.valueOf(getAccountBalance());
        updateBalance(balance.subtract(value));
        withdrawnToday = total;
        withdrawalDate = today;
    }

    private void updateBalance(BigDecimal balance) {
        double newBalance = balance.doubleValue();
        if (!Double.isFinite(newBalance) || BigDecimal.valueOf(newBalance).compareTo(balance) != 0) {
            throw new TransactionException("The resulting balance cannot be stored exactly.");
        }
        setAccountBalance(newBalance);
    }
}
