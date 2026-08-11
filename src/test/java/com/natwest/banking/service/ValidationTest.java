package com.natwest.banking.service;
import com.natwest.banking.Assertions;
import com.natwest.banking.Test;
import com.natwest.banking.repository.InMemoryAccountRepository;
import com.natwest.banking.repository.InMemoryTransactionRepository;
import java.math.BigDecimal;
public final class ValidationTest {
 @Test public void duplicateAccountIdsAreRejected(){BankingAccountService s=service();s.createAccount("A",BigDecimal.ZERO);Assertions.assertThrows(AccountAlreadyExistsException.class,()->s.createAccount("A",BigDecimal.ZERO));}
 @Test public void blankAccountIdsAreRejected(){Assertions.assertThrows(IllegalArgumentException.class,()->service().createAccount(" ",BigDecimal.ZERO));}
 @Test public void negativeDepositIsRejected(){BankingAccountService s=service();s.createAccount("A",BigDecimal.ZERO);Assertions.assertThrows(InvalidAmountException.class,()->s.deposit("A",new BigDecimal("-1")));}
 @Test public void zeroWithdrawalIsRejected(){BankingAccountService s=service();s.createAccount("A",BigDecimal.ONE);Assertions.assertThrows(InvalidAmountException.class,()->s.withdraw("A",BigDecimal.ZERO));}
 private BankingAccountService service(){return new BankingAccountService(new InMemoryAccountRepository(),new InMemoryTransactionRepository());}
}
