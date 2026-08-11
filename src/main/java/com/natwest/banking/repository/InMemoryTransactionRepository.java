package com.natwest.banking.repository;

import com.natwest.banking.domain.Transaction;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public final class InMemoryTransactionRepository implements TransactionRepository {
    private final ConcurrentHashMap<String, CopyOnWriteArrayList<Transaction>> ledger = new ConcurrentHashMap<>();
    public void save(Transaction transaction) { ledger.computeIfAbsent(transaction.accountId(), k -> new CopyOnWriteArrayList<>()).add(transaction); }
    public List<Transaction> findByAccountId(String accountId) { return List.copyOf(ledger.getOrDefault(accountId, new CopyOnWriteArrayList<>())); }
}
