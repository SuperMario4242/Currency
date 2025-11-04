package com.javamastery.currency.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.javamastery.currency.dto.UserRoleUpdateDto;
import com.javamastery.currency.dto.UserSignUpDto;
import com.javamastery.currency.security.SecurityConfiguration;
import com.javamastery.currency.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static com.javamastery.currency.model.UserRole.USER;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import(SecurityConfiguration.class)
class UserControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private UserService userService;

  @Autowired
  private ObjectMapper objectMapper;

  @Test
  @WithMockUser
  void signup_shouldCallUserServiceAndReturn201() throws Exception {
    UserSignUpDto dto = new UserSignUpDto("john", "password123");
    String json = objectMapper.writeValueAsString(dto);

    when(userService.signup(dto)).thenReturn(true);

    mockMvc.perform(post("/api/v1/auth")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
        .andExpect(status().isCreated());

    verify(userService).signup(dto);
  }

  @Test
  @WithMockUser(username = "admin", roles = {"ADMIN"})
  void updateUserRole_shouldCallServiceAndReturn200_whenUserIsAdmin() throws Exception {

    UserRoleUpdateDto userRoleUpdateDto = UserRoleUpdateDto.builder()
        .username("john")
        .role(USER)
        .build();

    String json = objectMapper.writeValueAsString(userRoleUpdateDto);

    doNothing().when(userService).updateUserRole(userRoleUpdateDto);

    mockMvc.perform(put("/api/v1/auth")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
        .andExpect(status().isOk());

    verify(userService).updateUserRole(userRoleUpdateDto);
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
    when(userService.deleteUser("john")).thenReturn(true);
    mockMvc.perform(delete("/api/v1/auth")
        .param("username", "john"))
        .andExpect(status().isNoContent());
  }

  @Test
  @WithMockUser(username = "admin", roles = {"ADMIN"})
  void deleteUser_shouldCallUserServiceAndReturn404() throws Exception {
    doThrow(new UsernameNotFoundException("User not found"))
        .when(userService).deleteUser("john");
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
