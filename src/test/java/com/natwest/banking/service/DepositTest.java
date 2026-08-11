package com.natwest.banking.service;

import com.natwest.banking.Assertions;
import com.natwest.banking.Test;
import com.natwest.banking.domain.AccountSnapshot;
import com.natwest.banking.domain.Transaction;
import com.natwest.banking.domain.TransactionType;
import com.natwest.banking.repository.InMemoryAccountRepository;
import com.natwest.banking.repository.InMemoryTransactionRepository;
import java.math.BigDecimal;
import java.util.List;

public final class DepositTest {
    @Test
    public void depositIncreasesBalance() {
        AccountService service = service();
        service.createAccount("A-1", new BigDecimal("10.00"));
        AccountSnapshot result = service.deposit("A-1", new BigDecimal("7.50"));
        Assertions.assertEquals(new BigDecimal("17.50"), result.balance());
    }

    @Test
    public void depositCreatesLedgerEntry() {
        BankingAccountService service = service();
        service.createAccount("A-1", new BigDecimal("10.00"));
        service.deposit("A-1", new BigDecimal("7.50"));
        List<Transaction> ledger = service.getTransactions("A-1");
        Assertions.assertEquals(1, ledger.size());
        Assertions.assertEquals(TransactionType.DEPOSIT, ledger.get(0).type());
        Assertions.assertEquals(new BigDecimal("7.50"), ledger.get(0).amount());
    }

    @Test
    public void depositRejectsZero() {
        Assertions.assertThrows(InvalidAmountException.class, () -> {
            BankingAccountService service = service();
            service.createAccount("A-1", new BigDecimal("10.00"));
            service.deposit("A-1", BigDecimal.ZERO);
        });
    }

    private BankingAccountService service() {
        return new BankingAccountService(new InMemoryAccountRepository(), new InMemoryTransactionRepository());
    }
}
