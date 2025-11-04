package com.javamastery.currency.service;

import static com.javamastery.currency.model.UserRole.USER;

import com.javamastery.currency.dto.CustomUserDetails;
import com.javamastery.currency.dto.UserRoleUpdateDto;
import com.javamastery.currency.dto.UserSignUpDto;
import com.javamastery.currency.entity.UserEntity;
import com.javamastery.currency.exception.UserAlreadyExistException;
import com.javamastery.currency.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    Optional<UserEntity> user = userRepository.findByUsername(username);
    if (user.isEmpty()) {
      throw new UsernameNotFoundException(username);
    }

    return new CustomUserDetails(user.orElse(null));
  }

  public boolean signup(UserSignUpDto userSignUpDto) {
    Optional<UserEntity> user = userRepository.findByUsername(userSignUpDto.username());
    if (user.isPresent()) {
      throw new UserAlreadyExistException("User already exists");
    }
    UserEntity userEntity = UserEntity.builder()
        .username(userSignUpDto.username())
        .password(passwordEncoder.encode(userSignUpDto.password()))
        .role(USER)
        .createdAt(LocalDateTime.now())
        .isAccountNonLocked(true)
        .isEnabled(true)
        .isCredentialsNonExpired(true)
        .isAccountNonExpired(true)
        .build();

    userRepository.save(userEntity);
    return true;
  }

  public void updateUserRole(UserRoleUpdateDto userRoleUpdateDto) {
    UserEntity user = userRepository.findByUsername(userRoleUpdateDto.username())
        .orElseThrow(() -> new UsernameNotFoundException(userRoleUpdateDto.username()));
    user.setRole(userRoleUpdateDto.role());
    userRepository.save(user);
  }

  public boolean deleteUser(String username) {
    UserEntity user = userRepository.findByUsername(username)
        .orElseThrow(() -> new UsernameNotFoundException(username));

    userRepository.delete(user);
    return true;
  }

}
