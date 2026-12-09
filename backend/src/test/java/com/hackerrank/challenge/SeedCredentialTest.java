package com.hackerrank.challenge;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class SeedCredentialTest {
  @Test
  void developmentSeedHashMatchesDocumentedPassword() {
    assertThat(new BCryptPasswordEncoder().matches("Colombia123",
        "$2a$10$qy2uq2Xk9zIy47Fk90Go5Oxrh8tGSg6qE9gx.KhQMNXeNmLRfJf1m")).isTrue();
  }
}
