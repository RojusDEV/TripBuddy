package lt.tripbuddy.service;

import lt.tripbuddy.debt.DebtCalculator;
import lt.tripbuddy.debt.DebtResult;
import lt.tripbuddy.debt.ExpenseInput;
import lt.tripbuddy.debt.ExpenseValidator;
import lt.tripbuddy.debt.RemainderPolicy;
import lt.tripbuddy.exception.TripNotFoundException;
import lt.tripbuddy.model.dto.AddMemberRequest;
import lt.tripbuddy.model.dto.CreateExpenseRequest;
import lt.tripbuddy.model.dto.DebtResponse;
import lt.tripbuddy.model.dto.ExpenseResponse;
import lt.tripbuddy.model.dto.TripResponse;
import lt.tripbuddy.model.entity.Expense;
import lt.tripbuddy.model.entity.Member;
import lt.tripbuddy.model.entity.Trip;
import lt.tripbuddy.repository.ExpenseRepository;
import lt.tripbuddy.repository.MemberRepository;
import lt.tripbuddy.repository.TripRepository;
import lt.tripbuddy.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TripService {

    private final TripRepository tripRepository;
    private final MemberRepository memberRepository;
    private final ExpenseRepository expenseRepository;
    private final ExpenseValidator expenseValidator;
    private final DebtCalculator debtCalculator;
    private final TenantSettingsService tenantSettingsService;

    @Transactional(readOnly = true)
    public List<TripResponse> listTrips() {
        return tripRepository.findAllByTenantIdOrderById(TenantContext.current()).stream()
                .map(TripMapper::toTripResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TripResponse getTrip(Long tripId) {
        return TripMapper.toTripResponse(findTrip(tripId));
    }

    @Transactional
    public TripResponse addMember(Long tripId, AddMemberRequest request) {
        Trip trip = findTrip(tripId);
        memberRepository.save(new Member(trip, request.name()));
        return TripMapper.toTripResponse(trip);
    }

    @Transactional
    public ExpenseResponse addExpense(Long tripId, CreateExpenseRequest request) {
        Trip trip = findTrip(tripId);
        List<Long> memberIds = memberIds(trip);
        ExpenseInput input = TripMapper.fromRequest(request, memberIds);

        expenseValidator.validate(List.of(input), memberIds);

        Map<Long, Member> membersById = trip.getMembers().stream()
                .collect(Collectors.toMap(Member::getId, Function.identity()));
        Expense expense = new Expense(trip, membersById.get(input.payerId()), input.amountCents(), request.description());
        for (Long participantId : input.participantIds()) {
            Long shareCents = input.hasCustomShares() ? input.customShares().get(participantId) : null;
            expense.addShare(membersById.get(participantId), shareCents);
        }
        return TripMapper.toExpenseResponse(expenseRepository.save(expense));
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> listExpenses(Long tripId) {
        Trip trip = findTrip(tripId);
        return expenseRepository.findAllByTripIdAndTenantIdOrderById(trip.getId(), trip.getTenantId()).stream()
                .map(TripMapper::toExpenseResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DebtResponse calculateDebts(Long tripId) {
        Trip trip = findTrip(tripId);
        List<ExpenseInput> expenses = expenseRepository
                .findAllByTripIdAndTenantIdOrderById(trip.getId(), trip.getTenantId()).stream()
                .map(TripMapper::fromEntity)
                .toList();

        RemainderPolicy remainderPolicy = tenantSettingsService.getSettings().remainderPolicy();
        DebtResult result = debtCalculator.calculate(memberIds(trip), expenses, remainderPolicy);
        return TripMapper.toDebtResponse(trip, result);
    }

    private Trip findTrip(Long tripId) {
        return tripRepository.findByIdAndTenantId(tripId, TenantContext.current())
                .orElseThrow(() -> new TripNotFoundException(tripId));
    }

    private List<Long> memberIds(Trip trip) {
        return trip.getMembers().stream().map(Member::getId).toList();
    }
}
