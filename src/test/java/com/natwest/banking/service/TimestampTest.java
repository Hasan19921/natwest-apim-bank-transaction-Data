package com.natwest.banking.service;
import com.natwest.banking.Assertions;
import com.natwest.banking.Test;
import com.natwest.banking.repository.InMemoryAccountRepository;
import com.natwest.banking.repository.InMemoryTransactionRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
public final class TimestampTest {
 @Test public void transactionUsesInjectedClock() { Instant fixed=Instant.parse("2026-08-12T10:15:30Z"); BankingAccountService s=new BankingAccountService(new InMemoryAccountRepository(),new InMemoryTransactionRepository(),Clock.fixed(fixed,ZoneOffset.UTC)); s.createAccount("A",new BigDecimal("10")); s.deposit("A",new BigDecimal("5")); Assertions.assertEquals(fixed,s.getTransactions("A").get(0).timestamp()); }
}
