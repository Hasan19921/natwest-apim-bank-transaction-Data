package com.natwest.banking.api;
import com.natwest.banking.Assertions;
import com.natwest.banking.Test;
import com.natwest.banking.repository.InMemoryAccountRepository;
import com.natwest.banking.repository.InMemoryTransactionRepository;
import com.natwest.banking.service.BankingAccountService;
import java.net.URI;
import java.net.http.*;
public final class TransactionApiTest {
 @Test public void depositWithdrawalAndHistoryAreExposed() throws Exception { BankingAccountService svc=new BankingAccountService(new InMemoryAccountRepository(),new InMemoryTransactionRepository()); BankingHttpServer server=new BankingHttpServer(svc,0); server.start(); try { request(server,"POST","/accounts","{\"id\":\"A\",\"openingBalance\":\"100\"}"); HttpResponse<String> deposit=request(server,"POST","/accounts/A/deposit","{\"amount\":\"25\"}"); Assertions.assertEquals(200,deposit.statusCode()); HttpResponse<String> withdrawal=request(server,"POST","/accounts/A/withdraw","{\"amount\":\"10\"}"); Assertions.assertEquals(200,withdrawal.statusCode()); HttpResponse<String> history=request(server,"GET","/accounts/A/transactions",null); Assertions.assertEquals(200,history.statusCode()); Assertions.assertTrue(history.body().contains("DEPOSIT")); Assertions.assertTrue(history.body().contains("WITHDRAWAL")); } finally { server.stop(); } }
 private HttpResponse<String> request(BankingHttpServer s,String method,String path,String body)throws Exception { HttpRequest.Builder b=HttpRequest.newBuilder(URI.create("http://localhost:"+s.port()+path)).header("Content-Type","application/json"); if("POST".equals(method))b.POST(HttpRequest.BodyPublishers.ofString(body));else b.GET();return HttpClient.newHttpClient().send(b.build(),HttpResponse.BodyHandlers.ofString()); }
}
