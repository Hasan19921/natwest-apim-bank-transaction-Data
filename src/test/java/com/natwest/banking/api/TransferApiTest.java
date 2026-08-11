package com.natwest.banking.api;
import com.natwest.banking.Assertions;
import com.natwest.banking.Test;
import com.natwest.banking.repository.*;
import com.natwest.banking.service.BankingAccountService;
import java.net.URI;
import java.net.http.*;
public final class TransferApiTest {
 @Test public void transferEndpointMovesMoney() throws Exception { BankingAccountService svc=new BankingAccountService(new InMemoryAccountRepository(),new InMemoryTransactionRepository()); BankingHttpServer s=new BankingHttpServer(svc,0); s.start(); try { req(s,"POST","/accounts","{\"id\":\"A\",\"openingBalance\":\"100\"}"); req(s,"POST","/accounts","{\"id\":\"B\",\"openingBalance\":\"20\"}"); HttpResponse<String> r=req(s,"POST","/transfers","{\"fromId\":\"A\",\"toId\":\"B\",\"amount\":\"30\"}"); Assertions.assertEquals(200,r.statusCode()); Assertions.assertTrue(req(s,"GET","/accounts/A/balance",null).body().contains("70")); Assertions.assertTrue(req(s,"GET","/accounts/B/balance",null).body().contains("50")); } finally{s.stop();} }
 private HttpResponse<String> req(BankingHttpServer s,String m,String p,String body)throws Exception{HttpRequest.Builder b=HttpRequest.newBuilder(URI.create("http://localhost:"+s.port()+p)).header("Content-Type","application/json");if("POST".equals(m))b.POST(HttpRequest.BodyPublishers.ofString(body));else b.GET();return HttpClient.newHttpClient().send(b.build(),HttpResponse.BodyHandlers.ofString());}
}
