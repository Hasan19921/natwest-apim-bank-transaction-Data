package com.natwest.banking.service;
import com.natwest.banking.Assertions;
import com.natwest.banking.Test;
import com.natwest.banking.domain.TransactionType;
import com.natwest.banking.repository.InMemoryAccountRepository;
import com.natwest.banking.repository.InMemoryTransactionRepository;
import java.math.BigDecimal;
public final class TransferTest {
 @Test public void transferMovesMoneyBetweenAccounts() { BankingAccountService s=service(); s.createAccount("A", new BigDecimal("100")); s.createAccount("B", new BigDecimal("25")); s.transfer("A","B",new BigDecimal("40")); Assertions.assertEquals(new BigDecimal("60"),s.getBalance("A").balance()); Assertions.assertEquals(new BigDecimal("65"),s.getBalance("B").balance()); }
 @Test public void transferWritesTwoLedgerEntries() { BankingAccountService s=service(); s.createAccount("A",new BigDecimal("100")); s.createAccount("B",new BigDecimal("25")); s.transfer("A","B",new BigDecimal("40")); Assertions.assertEquals(TransactionType.TRANSFER_OUT,s.getTransactions("A").get(0).type()); Assertions.assertEquals(TransactionType.TRANSFER_IN,s.getTransactions("B").get(0).type()); Assertions.assertEquals("B",s.getTransactions("A").get(0).relatedAccountId()); Assertions.assertEquals("A",s.getTransactions("B").get(0).relatedAccountId()); }
 @Test public void transferRejectsInsufficientFundsWithoutChangingBalances() { BankingAccountService s=service(); s.createAccount("A",new BigDecimal("10")); s.createAccount("B",new BigDecimal("25")); Assertions.assertThrows(InsufficientFundsException.class,()->s.transfer("A","B",new BigDecimal("11"))); Assertions.assertEquals(new BigDecimal("10"),s.getBalance("A").balance()); Assertions.assertEquals(new BigDecimal("25"),s.getBalance("B").balance()); }
 @Test public void transferRejectsSameAccount() { BankingAccountService s=service(); s.createAccount("A",new BigDecimal("10")); Assertions.assertThrows(InvalidTransferException.class,()->s.transfer("A","A",new BigDecimal("1"))); }
 private BankingAccountService service(){return new BankingAccountService(new InMemoryAccountRepository(),new InMemoryTransactionRepository());}
}
