package com.natwest.banking.domain;

import java.math.BigDecimal;
import java.util.Objects;

public final class Account {
    private final String id;
    private BigDecimal balance;

    public Account(String id, BigDecimal openingBalance) {
        this.id = Objects.requireNonNull(id, "id");
        this.balance = Objects.requireNonNull(openingBalance, "openingBalance");
    }

    public String id() { return id; }
    public BigDecimal balance() { return balance; }
    public synchronized void credit(BigDecimal amount) { balance = balance.add(amount); }
    public synchronized void debit(BigDecimal amount) { balance = balance.subtract(amount); }
}
