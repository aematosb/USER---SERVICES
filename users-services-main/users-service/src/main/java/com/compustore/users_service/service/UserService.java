package com.compustore.users_service.service;

import com.compustore.users_service.dto.LoginRequest;
import com.compustore.users_service.dto.RegisterRequest;
import com.compustore.users_service.model.UserEntity;
import com.compustore.users_service.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
  private final UserRepository repo;
  private final PasswordEncoder encoder;

  public void register(RegisterRequest req) {
    if (repo.findByUsername(req.username()).isPresent()) {
      // 409 Conflict si el usuario ya existe
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Usuario ya existe");
    }
    var u = new UserEntity();
    u.setUsername(req.username());
    u.setPassword(encoder.encode(req.password()));
    u.setRole(req.role());
    repo.save(u);
  }

  public UserEntity authenticate(LoginRequest req) {
    var u = repo.findByUsername(req.username())
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas"));
    if (!encoder.matches(req.password(), u.getPassword()))
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
    return u;
  }

  public Optional<UserEntity> getByUsername(String username) {
    return repo.findByUsername(username);
  }
}
