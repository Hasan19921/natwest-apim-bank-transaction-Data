package com.natwest.banking.repository;

import com.natwest.banking.domain.Transaction;
import java.util.List;

public interface TransactionRepository {
    void save(Transaction transaction);
    List<Transaction> findByAccountId(String accountId);
}
