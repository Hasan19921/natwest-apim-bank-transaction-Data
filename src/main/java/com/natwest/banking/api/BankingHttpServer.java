package com.natwest.banking.api;

import com.natwest.banking.service.AccountService;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;

public final class BankingHttpServer {
    private final AccountService service;
    private final int requestedPort;
    private HttpServer server;

    public BankingHttpServer(AccountService service, int port) { this.service = service; this.requestedPort = port; }
    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", requestedPort), 0);
        server.createContext("/", new BankingRequestHandler(service));
        server.start();
    }
    public int port() { return server.getAddress().getPort(); }
    public void stop() { if (server != null) server.stop(0); }
}
