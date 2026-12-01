package io.cyborgcode.playground.api.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** Credentials and CSRF token submitted to the OrangeHRM login form. */
@Getter
@AllArgsConstructor
public class LoginDto {
   private final String token;
   private final String username;
   private final String password;
}
