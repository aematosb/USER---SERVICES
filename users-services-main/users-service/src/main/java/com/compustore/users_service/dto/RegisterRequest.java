package com.compustore.users_service.dto;

import com.compustore.users_service.model.Role;

public record RegisterRequest(String username, String password, Role role) {}
