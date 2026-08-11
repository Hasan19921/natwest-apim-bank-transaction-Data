package com.natwest.banking.api;
import com.natwest.banking.Assertions;import com.natwest.banking.Test;import com.natwest.banking.repository.*;import com.natwest.banking.service.*;import java.net.URI;import java.net.http.*;
public final class InvalidAmountApiTest {
 @Test public void invalidAmountReturnsBadRequest() throws Exception{BankingHttpServer s=new BankingHttpServer(new BankingAccountService(new InMemoryAccountRepository(),new InMemoryTransactionRepository()),0);s.start();try{req(s,"POST","/accounts","{\"id\":\"A\",\"openingBalance\":\"10\"}");HttpResponse<String> r=req(s,"POST","/accounts/A/deposit","{\"amount\":\"0\"}");Assertions.assertEquals(400,r.statusCode());}finally{s.stop();}}
 private HttpResponse<String> req(BankingHttpServer s,String m,String p,String body)throws Exception{HttpRequest.Builder b=HttpRequest.newBuilder(URI.create("http://localhost:"+s.port()+p)).header("Content-Type","application/json");b.POST(HttpRequest.BodyPublishers.ofString(body));return HttpClient.newHttpClient().send(b.build(),HttpResponse.BodyHandlers.ofString());}
}
