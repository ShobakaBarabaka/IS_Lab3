package com.shobakaBarabaka.infSys3.dto;

import com.shobakaBarabaka.infSys3.model.Role;

public record UserResponse(Long id, String username, Role role) {}