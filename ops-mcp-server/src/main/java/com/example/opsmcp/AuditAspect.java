package com.example.opsmcp;
import java.util.Arrays;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect @Component
public class AuditAspect {
  private static final org.slf4j.Logger LOG = LoggerFactory.getLogger("mcp.audit");
  @Around("@annotation(org.springframework.ai.mcp.annotation.McpTool)")
  public Object audit(ProceedingJoinPoint pjp) throws Throwable {
    long t = System.currentTimeMillis(); String status = "SUCCESS";
    try { return pjp.proceed(); } catch (Throwable e) { status = "ERROR"; throw e; }
    finally {
      var p = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
      LOG.info("{\"event\":\"mcp_tool_call\",\"principal\":\"{}\",\"tool\":\"{}\",\"args\":\"{}\",\"status\":\"{}\",\"durationMs\":{}}",
          p == null ? "anonymous" : p.getName(), pjp.getSignature().getName(), Arrays.toString(pjp.getArgs()), status, System.currentTimeMillis() - t);
    }
  }
}
