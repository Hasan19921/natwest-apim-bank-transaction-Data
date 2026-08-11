package com.natwest.banking.domain;

import java.math.BigDecimal;

public record AccountSnapshot(String id, BigDecimal balance) {
    public static AccountSnapshot from(Account account) {
        return new AccountSnapshot(account.id(), account.balance());
    }
}
