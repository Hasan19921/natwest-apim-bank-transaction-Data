package com.natwest.banking.service;

import com.natwest.banking.Test;
import com.natwest.banking.Assertions;
import com.natwest.banking.domain.AccountSnapshot;
import com.natwest.banking.repository.InMemoryAccountRepository;
import com.natwest.banking.repository.InMemoryTransactionRepository;

import java.math.BigDecimal;

public final class AccountServiceCreateTest {
    @Test
    public void createsAccountWithOpeningBalance() {
        AccountService service = service();
        AccountSnapshot account = service.createAccount("A-100", new BigDecimal("100.00"));
        Assertions.assertEquals("A-100", account.id());
        Assertions.assertEquals(new BigDecimal("100.00"), account.balance());
    }

    @Test
    public void rejectsNegativeOpeningBalance() {
        Assertions.assertThrows(InvalidAmountException.class,
                () -> service().createAccount("A-100", new BigDecimal("-1.00")));
    }

    private AccountService service() {
        return new BankingAccountService(new InMemoryAccountRepository(), new InMemoryTransactionRepository());
    }
}
