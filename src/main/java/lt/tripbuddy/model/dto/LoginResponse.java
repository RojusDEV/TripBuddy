package lt.tripbuddy.model.dto;

import lt.tripbuddy.auth.Role;

public record LoginResponse(String token, String username, String tenantName, Role role) {}
