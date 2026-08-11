package com.natwest.banking.repository;

import com.natwest.banking.domain.Account;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemoryAccountRepository implements AccountRepository {
    private final ConcurrentHashMap<String, Account> accounts = new ConcurrentHashMap<>();
    public Account save(Account account) { accounts.put(account.id(), account); return account; }
    public Optional<Account> findById(String id) { return Optional.ofNullable(accounts.get(id)); }
    public boolean existsById(String id) { return accounts.containsKey(id); }
}
