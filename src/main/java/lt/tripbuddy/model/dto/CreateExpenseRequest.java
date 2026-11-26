package lt.tripbuddy.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record CreateExpenseRequest(
        @NotNull(message = "Mokėtojas privalomas") Long payerId,
        @NotNull(message = "Suma privaloma") BigDecimal amount,
        @NotBlank(message = "Aprašymas privalomas") String description,
        List<Long> participantIds,
        Map<Long, BigDecimal> shares
) {}
