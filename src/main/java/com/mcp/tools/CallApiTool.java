package com.mcp.tools;

import com.mcp.util.JsonSchemaValidatorUtil;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.http.MediaType;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class CallApiTool implements Tool {
  private final WebClient client = WebClient.builder().build();

  @Override
  public String getName() {
    return "call_api";
  }

  @Override
  public String getDescription() {
    return "Make HTTP calls to external APIs";
  }

  @Override
  public String getInputSchemaResource() {
    return "/schemas/call_api_input.json";
  }

  @Override
  public long getTimeoutMillis() {
    return 15_000L;
  }

  @Override
  public CompletableFuture<ToolResult> handle(Object input) {
    return CompletableFuture.supplyAsync(() -> {
      JsonSchemaValidatorUtil.validate(getInputSchemaResource(), input);
      Map<String, String> m = (Map<String, String>) input;
      String method = ((String) m.getOrDefault("method", "GET")).toUpperCase();
      String url = (String) m.get("url");
      Object body = m.get("body");

      Object headersObj = m.get("headers");
      Map<String, String> headers = (headersObj instanceof Map) ? (Map<String, String>) headersObj : null;

      Mono<Map> mono = client.method(org.springframework.http.HttpMethod.valueOf(method))
          .uri(url)
          .headers(httpHeaders -> {
            if (headers != null) {
              headers.forEach(httpHeaders::add);
            }
          })
          .accept(MediaType.APPLICATION_JSON)
          .retrieve()
          .bodyToMono(Map.class);

      Map resp = mono.block(); // small demo - blocking is OK inside supplyAsync
      return new ToolResult(Map.of("status", 200, "data", resp));
    });
  }
}
