package com.natwest.banking.service;

import com.natwest.banking.domain.AccountSnapshot;
import java.math.BigDecimal;

public interface AccountService {
    AccountSnapshot createAccount(String id, BigDecimal openingBalance);
    AccountSnapshot getBalance(String id);
    AccountSnapshot deposit(String id, BigDecimal amount);
    AccountSnapshot withdraw(String id, BigDecimal amount);
    void transfer(String fromId, String toId, BigDecimal amount);
    java.util.List<com.natwest.banking.domain.Transaction> getTransactions(String id);
}
