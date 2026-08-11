package com.natwest.banking.service;

import com.natwest.banking.domain.Account;
import com.natwest.banking.domain.AccountSnapshot;
import com.natwest.banking.repository.AccountRepository;
import com.natwest.banking.repository.TransactionRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import com.natwest.banking.domain.Transaction;
import com.natwest.banking.domain.TransactionType;

public final class BankingAccountService implements AccountService {
    private final AccountRepository accounts;
    private final TransactionRepository transactions;
    private final Clock clock;

    public BankingAccountService(AccountRepository accounts, TransactionRepository transactions) {
        this(accounts, transactions, Clock.systemUTC());
    }

    /** Clock is injected so transaction timestamps are deterministic in tests. */
    public BankingAccountService(AccountRepository accounts, TransactionRepository transactions, Clock clock) {
        this.accounts = accounts;
        this.transactions = transactions;
        this.clock = clock;
    }

    @Override
    public AccountSnapshot getBalance(String id) {
        return AccountSnapshot.from(accounts.findById(id).orElseThrow(() -> new AccountNotFoundException(id)));
    }

    @Override
    public AccountSnapshot deposit(String id, BigDecimal amount) {
        validatePositive(amount);
        Account account = accounts.findById(id).orElseThrow(() -> new AccountNotFoundException(id));
        account.credit(amount);
        transactions.save(new Transaction(UUID.randomUUID().toString(), id, TransactionType.DEPOSIT, amount, null, Instant.now(clock)));
        return AccountSnapshot.from(account);
    }

    @Override
    public void transfer(String fromId, String toId, BigDecimal amount) {
        validatePositive(amount);
        if (fromId == null || toId == null || fromId.equals(toId)) throw new InvalidTransferException("Transfer requires two different accounts");
        Account from = accounts.findById(fromId).orElseThrow(() -> new AccountNotFoundException(fromId));
        Account to = accounts.findById(toId).orElseThrow(() -> new AccountNotFoundException(toId));
        Account first = from.id().compareTo(to.id()) < 0 ? from : to;
        Account second = first == from ? to : from;
        synchronized (first) {
            synchronized (second) {
                if (from.balance().compareTo(amount) < 0) throw new InsufficientFundsException(fromId);
                from.debit(amount);
                to.credit(amount);
                String transactionId = UUID.randomUUID().toString();
                Instant timestamp = Instant.now(clock);
                transactions.save(new Transaction(transactionId, fromId, TransactionType.TRANSFER_OUT, amount, toId, timestamp));
                transactions.save(new Transaction(transactionId, toId, TransactionType.TRANSFER_IN, amount, fromId, timestamp));
            }
        }
    }

    @Override
    public AccountSnapshot withdraw(String id, BigDecimal amount) {
        validatePositive(amount);
        Account account = accounts.findById(id).orElseThrow(() -> new AccountNotFoundException(id));
        if (account.balance().compareTo(amount) < 0) throw new InsufficientFundsException(id);
        account.debit(amount);
        transactions.save(new Transaction(UUID.randomUUID().toString(), id, TransactionType.WITHDRAWAL, amount, null, Instant.now(clock)));
        return AccountSnapshot.from(account);
    }

    @Override
    public List<Transaction> getTransactions(String id) {
        accounts.findById(id).orElseThrow(() -> new AccountNotFoundException(id));
        return transactions.findByAccountId(id);
    }

    private void validatePositive(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) throw new InvalidAmountException();
    }

    @Override
    public AccountSnapshot createAccount(String id, BigDecimal openingBalance) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Account id is required");
        if (openingBalance == null) throw new InvalidAmountException();
        if (openingBalance.signum() < 0) throw new InvalidAmountException();
        if (accounts.existsById(id)) throw new AccountAlreadyExistsException(id);
        return AccountSnapshot.from(accounts.save(new Account(id, openingBalance)));
    }
}
