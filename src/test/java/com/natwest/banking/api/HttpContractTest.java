package com.natwest.banking.api;
import com.natwest.banking.Assertions;
import com.natwest.banking.Test;
import com.natwest.banking.repository.*;
import com.natwest.banking.service.BankingAccountService;
import java.net.URI;
import java.net.http.*;
public final class HttpContractTest {
 @Test public void responsesAreJson() throws Exception { BankingHttpServer s=new BankingHttpServer(new BankingAccountService(new InMemoryAccountRepository(),new InMemoryTransactionRepository()),0);s.start();try{HttpResponse<String> r=req(s,"POST","/accounts","{\"id\":\"A\",\"openingBalance\":\"1\"}");Assertions.assertEquals("application/json",r.headers().firstValue("Content-Type").orElse(""));}finally{s.stop();} }
 @Test public void duplicateAccountIsConflict() throws Exception { BankingHttpServer s=new BankingHttpServer(new BankingAccountService(new InMemoryAccountRepository(),new InMemoryTransactionRepository()),0);s.start();try{req(s,"POST","/accounts","{\"id\":\"A\",\"openingBalance\":\"1\"}");HttpResponse<String> r=req(s,"POST","/accounts","{\"id\":\"A\",\"openingBalance\":\"1\"}");Assertions.assertEquals(409,r.statusCode());}finally{s.stop();} }
 private HttpResponse<String> req(BankingHttpServer s,String m,String p,String body)throws Exception{HttpRequest.Builder b=HttpRequest.newBuilder(URI.create("http://localhost:"+s.port()+p)).header("Content-Type","application/json");if("POST".equals(m))b.POST(HttpRequest.BodyPublishers.ofString(body));else b.GET();return HttpClient.newHttpClient().send(b.build(),HttpResponse.BodyHandlers.ofString());}
}
