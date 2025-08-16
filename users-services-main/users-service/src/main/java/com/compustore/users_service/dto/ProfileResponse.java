package com.compustore.users_service.dto;

import com.compustore.users_service.model.Role;

public record ProfileResponse(Long id, String username, Role role) {}
