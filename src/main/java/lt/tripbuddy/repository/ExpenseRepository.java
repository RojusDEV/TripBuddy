package lt.tripbuddy.repository;

import lt.tripbuddy.model.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findAllByTripIdAndTenantIdOrderById(Long tripId, Long tenantId);
}
