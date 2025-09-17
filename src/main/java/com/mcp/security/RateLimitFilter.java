package com.mcp.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;

public class RateLimitFilter implements Filter {
  private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

  private Bucket createBucket() {
    Refill refill = Refill.greedy(10, Duration.ofMinutes(1)); // 10 requests / minute
    Bandwidth limit = Bandwidth.classic(10, refill);
    return Bucket.builder().addLimit(limit).build();
  }

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    HttpServletRequest req = (HttpServletRequest) request;
    String key = req.getHeader("Authorization");
    if (key == null)
      key = req.getRemoteAddr();
    Bucket bucket = buckets.computeIfAbsent(key, k -> createBucket());
    if (bucket.tryConsume(1)) {
      chain.doFilter(request, response);
    } else {
      ((HttpServletResponse) response).setStatus(429);
      response.getWriter().write("{\"error\":\"rate_limited\"}");
    }
  }
}
