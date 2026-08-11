package com.natwest.banking.api;
import com.natwest.banking.Assertions;import com.natwest.banking.Test;import com.natwest.banking.repository.*;import com.natwest.banking.service.*;import java.net.URI;import java.net.http.*;
public final class HistoryNotFoundApiTest {
 @Test public void missingAccountHistoryReturnsNotFound() throws Exception{BankingHttpServer s=new BankingHttpServer(new BankingAccountService(new InMemoryAccountRepository(),new InMemoryTransactionRepository()),0);s.start();try{HttpRequest q=HttpRequest.newBuilder(URI.create("http://localhost:"+s.port()+"/accounts/missing/transactions")).GET().build();HttpResponse<String> r=HttpClient.newHttpClient().send(q,HttpResponse.BodyHandlers.ofString());Assertions.assertEquals(404,r.statusCode());}finally{s.stop();}}
}
