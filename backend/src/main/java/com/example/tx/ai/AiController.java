package com.example.tx.ai;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import java.util.Map;
@RestController @RequestMapping("/api/ai") @CrossOrigin(origins="http://localhost:4200")
public class AiController {
 @Value("${app.ai.enabled:false}") private boolean enabled;
 @Value("${app.ai.ollama-url:http://localhost:11434}") private String url;
 @Value("${app.ai.ollama-model:llama3.2}") private String model;
 public record AnalyzeRequest(String context){} public record AnalyzeResponse(String source,String analysis){}
 @PostMapping("/analyze") public AnalyzeResponse analyze(@RequestBody AnalyzeRequest req){
  String context=req.context()==null?"":req.context();
  String prompt="Act as an enterprise transaction operations analyst. Summarize risks, controls and SDET scenarios. Do not claim real transactions were processed. Context: "+context;
  if(enabled)try{
   var response=RestClient.builder().baseUrl(url).build().post().uri("/api/generate").contentType(MediaType.APPLICATION_JSON)
    .body(Map.of("model",model,"prompt",prompt,"stream",false)).retrieve().body(Map.class);
   if(response!=null&&response.get("response")!=null)return new AnalyzeResponse("local Ollama ("+model+")",response.get("response").toString());
  }catch(Exception ignored){}
  return new AnalyzeResponse("local rule-based fallback","Risks: duplicate delivery, out-of-order arrival, partial failure and retry storms. Controls: requestId idempotency, unique accountId+sequence, durable intake before processing, ordered account processing, bounded retries, dead-letter handling and reconciliation. SDET scenarios: duplicate request ID, same account/sequence collision, sequence 2 before 1, restart with pending work, retry after failure, invalid amount and concurrent duplicate submissions. Guidance only; no live transaction was inspected.");
 }
}