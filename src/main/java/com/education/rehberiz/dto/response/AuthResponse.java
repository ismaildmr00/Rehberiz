package com.education.rehberiz.dto.response;

import lombok.Builder;
import lombok.Data;

// Login başarılı olduğunda dönen yanıt
@Data
@Builder
public class AuthResponse {

  // JWT token — frontend bunu saklayacak
  private String token;

  // Kullanıcı bilgisi — frontend profil için kullanacak
  private UserResponse user;
}