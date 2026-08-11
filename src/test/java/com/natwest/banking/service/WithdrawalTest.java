package com.natwest.banking.service;
import com.natwest.banking.Assertions;
import com.natwest.banking.Test;
import com.natwest.banking.domain.TransactionType;
import com.natwest.banking.repository.InMemoryAccountRepository;
import com.natwest.banking.repository.InMemoryTransactionRepository;
import java.math.BigDecimal;
public final class WithdrawalTest {
 @Test public void withdrawalDecreasesBalance() { BankingAccountService s=service(); s.createAccount("A", new BigDecimal("100")); Assertions.assertEquals(new BigDecimal("60"), s.withdraw("A", new BigDecimal("40")).balance()); }
 @Test public void withdrawalRejectsOverdraft() { BankingAccountService s=service(); s.createAccount("A", new BigDecimal("10")); Assertions.assertThrows(InsufficientFundsException.class, () -> s.withdraw("A", new BigDecimal("11"))); }
 @Test public void withdrawalCreatesLedgerEntry() { BankingAccountService s=service(); s.createAccount("A", new BigDecimal("100")); s.withdraw("A", new BigDecimal("40")); Assertions.assertEquals(TransactionType.WITHDRAWAL, s.getTransactions("A").get(0).type()); }
 private BankingAccountService service(){return new BankingAccountService(new InMemoryAccountRepository(),new InMemoryTransactionRepository());}
}
