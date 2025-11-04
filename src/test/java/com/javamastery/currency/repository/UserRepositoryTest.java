package com.javamastery.currency.repository;

import static com.javamastery.currency.model.UserRole.USER;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import com.javamastery.currency.entity.UserEntity;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.EmbeddedDatabaseConnection;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest(properties = {
    "spring.liquibase.enabled=false",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureTestDatabase(connection = EmbeddedDatabaseConnection.H2)
class UserRepositoryTest {

  @Autowired
  private UserRepository userRepository;

  @Test
  void shouldFindUserByUsername() {

    UserEntity user = UserEntity.builder()
        .username("Jim")
        .password("1234")
        .role(USER)
        .createdAt(LocalDateTime.now())
        .build();

    userRepository.save(user);

    UserEntity userEntity = userRepository.findByUsername("Jim").orElse(null);

    Assertions.assertNotNull(userEntity);
    assertThat(userEntity.getUsername()).isEqualTo("Jim");

  }

}
