package com.javamastery.currency.service;

import static com.javamastery.currency.model.UserRole.ADMIN;
import static com.javamastery.currency.model.UserRole.USER;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.javamastery.currency.dto.CustomUserDetails;
import com.javamastery.currency.dto.UserRoleUpdateDto;
import com.javamastery.currency.dto.UserSignUpDto;
import com.javamastery.currency.entity.UserEntity;
import com.javamastery.currency.exception.UserAlreadyExistException;
import com.javamastery.currency.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

  @Mock
  private UserRepository userRepository;

  @Mock
  private PasswordEncoder passwordEncoder;

  @InjectMocks
  private UserService userService;

  @Test
  void loadUserByUsername_shouldReturnUserDetails_whenUserExists() {

    UserEntity user = UserEntity.builder()
        .username("john")
        .password("encodedPass")
        .role(USER)
        .build();

    when(userRepository.findByUsername("john")).thenReturn(Optional.of(user));

    CustomUserDetails result = (CustomUserDetails) userService.loadUserByUsername("john");

    assertThat(result.getUsername()).isEqualTo("john");
    assertThat(result.getPassword()).isEqualTo("encodedPass");
    verify(userRepository).findByUsername("john");
  }

  @Test
  void loadUserByUsername_shouldThrowException_whenUserNotFound() {
    when(userRepository.findByUsername("missing")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> userService.loadUserByUsername("missing"))
        .isInstanceOf(UsernameNotFoundException.class)
        .hasMessage("missing");
  }

  @Test
  void signup_shouldSaveNewUser_whenUsernameIsAvailable() {
    UserSignUpDto dto = new UserSignUpDto("alice", "password123");
    when(userRepository.findByUsername("alice")).thenReturn(Optional.empty());
    when(passwordEncoder.encode("password123")).thenReturn("encodedPass");

    userService.signup(dto);

    ArgumentCaptor<UserEntity> userCaptor = ArgumentCaptor.forClass(UserEntity.class);
    verify(userRepository).save(userCaptor.capture());

    UserEntity savedUser = userCaptor.getValue();
    assertThat(savedUser.getUsername()).isEqualTo("alice");
    assertThat(savedUser.getPassword()).isEqualTo("encodedPass");
    assertThat(savedUser.getRole()).isEqualTo(USER);
    assertThat(savedUser.isEnabled()).isTrue();
    assertThat(savedUser.getCreatedAt()).isNotNull();
  }

  @Test
  void signup_shouldThrowException_whenUserAlreadyExists() {
    UserSignUpDto dto = new UserSignUpDto("bob", "pass");
    when(userRepository.findByUsername("bob")).thenReturn(Optional.of(new UserEntity()));

    assertThatThrownBy(() -> userService.signup(dto))
        .isInstanceOf(UserAlreadyExistException.class)
        .hasMessage("User already exists");

    verify(userRepository, never()).save(any());
  }

  @Test
  void updateUserRole_shouldUpdateRole_whenUserExists() {
    UserEntity user = UserEntity.builder()
        .username("mark")
        .role(USER)
        .build();

    UserRoleUpdateDto userRoleUpdateDto = UserRoleUpdateDto.builder()
        .username("mark")
        .role(ADMIN)
        .build();


    when(userRepository.findByUsername("mark")).thenReturn(Optional.of(user));

    userService.updateUserRole(userRoleUpdateDto);

    assertThat(user.getRole()).isEqualTo(ADMIN);
    verify(userRepository).save(user);
  }

  @Test
  void updateUserRole_shouldThrowException_whenUserNotFound() {

    UserRoleUpdateDto userRoleUpdateDto = UserRoleUpdateDto.builder()
        .username("ghost")
        .role(ADMIN)
        .build();

    when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> userService.updateUserRole(userRoleUpdateDto))
        .isInstanceOf(UsernameNotFoundException.class)
        .hasMessage("ghost");
  }

  @Test
  void deleteUser_shouldDeleteUser_whenUserExists() {
    UserEntity user = UserEntity.builder()
        .username("mark")
        .role(USER)
        .build();

    when(userRepository.findByUsername("mark")).thenReturn(Optional.of(user));

    userService.deleteUser("mark");
    verify(userRepository).delete(user);

  }

  @Test
  void deleteUser_shouldThrowException_whenUserNotFound() {
    when(userRepository.findByUsername("missing")).thenReturn(Optional.empty());
    assertThatThrownBy(() -> userService.deleteUser("missing"))
        .isInstanceOf(UsernameNotFoundException.class)
        .hasMessage("missing");
  }
}
