package com.mcp.tools;

import java.util.concurrent.CompletableFuture;

public interface Tool {
  String getName();

  String getDescription();

  String getInputSchemaResource(); // classpath resource path to json schema

  long getTimeoutMillis(); // default timeout

  CompletableFuture<ToolResult> handle(Object input);
}
