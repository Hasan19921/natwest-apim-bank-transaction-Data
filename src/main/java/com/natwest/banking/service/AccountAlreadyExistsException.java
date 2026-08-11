package com.natwest.banking.service;

public final class AccountAlreadyExistsException extends BankingException {
    public AccountAlreadyExistsException(String id) { super("Account already exists: " + id); }
}
