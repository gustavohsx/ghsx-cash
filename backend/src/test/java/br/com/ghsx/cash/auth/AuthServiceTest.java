package br.com.ghsx.cash.auth;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.ghsx.cash.auth.dto.AuthResponse;
import br.com.ghsx.cash.auth.dto.RegisterRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class AuthServiceTest {
  @Autowired
  private AuthService authService;

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  @Test
  void registersUserWithEncodedPassword() {
    RegisterRequest request = new RegisterRequest("gustavo@example.com", "StrongPass123!");

    AuthResponse response = authService.register(request);

    User saved = userRepository.findByEmail("gustavo@example.com").orElseThrow();
    assertThat(response.email()).isEqualTo("gustavo@example.com");
    assertThat(response.accessToken()).isNotBlank();
    assertThat(passwordEncoder.matches("StrongPass123!", saved.getPasswordHash())).isTrue();
  }
}
