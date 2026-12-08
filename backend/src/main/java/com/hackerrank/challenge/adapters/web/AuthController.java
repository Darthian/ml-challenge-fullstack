package com.hackerrank.challenge.adapters.web;

import com.hackerrank.challenge.application.service.AuthenticationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final AuthenticationService authenticationService;

  public AuthController(AuthenticationService authenticationService) {
    this.authenticationService = authenticationService;
  }

  @PostMapping("/token")
  public TokenResponse token(@Valid @RequestBody LoginRequest request) {
    AuthenticationService.Token token = authenticationService.authenticate(request.username(), request.password());
    return new TokenResponse(token.accessToken(), "Bearer", token.expiresIn());
  }

  @ExceptionHandler(AuthenticationService.InvalidCredentialsException.class)
  ResponseEntity<Void> invalidCredentials() {
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
  }

  public record LoginRequest(@NotBlank String username, @NotBlank String password) {
  }

  public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
  }
}