package com.natwest.banking.service;

import com.natwest.banking.domain.AccountSnapshot;
import java.math.BigDecimal;

public interface AccountService {
    AccountSnapshot createAccount(String id, BigDecimal openingBalance);
    AccountSnapshot getBalance(String id);
}
