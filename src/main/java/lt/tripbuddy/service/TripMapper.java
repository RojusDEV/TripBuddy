package lt.tripbuddy.service;

import lt.tripbuddy.debt.DebtResult;
import lt.tripbuddy.debt.ExpenseInput;
import lt.tripbuddy.model.dto.CreateExpenseRequest;
import lt.tripbuddy.model.dto.DebtResponse;
import lt.tripbuddy.model.dto.ExpenseResponse;
import lt.tripbuddy.model.dto.TripResponse;
import lt.tripbuddy.model.entity.Expense;
import lt.tripbuddy.model.entity.ExpenseShare;
import lt.tripbuddy.model.entity.Member;
import lt.tripbuddy.model.entity.Trip;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

final class TripMapper {

    private TripMapper() {}

    static ExpenseInput fromRequest(CreateExpenseRequest request, List<Long> memberIds) {
        long amountCents = Euros.toCents(request.amount());
        if (request.shares() != null && !request.shares().isEmpty()) {
            Map<Long, Long> sharesCents = new LinkedHashMap<>();
            request.shares().forEach((memberId, euros) -> sharesCents.put(memberId, Euros.toCents(euros)));
            return ExpenseInput.customSplit(request.payerId(), amountCents, sharesCents);
        }
        List<Long> participants = request.participantIds() == null || request.participantIds().isEmpty()
                ? memberIds
                : request.participantIds().stream().distinct().toList();
        return ExpenseInput.equalSplit(request.payerId(), amountCents, participants);
    }

    static ExpenseInput fromEntity(Expense expense) {
        List<Long> participants = new ArrayList<>();
        Map<Long, Long> customShares = new LinkedHashMap<>();
        for (ExpenseShare share : expense.getShares()) {
            Long memberId = share.getMember().getId();
            participants.add(memberId);
            if (share.getShareCents() != null) {
                customShares.put(memberId, share.getShareCents());
            }
        }
        long payerId = expense.getPayer().getId();
        return customShares.isEmpty()
                ? ExpenseInput.equalSplit(payerId, expense.getAmountCents(), participants)
                : ExpenseInput.customSplit(payerId, expense.getAmountCents(), customShares);
    }

    static TripResponse toTripResponse(Trip trip) {
        List<TripResponse.MemberItem> members = trip.getMembers().stream()
                .map(member -> new TripResponse.MemberItem(member.getId(), member.getName()))
                .toList();
        return new TripResponse(trip.getId(), trip.getName(), members);
    }

    static ExpenseResponse toExpenseResponse(Expense expense) {
        Map<Long, BigDecimal> shares = new LinkedHashMap<>();
        for (ExpenseShare share : expense.getShares()) {
            BigDecimal euros = share.getShareCents() == null ? null : Euros.fromCents(share.getShareCents());
            shares.put(share.getMember().getId(), euros);
        }
        return new ExpenseResponse(expense.getId(), expense.getPayer().getId(),
                Euros.fromCents(expense.getAmountCents()), expense.getDescription(), shares);
    }

    static DebtResponse toDebtResponse(Trip trip, DebtResult result) {
        Map<Long, String> names = trip.getMembers().stream()
                .collect(Collectors.toMap(Member::getId, Member::getName));

        List<DebtResponse.MemberBalance> members = result.balanceCents().keySet().stream()
                .map(id -> new DebtResponse.MemberBalance(id, names.get(id),
                        Euros.fromCents(result.paidCents().get(id)),
                        Euros.fromCents(result.shareCents().get(id)),
                        Euros.fromCents(result.balanceCents().get(id))))
                .toList();

        List<DebtResponse.TransferItem> transfers = result.transfers().stream()
                .map(t -> new DebtResponse.TransferItem(t.fromId(), names.get(t.fromId()),
                        t.toId(), names.get(t.toId()), Euros.fromCents(t.amountCents())))
                .toList();

        return new DebtResponse(members, transfers);
    }
}
