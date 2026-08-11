package com.natwest.banking.domain;
import java.math.BigDecimal;
import java.time.Instant;
public record Transaction(String id, String accountId, TransactionType type, BigDecimal amount, String relatedAccountId, Instant timestamp) { }
