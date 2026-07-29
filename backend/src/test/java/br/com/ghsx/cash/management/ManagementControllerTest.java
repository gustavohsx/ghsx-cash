package br.com.ghsx.cash.management;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ManagementControllerTest {
  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Test
  void createsAndListsPeopleAccountsAndCategories() throws Exception {
    String token = registerAndToken("api-owner@example.com");

    String personBody = mockMvc.perform(post("/people")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"name":"Eu","relation":"OWNER"}
                """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Eu"))
        .andReturn().getResponse().getContentAsString();

    String personId = objectMapper.readTree(personBody).get("id").asText();

    mockMvc.perform(post("/accounts")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"personId":"%s","name":"Conta Corrente","type":"CHECKING","institution":"Banco","initialBalance":1000.00}
                """.formatted(personId)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Conta Corrente"));

    mockMvc.perform(post("/categories")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"name":"Mercado","type":"EXPENSE"}
                """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Mercado"));

    mockMvc.perform(get("/people").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].name").value("Eu"));
    mockMvc.perform(get("/accounts").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].name").value("Conta Corrente"));
    mockMvc.perform(get("/categories?type=EXPENSE").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].name").value("Mercado"));
  }

  private String registerAndToken(String email) throws Exception {
    String response = mockMvc.perform(post("/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"email":"%s","password":"StrongPass123!"}
                """.formatted(email)))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString();

    JsonNode json = objectMapper.readTree(response);
    return json.get("accessToken").asText();
  }
}
