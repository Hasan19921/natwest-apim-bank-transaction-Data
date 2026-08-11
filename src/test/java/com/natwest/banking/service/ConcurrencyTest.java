package com.natwest.banking.service;
import com.natwest.banking.Assertions;
import com.natwest.banking.Test;
import com.natwest.banking.repository.InMemoryAccountRepository;
import com.natwest.banking.repository.InMemoryTransactionRepository;
import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
public final class ConcurrencyTest {
 @Test public void concurrentDepositsPreserveAllCredits() throws Exception { BankingAccountService s=service(); s.createAccount("A",BigDecimal.ZERO); ExecutorService pool=Executors.newFixedThreadPool(8); CountDownLatch start=new CountDownLatch(1); for(int i=0;i<100;i++) pool.submit(()->{start.await();s.deposit("A",BigDecimal.ONE);return null;}); start.countDown(); pool.shutdown(); Assertions.assertTrue(pool.awaitTermination(5,TimeUnit.SECONDS)); Assertions.assertEquals(new BigDecimal("100"),s.getBalance("A").balance()); Assertions.assertEquals(100,s.getTransactions("A").size()); }
 private BankingAccountService service(){return new BankingAccountService(new InMemoryAccountRepository(),new InMemoryTransactionRepository());}
}
