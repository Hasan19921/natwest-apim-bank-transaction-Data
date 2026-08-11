package com.natwest.banking;

import com.natwest.banking.api.BankingHttpServer;
import com.natwest.banking.repository.InMemoryAccountRepository;
import com.natwest.banking.repository.InMemoryTransactionRepository;
import com.natwest.banking.service.BankingAccountService;

public final class Main {
    private Main() { }
    public static void main(String[] args) throws Exception {
        int port = args.length == 0 ? 8080 : Integer.parseInt(args[0]);
        BankingHttpServer server = new BankingHttpServer(
                new BankingAccountService(new InMemoryAccountRepository(), new InMemoryTransactionRepository()), port);
        server.start();
        System.out.println("Banking Transaction Processor listening on port " + server.port());
    }
}
