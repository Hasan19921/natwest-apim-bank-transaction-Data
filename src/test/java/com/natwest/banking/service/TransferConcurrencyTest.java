package com.natwest.banking.service;
import com.natwest.banking.Assertions;
import com.natwest.banking.Test;
import com.natwest.banking.repository.*;
import java.math.BigDecimal;
import java.util.concurrent.*;
public final class TransferConcurrencyTest {
 @Test public void concurrentTransfersCannotOverdrawSource() throws Exception {
  BankingAccountService s=new BankingAccountService(new InMemoryAccountRepository(),new InMemoryTransactionRepository());
  s.createAccount("A",new BigDecimal("100"));s.createAccount("B",BigDecimal.ZERO);s.createAccount("C",BigDecimal.ZERO);
  ExecutorService pool=Executors.newFixedThreadPool(2);CountDownLatch start=new CountDownLatch(1);
  Future<?> f1=pool.submit(()->{start.await();try{s.transfer("A","B",new BigDecimal("75"));}catch(Exception ignored){}return null;});
  Future<?> f2=pool.submit(()->{start.await();try{s.transfer("A","C",new BigDecimal("75"));}catch(Exception ignored){}return null;});
  start.countDown();f1.get();f2.get();pool.shutdown();
  Assertions.assertEquals(new BigDecimal("25"),s.getBalance("A").balance());
 }
}
