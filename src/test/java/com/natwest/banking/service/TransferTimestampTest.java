package com.natwest.banking.service;
import com.natwest.banking.Assertions;
import com.natwest.banking.Test;
import com.natwest.banking.repository.*;
import java.math.BigDecimal;import java.time.*;
public final class TransferTimestampTest {
 @Test public void transferLedgerEntriesShareTransactionIdAndTimestamp(){Instant fixed=Instant.parse("2026-08-12T11:00:00Z");BankingAccountService s=new BankingAccountService(new InMemoryAccountRepository(),new InMemoryTransactionRepository(),Clock.fixed(fixed,ZoneOffset.UTC));s.createAccount("A",new BigDecimal("10"));s.createAccount("B",BigDecimal.ZERO);s.transfer("A","B",new BigDecimal("3"));var out=s.getTransactions("A").get(0);var in=s.getTransactions("B").get(0);Assertions.assertEquals(out.id(),in.id());Assertions.assertEquals(out.timestamp(),in.timestamp());Assertions.assertEquals(fixed,out.timestamp());}
}
