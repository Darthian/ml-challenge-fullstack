package com.hackerrank.challenge;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class SeedCredentialTest {
  @Test
  void developmentSeedHashMatchesDocumentedPassword() {
    assertThat(new BCryptPasswordEncoder().matches("password",
        "$2a$10$3KcM5dxJ3fu398pBWxuSs.ruKDleG5nfnOWgFw2TfzgfZWJPWIjtC")).isTrue();
  }
}
