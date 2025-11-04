package com.javamastery.currency.security;

import static com.javamastery.currency.model.UserRole.ADMIN;

import com.javamastery.currency.entity.UserEntity;
import com.javamastery.currency.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminCreation implements CommandLineRunner {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  @Value("${SPRING_SECURITY_USER_NAME}")
  private String adminUsername;
  @Value("${SPRING_SECURITY_USER_PASSWORD}")
  private String adminPassword;

  @Override
  public void run(String... args) {
    Optional<UserEntity> admin = userRepository.findByUsername(adminUsername);
    if (admin.isPresent()) {
      log.warn("{} already exists", adminUsername);
    }

    UserEntity user = UserEntity.builder()
        .username(adminUsername)
        .password(passwordEncoder.encode(adminPassword))
        .role(ADMIN)
        .createdAt(LocalDateTime.now())
        .isAccountNonLocked(true)
        .isEnabled(true)
        .isCredentialsNonExpired(true)
        .isAccountNonExpired(true)
        .build();
    userRepository.save(user);
  }
}
