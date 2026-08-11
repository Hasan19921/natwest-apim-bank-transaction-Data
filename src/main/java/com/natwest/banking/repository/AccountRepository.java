package com.natwest.banking.repository;

import com.natwest.banking.domain.Account;
import java.util.Optional;

public interface AccountRepository {
    Account save(Account account);
    Optional<Account> findById(String id);
    boolean existsById(String id);
}
