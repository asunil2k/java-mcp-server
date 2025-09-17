package com.mcp.controller;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.mcp.tools.Tool;
import com.mcp.tools.ToolRegistry;
import com.mcp.tools.ToolResult;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class RpcController {
  @Autowired ToolRegistry registry;

  // Simple listing endpoint
  @GetMapping("/tools")
  public ResponseEntity<?> listTools() {
    return ResponseEntity.ok(registry.listMetas());
  }

  // Main RPC endpoint
  @PostMapping("/rpc")
  public ResponseEntity<?> callTool(@RequestBody Map<String, Object> body, HttpServletRequest req) {
    String toolName = (String) body.get("tool");
    Object input = body.get("input");
    String requestId = (String) body.getOrDefault("request_id", java.util.UUID.randomUUID().toString());

    Tool tool = registry.getTool(toolName);
    if (tool == null) {
      return ResponseEntity.status(404).body(Map.of("ok", false, "error", Map.of("code","TOOL_NOT_FOUND","message","Tool not registered"), "request_id", requestId));
    }

    // Run tool asynchronously with timeout
    CompletableFuture<ToolResult> future = tool.handle(input);
    try {
      ToolResult result = future.get(tool.getTimeoutMillis(), TimeUnit.MILLISECONDS);
      return ResponseEntity.ok(Map.of("ok", true, "tool", toolName, "result", result.getResult(), "request_id", requestId));
    } catch (TimeoutException te) {
      future.cancel(true);
      return ResponseEntity.status(504).body(Map.of("ok", false, "error", Map.of("code","TIMEOUT","message","Tool execution timed out"), "request_id", requestId));
    } catch (Exception e) {
      return ResponseEntity.status(500).body(Map.of("ok", false, "error", Map.of("code","EXECUTION_ERROR","message", e.getMessage()), "request_id", requestId));
    }
  }
}
