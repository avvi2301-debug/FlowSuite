package com.flowsuite;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class AuthIntegrationTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  @Test
  void registrationCreatesWorkspaceAndOwner() throws Exception {
    mockMvc
      .perform(
        post("/api/auth/register")
          .contentType(MediaType.APPLICATION_JSON)
          .content(
            """
            {
              "fullName": "Test Owner",
              "email": "owner-%s@example.com",
              "password": "Password123",
              "organizationName": "Test Org"
            }
            """.formatted(System.nanoTime())
          )
      )
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.success").value(true))
      .andExpect(jsonPath("$.data.token").isNotEmpty())
      .andExpect(jsonPath("$.data.organizationId").isNumber());
  }

  @Test
  void loginRejectsInvalidPassword() throws Exception {
    String suffix = Long.toString(System.nanoTime());
    String email = "login-" + suffix + "@example.com";

    mockMvc
      .perform(
        post("/api/auth/register")
          .contentType(MediaType.APPLICATION_JSON)
          .content(
            """
            {
              "fullName": "Login User",
              "email": "%s",
              "password": "Password123",
              "organizationName": "Login Org"
            }
            """.formatted(email)
          )
      )
      .andExpect(status().isOk());

    mockMvc
      .perform(
        post("/api/auth/login")
          .contentType(MediaType.APPLICATION_JSON)
          .content(
            """
            {
              "email": "%s",
              "password": "WrongPassword"
            }
            """.formatted(email)
          )
      )
      .andExpect(status().isBadRequest())
      .andExpect(jsonPath("$.success").value(false));
  }

  @Test
  void tenantCannotReadAnotherOrganizationsProject() throws Exception {
    String firstSuffix = Long.toString(System.nanoTime());
    String firstEmail = "tenant-a-" + firstSuffix + "@example.com";
    String firstToken = registerAndGetToken(firstEmail, "Tenant Org A");

    MvcResult projectResult = mockMvc
      .perform(
        post("/api/projects")
          .header("Authorization", "Bearer " + firstToken)
          .contentType(MediaType.APPLICATION_JSON)
          .content(
            """
            {
              "name": "Private Project",
              "description": "Tenant A only",
              "status": "Planning",
              "priority": "High",
              "progress": 10
            }
            """
          )
      )
      .andExpect(status().isOk())
      .andReturn();

    JsonNode project = objectMapper.readTree(
      projectResult.getResponse().getContentAsString()
    );
    long projectId = project.path("data").path("id").longValue();

    String secondEmail = "tenant-b-" + firstSuffix + "@example.com";
    String secondToken = registerAndGetToken(secondEmail, "Tenant Org B");

    mockMvc
      .perform(
        put("/api/projects/" + projectId)
          .header("Authorization", "Bearer " + secondToken)
          .contentType(MediaType.APPLICATION_JSON)
          .content(
            """
            {
              "name": "Unauthorized Update",
              "description": "Should be rejected",
              "status": "Planning",
              "priority": "Medium",
              "progress": 0
            }
            """
          )
      )
      .andExpect(status().isForbidden());
  }

  private String registerAndGetToken(
    String email,
    String organizationName
  ) throws Exception {
    MvcResult result = mockMvc
      .perform(
        post("/api/auth/register")
          .contentType(MediaType.APPLICATION_JSON)
          .content(
            """
            {
              "fullName": "Tenant User",
              "email": "%s",
              "password": "Password123",
              "organizationName": "%s"
            }
            """.formatted(email, organizationName)
          )
      )
      .andExpect(status().isOk())
      .andReturn();

    JsonNode response = objectMapper.readTree(
      result.getResponse().getContentAsString()
    );
    return response.path("data").path("token").asText();
  }
}
