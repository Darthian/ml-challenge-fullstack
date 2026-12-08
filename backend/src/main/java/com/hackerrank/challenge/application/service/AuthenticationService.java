package com.hackerrank.challenge.application.service;

import com.hackerrank.challenge.adapters.persistence.entity.UserEntity;
import com.hackerrank.challenge.adapters.persistence.repository.SpringDataUserRepository;
import com.hackerrank.challenge.adapters.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService {
  private final SpringDataUserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  public AuthenticationService(SpringDataUserRepository userRepository, PasswordEncoder passwordEncoder,
      JwtService jwtService) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
  }

  public Token authenticate(String username, String password) {
    UserEntity user = userRepository.findByUsername(username)
        .filter(found -> passwordEncoder.matches(password, found.getPasswordHash()))
        .orElseThrow(InvalidCredentialsException::new);
    return new Token(jwtService.createAccessToken(user), jwtService.getExpirationSeconds());
  }

  public record Token(String accessToken, long expiresIn) {
  }

  public static class InvalidCredentialsException extends RuntimeException {
  }
}