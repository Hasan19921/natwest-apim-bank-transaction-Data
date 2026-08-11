package com.natwest.banking.service;

import com.natwest.banking.Assertions;
import com.natwest.banking.Test;
import com.natwest.banking.domain.AccountSnapshot;
import com.natwest.banking.repository.InMemoryAccountRepository;
import com.natwest.banking.repository.InMemoryTransactionRepository;
import java.math.BigDecimal;

public final class AccountServiceBalanceTest {
    @Test
    public void readsExistingBalance() {
        AccountService service = service();
        service.createAccount("A-1", new BigDecimal("50.00"));
        AccountSnapshot snapshot = service.getBalance("A-1");
        Assertions.assertEquals(new BigDecimal("50.00"), snapshot.balance());
    }

    @Test
    public void rejectsUnknownAccount() {
        Assertions.assertThrows(AccountNotFoundException.class, () -> service().getBalance("missing"));
    }

    private AccountService service() {
        return new BankingAccountService(new InMemoryAccountRepository(), new InMemoryTransactionRepository());
    }
}
