package org.example;

import org.example.exceptions.TransferException;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

public class Account {
    // final не позволяет менять ссылку объекта (как следствие и его тип), но с помощью особых функций дозволено менять значение
    private final String id;
    private volatile BigDecimal balance;

    public Account(BigDecimal balance) {
        if (balance.compareTo(BigDecimal.ZERO) <= 0) throw new TransferException("Balance must be > 0");
        this.id = UUID.randomUUID().toString();
        this.balance = balance;
    }

    public String getId() {
        return id;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    void deposit(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new TransferException("Amount transfer must be > 0");
        this.balance = this.balance.add(amount);
    }

    void withdraw(BigDecimal amount)  {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new TransferException("Amount transfer must be > 0");
        if (balance.compareTo(amount) < 0) throw new TransferException("Balance must be > amount transfer");
        this.balance = this.balance.subtract(amount);
    }

    @Override
    public String toString() {
        return "Account{" +
                "id='" + id + '\'' +
                ", balance=" + balance +
                '}';
    }
}
