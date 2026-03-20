package com.javamastery.currency.controller;

import static com.javamastery.currency.model.UserRole.USER;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.javamastery.currency.dto.UserRoleUpdateDto;
import com.javamastery.currency.dto.UserSignUpDto;
import com.javamastery.currency.entity.UserEntity;
import com.javamastery.currency.repository.UserRepository;
import com.javamastery.currency.security.SecurityConfiguration;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.EmbeddedDatabaseConnection;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(properties = {
    "spring.liquibase.enabled=false",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
@AutoConfigureTestDatabase(connection = EmbeddedDatabaseConnection.H2)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@Testcontainers
@Import(SecurityConfiguration.class)
class UserControllerIntegrationTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private ObjectMapper objectMapper;


  @Test
  @WithMockUser
  void signup_shouldCallUserServiceAndReturn201() throws Exception {
    UserSignUpDto dto = new UserSignUpDto("john", "password123");
    String json = objectMapper.writeValueAsString(dto);

    mockMvc.perform(post("/api/v1/auth")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
        .andExpect(status().isCreated());
  }

  @Test
  @WithMockUser(username = "admin", roles = {"ADMIN"})
  void updateUserRole_shouldCallServiceAndReturn200_whenUserIsAdmin() throws Exception {

    UserRoleUpdateDto userRoleUpdateDto = UserRoleUpdateDto.builder()
        .username("john")
        .role(USER)
        .build();

    String json = objectMapper.writeValueAsString(userRoleUpdateDto);

    UserEntity user = UserEntity.builder()
        .username("john")
        .password("password123")
        .role(USER)
        .createdAt(LocalDateTime.now())
        .build();

    userRepository.save(user);

    mockMvc.perform(put("/api/v1/auth")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
        .andExpect(status().isOk());
  }

  @Test
  @WithMockUser(username = "user", roles = {"USER"})
  void updateUserRole_shouldReturn403_whenUserIsNotAdmin() throws Exception {
    UserRoleUpdateDto userRoleUpdateDto = UserRoleUpdateDto.builder()
        .username("john")
        .role(USER)
        .build();

    String json = objectMapper.writeValueAsString(userRoleUpdateDto);
    mockMvc.perform(put("/api/v1/auth")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
        .andExpect(status().isForbidden());
  }

  @Test
  void updateUserRole_shouldReturn401_whenNoUserAuthenticated() throws Exception {
    UserRoleUpdateDto userRoleUpdateDto = UserRoleUpdateDto.builder()
        .username("john")
        .role(USER)
        .build();

    String json = objectMapper.writeValueAsString(userRoleUpdateDto);
    mockMvc.perform(put("/api/v1/auth")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
        .andExpect(status().isUnauthorized());
  }

  @Test
  @WithMockUser(username = "admin", roles = {"ADMIN"})
  void deleteUser_shouldCallUserServiceAndReturn204() throws Exception {

    UserEntity user = UserEntity.builder()
        .username("john")
        .password("password123")
        .role(USER)
        .createdAt(LocalDateTime.now())
        .build();

    userRepository.save(user);
    mockMvc.perform(delete("/api/v1/auth")
            .param("username", "john"))
        .andExpect(status().isNoContent());
  }

  @Test
  @WithMockUser(username = "admin", roles = {"ADMIN"})
  void deleteUser_shouldCallUserServiceAndReturn404() throws Exception {
    mockMvc.perform(delete("/api/v1/auth")
            .contentType(MediaType.APPLICATION_JSON)
            .param("username", "john"))
        .andExpect(status().isNotFound());

  }

  @Test
  @WithMockUser(username = "user", roles = {"USER"})
  void deleteUser_shouldReturn401_whenNoUserAuthenticated() throws Exception {
    mockMvc.perform(delete("/api/v1/auth")
            .contentType(MediaType.APPLICATION_JSON)
            .param("username", "john"))
        .andExpect(status().isForbidden());
  }
}
