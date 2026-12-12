package lt.tripbuddy.model.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Naudotojo vardas privalomas") String username,
        @NotBlank(message = "Slaptažodis privalomas") String password
) {}
