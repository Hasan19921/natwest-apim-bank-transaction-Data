package com.natwest.banking;
import com.natwest.banking.api.*;
import com.natwest.banking.service.*;
import java.util.List;
public final class AllTests {
    public static void main(String[] args) throws Exception {
        TestRunner.run(List.of(
                AccountServiceCreateTest.class, AccountServiceBalanceTest.class,
                DepositTest.class, WithdrawalTest.class, TransferTest.class,
                TransactionHistoryTest.class, TimestampTest.class, ValidationTest.class,
                ConcurrencyTest.class, TransferConcurrencyTest.class, TransferTimestampTest.class, RepositoryTest.class,
                AccountApiTest.class, TransactionApiTest.class, TransferApiTest.class,
                ErrorHandlingApiTest.class, HttpContractTest.class, InvalidAmountApiTest.class, HistoryNotFoundApiTest.class));
    }
}
