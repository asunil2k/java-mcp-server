package com.mcp.tools;

import com.mcp.util.JsonSchemaValidatorUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.util.*;
import java.util.concurrent.CompletableFuture;

public class DbQueryTool implements Tool {

  private final JdbcTemplate jdbc;
  private final ObjectMapper mapper = new ObjectMapper();

  public DbQueryTool() {
    // datasource from env - Postgres example
    DriverManagerDataSource ds = new DriverManagerDataSource();
    ds.setDriverClassName(System.getenv().getOrDefault("DB_DRIVER", "org.postgresql.Driver"));
    ds.setUrl(System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/mcp_demo"));
    ds.setUsername(System.getenv().getOrDefault("DB_USER", "postgres"));
    ds.setPassword(System.getenv().getOrDefault("DB_PASS", "password"));
    
    this.jdbc = new JdbcTemplate(ds);
  }

  @Override
  public String getName() {
    return "db_query";
  }

  @Override
  public String getDescription() {
    return "Run SQL query against configured DB and return rows";
  }

  @Override
  public String getInputSchemaResource() {
    return "/schemas/db_query_input.json";
  }

  @Override
  public long getTimeoutMillis() {
    return 10_000L;
  }

  @Override
  public CompletableFuture<ToolResult> handle(Object input) {
    return CompletableFuture.supplyAsync(() -> {
      // Validate with JSON Schema util
      JsonSchemaValidatorUtil.validate(getInputSchemaResource(), input);

      // Map<?,?> map = (Map<?,?>) input;
      // String sql = (String) map.get("sql");
      // List<?> params = (List<?>) map.getOrDefault("params",
      // Collections.emptyList());

      Map<String, Object> map = (Map<String, Object>) input;
      String sql = (String) map.get("sql");
      List<?> params = (List<?>) map.getOrDefault("params", Collections.emptyList());

      // Execute
      List<Map<String, Object>> rows = jdbc.queryForList(sql, params.toArray());
      return new ToolResult(Map.of("rows", rows));
    });
  }
}
