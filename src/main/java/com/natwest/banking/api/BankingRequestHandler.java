package com.natwest.banking.api;

import com.natwest.banking.domain.AccountSnapshot;
import com.natwest.banking.service.AccountService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class BankingRequestHandler implements HttpHandler {
    private static final Pattern ACCOUNT_CREATE = Pattern.compile("\\{\\\"id\\\":\\\"([^\\\"]+)\\\",\\\"openingBalance\\\":\\\"?([0-9.]+)\\\"?\\}");
    private final AccountService service;
    BankingRequestHandler(AccountService service) { this.service = service; }

    @Override public void handle(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            if ("POST".equals(exchange.getRequestMethod()) && "/accounts".equals(path)) { createAccount(exchange); return; }
            if ("GET".equals(exchange.getRequestMethod()) && path.matches("/accounts/[^/]+/balance")) { getBalance(exchange); return; }
            send(exchange, 404, "{\"error\":\"Not found\"}");
        } catch (RuntimeException error) {
            send(exchange, 400, "{\"error\":\"" + escape(error.getMessage()) + "\"}");
        }
    }

    private void createAccount(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Matcher matcher = ACCOUNT_CREATE.matcher(body.replaceAll("\\s+", ""));
        if (!matcher.matches()) throw new IllegalArgumentException("Invalid account request");
        AccountSnapshot result = service.createAccount(matcher.group(1), new java.math.BigDecimal(matcher.group(2)));
        send(exchange, 201, "{\"id\":\"" + escape(result.id()) + "\",\"balance\":\"" + result.balance().toPlainString() + "\"}");
    }

    private void getBalance(HttpExchange exchange) throws IOException {
        String[] parts = exchange.getRequestURI().getPath().split("/");
        AccountSnapshot result = service.getBalance(parts[2]);
        send(exchange, 200, "{\"id\":\"" + escape(result.id()) + "\",\"balance\":\"" + result.balance().toPlainString() + "\"}");
    }

    private void send(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (var out = exchange.getResponseBody()) { out.write(bytes); }
    }
    private String escape(String value) { return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\""); }
}
