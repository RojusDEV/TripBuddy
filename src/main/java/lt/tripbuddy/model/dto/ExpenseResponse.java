package lt.tripbuddy.model.dto;

import java.math.BigDecimal;
import java.util.Map;

public record ExpenseResponse(
        Long id,
        Long payerId,
        BigDecimal amount,
        String description,
        Map<Long, BigDecimal> shares
) {}
