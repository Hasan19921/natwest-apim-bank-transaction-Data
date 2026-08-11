package com.natwest.banking.service;

import com.natwest.banking.domain.Account;
import com.natwest.banking.domain.AccountSnapshot;
import com.natwest.banking.repository.AccountRepository;
import com.natwest.banking.repository.TransactionRepository;

import java.math.BigDecimal;

public final class BankingAccountService implements AccountService {
    private final AccountRepository accounts;
    private final TransactionRepository transactions;

    public BankingAccountService(AccountRepository accounts, TransactionRepository transactions) {
        this.accounts = accounts;
        this.transactions = transactions;
    }

    @Override
    public AccountSnapshot getBalance(String id) {
        return AccountSnapshot.from(accounts.findById(id).orElseThrow(() -> new AccountNotFoundException(id)));
    }

    @Override
    public AccountSnapshot createAccount(String id, BigDecimal openingBalance) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Account id is required");
        if (openingBalance == null || openingBalance.signum() < 0) throw new InvalidAmountException();
        if (accounts.existsById(id)) throw new AccountAlreadyExistsException(id);
        return AccountSnapshot.from(accounts.save(new Account(id, openingBalance)));
    }
}
