package com.natwest.banking.service;
import com.natwest.banking.Assertions;
import com.natwest.banking.Test;
import com.natwest.banking.repository.InMemoryAccountRepository;
import com.natwest.banking.repository.InMemoryTransactionRepository;
import java.math.BigDecimal;
public final class TransactionHistoryTest {
 @Test public void historyIsScopedToRequestedAccount() { BankingAccountService s=service(); s.createAccount("A",new BigDecimal("100")); s.createAccount("B",new BigDecimal("100")); s.deposit("A",new BigDecimal("5")); s.deposit("B",new BigDecimal("7")); Assertions.assertEquals(1,s.getTransactions("A").size()); Assertions.assertEquals(1,s.getTransactions("B").size()); }
 @Test public void unknownAccountHasNoImplicitHistory() { Assertions.assertThrows(AccountNotFoundException.class,()->service().getTransactions("missing")); }
 private BankingAccountService service(){return new BankingAccountService(new InMemoryAccountRepository(),new InMemoryTransactionRepository());}
}
