package com.natwest.banking.service;

public final class InvalidAmountException extends BankingException {
    public InvalidAmountException() { super("Amount must be greater than zero"); }
}
