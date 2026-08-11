package com.natwest.banking.service;
import com.natwest.banking.Assertions;
import com.natwest.banking.Test;
import com.natwest.banking.domain.Account;
import com.natwest.banking.domain.Transaction;
import com.natwest.banking.domain.TransactionType;
import com.natwest.banking.repository.InMemoryAccountRepository;
import com.natwest.banking.repository.InMemoryTransactionRepository;
import java.math.BigDecimal;
import java.time.Instant;
public final class RepositoryTest {
 @Test public void accountRepositoryReturnsSavedAccount(){InMemoryAccountRepository r=new InMemoryAccountRepository();Account a=new Account("A",BigDecimal.ONE);r.save(a);Assertions.assertEquals(a,r.findById("A").orElseThrow());}
 @Test public void transactionRepositoryReturnsCopies(){InMemoryTransactionRepository r=new InMemoryTransactionRepository();Transaction t=new Transaction("1","A",TransactionType.DEPOSIT,BigDecimal.ONE,null,Instant.now());r.save(t);var list=r.findByAccountId("A");Assertions.assertEquals(1,list.size());Assertions.assertEquals("1",list.get(0).id());}
}
