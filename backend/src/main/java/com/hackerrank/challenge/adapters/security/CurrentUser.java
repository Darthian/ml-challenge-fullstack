package com.hackerrank.challenge.adapters.security;

import com.hackerrank.challenge.domain.model.UserRole;

public record CurrentUser(Long id, String username, UserRole role) {
  public boolean ownsSeller(Long sellerId) {
    return role == UserRole.SELLER && id.equals(sellerId);
  }
}