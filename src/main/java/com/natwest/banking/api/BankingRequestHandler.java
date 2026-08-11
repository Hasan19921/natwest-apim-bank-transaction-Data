package com.natwest.banking.api;

import com.natwest.banking.domain.AccountSnapshot;
import com.natwest.banking.domain.Transaction;
import com.natwest.banking.service.AccountNotFoundException;
import com.natwest.banking.service.AccountAlreadyExistsException;
import com.natwest.banking.service.InsufficientFundsException;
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
            if ("POST".equals(exchange.getRequestMethod()) && path.matches("/accounts/[^/]+/(deposit|withdraw)")) { changeBalance(exchange, path); return; }
            if ("GET".equals(exchange.getRequestMethod()) && path.matches("/accounts/[^/]+/transactions")) { getTransactions(exchange); return; }
            if ("POST".equals(exchange.getRequestMethod()) && "/transfers".equals(path)) { transfer(exchange); return; }
            send(exchange, 404, "{\"error\":\"Not found\"}");
        } catch (AccountNotFoundException error) {
            send(exchange, 404, errorJson(error.getMessage()));
        } catch (InsufficientFundsException | AccountAlreadyExistsException error) {
            send(exchange, 409, errorJson(error.getMessage()));
        } catch (RuntimeException error) {
            send(exchange, 400, errorJson(error.getMessage()));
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

    private void changeBalance(HttpExchange exchange, String path) throws IOException {
        String[] parts = path.split("/");
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        java.math.BigDecimal amount = amount(body);
        AccountSnapshot result = path.endsWith("/deposit") ? service.deposit(parts[2], amount) : service.withdraw(parts[2], amount);
        send(exchange, 200, "{\"id\":\"" + escape(result.id()) + "\",\"balance\":\"" + result.balance().toPlainString() + "\"}");
    }

    private void getTransactions(HttpExchange exchange) throws IOException {
        String[] parts = exchange.getRequestURI().getPath().split("/");
        var entries = service.getTransactions(parts[2]);
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < entries.size(); i++) {
            Transaction t = entries.get(i);
            if (i > 0) json.append(',');
            json.append("{\"id\":\"").append(escape(t.id())).append("\",\"type\":\"").append(t.type()).append("\",\"amount\":\"").append(t.amount().toPlainString()).append("\",\"relatedAccountId\":").append(t.relatedAccountId() == null ? "null" : "\"" + escape(t.relatedAccountId()) + "\"").append(",\"timestamp\":\"").append(t.timestamp()).append("\"}");
        }
        json.append(']');
        send(exchange, 200, json.toString());
    }

    private void transfer(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8).replaceAll("\\s+", "");
        String from = field(body, "fromId");
        String to = field(body, "toId");
        java.math.BigDecimal amount = amount(body);
        service.transfer(from, to, amount);
        send(exchange, 200, "{\"status\":\"TRANSFERRED\"}");
    }

    private java.math.BigDecimal amount(String body) { return new java.math.BigDecimal(field(body, "amount")); }
    private String field(String body, String name) {
        Pattern p = Pattern.compile("\\\"" + Pattern.quote(name) + "\\\"\\s*:\s*\\\"?([^,}\\\"]+)\\\"?");
        Matcher m = p.matcher(body);
        if (!m.find()) throw new IllegalArgumentException("Missing field: " + name);
        return m.group(1);
    }
    private String errorJson(String message) { return "{\"error\":\"" + escape(message) + "\"}"; }

    private void send(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (var out = exchange.getResponseBody()) { out.write(bytes); }
    }
    private String escape(String value) { return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\""); }
}
