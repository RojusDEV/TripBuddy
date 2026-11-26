package lt.tripbuddy.model.dto;

import java.math.BigDecimal;
import java.util.List;

public record DebtResponse(List<MemberBalance> members, List<TransferItem> transfers) {

    public record MemberBalance(Long memberId, String name, BigDecimal paid, BigDecimal share, BigDecimal balance) {}

    public record TransferItem(Long fromId, String fromName, Long toId, String toName, BigDecimal amount) {}
}
