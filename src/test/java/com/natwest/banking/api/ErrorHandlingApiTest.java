package com.natwest.banking.api;
import com.natwest.banking.Assertions;
import com.natwest.banking.Test;
import com.natwest.banking.repository.*;
import com.natwest.banking.service.BankingAccountService;
import java.net.URI;
import java.net.http.*;
public final class ErrorHandlingApiTest {
 @Test public void unknownAccountReturnsNotFound() throws Exception { BankingHttpServer s=server();s.start();try{HttpResponse<String> r=req(s,"GET","/accounts/missing/balance",null);Assertions.assertEquals(404,r.statusCode());Assertions.assertTrue(r.body().contains("Account not found"));}finally{s.stop();} }
 @Test public void overdraftReturnsConflict() throws Exception { BankingAccountService svc=new BankingAccountService(new InMemoryAccountRepository(),new InMemoryTransactionRepository());BankingHttpServer s=new BankingHttpServer(svc,0);s.start();try{req(s,"POST","/accounts","{\"id\":\"A\",\"openingBalance\":\"10\"}");HttpResponse<String> r=req(s,"POST","/accounts/A/withdraw","{\"amount\":\"11\"}");Assertions.assertEquals(409,r.statusCode());}finally{s.stop();} }
 private BankingHttpServer server(){return new BankingHttpServer(new BankingAccountService(new InMemoryAccountRepository(),new InMemoryTransactionRepository()),0);}
 private HttpResponse<String> req(BankingHttpServer s,String m,String p,String body)throws Exception{HttpRequest.Builder b=HttpRequest.newBuilder(URI.create("http://localhost:"+s.port()+p)).header("Content-Type","application/json");if("POST".equals(m))b.POST(HttpRequest.BodyPublishers.ofString(body));else b.GET();return HttpClient.newHttpClient().send(b.build(),HttpResponse.BodyHandlers.ofString());}
}
