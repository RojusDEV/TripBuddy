package lt.tripbuddy.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lt.tripbuddy.model.dto.AddMemberRequest;
import lt.tripbuddy.model.dto.CreateExpenseRequest;
import lt.tripbuddy.model.dto.DebtResponse;
import lt.tripbuddy.model.dto.ExpenseResponse;
import lt.tripbuddy.model.dto.TripResponse;
import lt.tripbuddy.service.TripService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/trips")
public class TripController {

    private final TripService tripService;

    @GetMapping
    public List<TripResponse> listTrips() {
        return tripService.listTrips();
    }

    @GetMapping("/{tripId}")
    public TripResponse getTrip(@PathVariable Long tripId) {
        return tripService.getTrip(tripId);
    }

    @PostMapping("/{tripId}/members")
    @ResponseStatus(HttpStatus.CREATED)
    public TripResponse addMember(@PathVariable Long tripId, @Valid @RequestBody AddMemberRequest request) {
        return tripService.addMember(tripId, request);
    }

    @PostMapping("/{tripId}/expenses")
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseResponse addExpense(@PathVariable Long tripId, @Valid @RequestBody CreateExpenseRequest request) {
        return tripService.addExpense(tripId, request);
    }

    @GetMapping("/{tripId}/expenses")
    public List<ExpenseResponse> listExpenses(@PathVariable Long tripId) {
        return tripService.listExpenses(tripId);
    }

    @GetMapping("/{tripId}/debts")
    public DebtResponse calculateDebts(@PathVariable Long tripId) {
        return tripService.calculateDebts(tripId);
    }
}
