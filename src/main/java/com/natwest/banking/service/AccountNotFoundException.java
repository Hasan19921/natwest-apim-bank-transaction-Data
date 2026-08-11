package com.natwest.banking.service;

public final class AccountNotFoundException extends BankingException {
    public AccountNotFoundException(String id) { super("Account not found: " + id); }
}
