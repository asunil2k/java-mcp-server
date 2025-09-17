package com.mcp.security;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class ApiKeyFilter implements Filter {
  private final String apiKey = System.getenv().getOrDefault("API_KEY","demo-key-123");

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
    HttpServletRequest req = (HttpServletRequest) request;
    String auth = req.getHeader("Authorization");
    if (auth == null || !auth.equals("Bearer " + apiKey)) {
      ((HttpServletResponse)response).setStatus(401);
      response.getWriter().write("{\"error\":\"invalid_api_key\"}");
      return;
    }
    chain.doFilter(request, response);
  }
}
