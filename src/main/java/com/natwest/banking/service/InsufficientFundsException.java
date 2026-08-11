package com.natwest.banking.service;
public final class InsufficientFundsException extends BankingException { public InsufficientFundsException(String id) { super("Insufficient funds for account: " + id); } }
