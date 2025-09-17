package com.mcp.tools;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class ToolRegistry {
  private final Map<String, Tool> tools = new LinkedHashMap<>();

  @PostConstruct
  public void init() {
    // Register provided tools
    register(new DbQueryTool());
    register(new CallApiTool());
  }

  public void register(Tool t) {
    tools.put(t.getName(), t);
  }

  public Tool getTool(String name) {
    return tools.get(name);
  }

  public List<Map<String, Object>> listMetas() {
    List<Map<String, Object>> out = new ArrayList<>();
    for (Tool t : tools.values()) {
      out.add(
          Map.of("name", t.getName(), "description", t.getDescription(), "inputSchema", t.getInputSchemaResource()));
    }
    return out;
  }
}
