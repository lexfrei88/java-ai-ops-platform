package com.example.opsmcp;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"ops.mcp.api-token=t0ken", "spring.ai.mcp.server.protocol=STREAMABLE"}) @AutoConfigureMockMvc
class AuthTest {
  @Autowired MockMvc mvc;
  @Test void unauthenticatedMcpIs401() throws Exception { mvc.perform(post("/mcp").content("{}")).andExpect(status().isUnauthorized()); }
  @Test void wrongTokenIs401() throws Exception { mvc.perform(post("/mcp").header("Authorization", "Bearer nope").content("{}")).andExpect(status().isUnauthorized()); }
}
