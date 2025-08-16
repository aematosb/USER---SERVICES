package com.compustore.users_service.api;

import com.compustore.users_service.dto.AuthResponse;
import com.compustore.users_service.dto.LoginRequest;
import com.compustore.users_service.dto.ProfileResponse;
import com.compustore.users_service.dto.RegisterRequest;
import com.compustore.users_service.model.Role;
import com.compustore.users_service.model.UserEntity;
import com.compustore.users_service.security.JwtService;
import com.compustore.users_service.service.UserService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.swagger.v3.oas.annotations.security.SecurityRequirement; // 👈
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class AuthController {
  private final UserService userService;
  private final JwtService jwt;

  @PermitAll
  @PostMapping("/register")
  public ResponseEntity<Void> register(@RequestBody RegisterRequest req){
    if (req.role() == null) {
      req = new RegisterRequest(req.username(), req.password(), Role.CLIENT); // default
    }
    userService.register(req);
    return ResponseEntity.status(HttpStatus.CREATED).build();
  }

  @PermitAll
  @PostMapping({"/login", "/authenticate"})
  public AuthResponse login(@RequestBody LoginRequest req){
    UserEntity u = userService.authenticate(req);
    return new AuthResponse(jwt.generate(u.getUsername(), u.getRole()));
  }

  @GetMapping("/profile")
  @SecurityRequirement(name = "bearerAuth") // 👈 muestra el candado en Swagger
  public ProfileResponse profile(HttpServletRequest request) {
    String auth = request.getHeader(HttpHeaders.AUTHORIZATION);
    if (auth == null || !auth.startsWith("Bearer ")) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Falta Authorization: Bearer <token>");
    }
    String token = auth.substring(7);
    Jws<Claims> claims = jwt.parse(token);
    String username = claims.getBody().getSubject();
    UserEntity u = userService.getByUsername(username).orElseThrow();
    return new ProfileResponse(u.getId(), u.getUsername(), u.getRole());
  }
}
