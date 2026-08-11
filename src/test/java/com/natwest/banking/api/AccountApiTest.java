package com.natwest.banking.api;
import com.natwest.banking.Assertions;
import com.natwest.banking.Test;
import com.natwest.banking.repository.InMemoryAccountRepository;
import com.natwest.banking.repository.InMemoryTransactionRepository;
import com.natwest.banking.service.BankingAccountService;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
public final class AccountApiTest {
 @Test public void createsAccountAndReturnsBalance() throws Exception { BankingHttpServer server=new BankingHttpServer(new BankingAccountService(new InMemoryAccountRepository(),new InMemoryTransactionRepository()),0); server.start(); try { HttpResponse<String> created=send(server,"POST","/accounts","{\"id\":\"A-1\",\"openingBalance\":\"100.00\"}"); Assertions.assertEquals(201,created.statusCode()); HttpResponse<String> balance=send(server,"GET","/accounts/A-1/balance",null); Assertions.assertEquals(200,balance.statusCode()); Assertions.assertTrue(balance.body().contains("100.00")); } finally { server.stop(); } }
 private HttpResponse<String> send(BankingHttpServer s,String method,String path,String body)throws Exception { HttpRequest.Builder b=HttpRequest.newBuilder(URI.create("http://localhost:"+s.port()+path)).header("Content-Type","application/json"); if("POST".equals(method)) b.POST(HttpRequest.BodyPublishers.ofString(body)); else b.GET(); return HttpClient.newHttpClient().send(b.build(),HttpResponse.BodyHandlers.ofString()); }
}
