package lt.tripbuddy.model.dto;

import jakarta.validation.constraints.NotNull;
import lt.tripbuddy.debt.RemainderPolicy;

public record TenantSettings(
        @NotNull(message = "Likusio cento taisyklė privaloma") RemainderPolicy remainderPolicy
) {}
