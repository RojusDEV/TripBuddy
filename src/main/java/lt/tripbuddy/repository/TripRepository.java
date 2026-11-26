package lt.tripbuddy.repository;

import lt.tripbuddy.model.entity.Trip;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TripRepository extends JpaRepository<Trip, Long> {

    Optional<Trip> findByIdAndTenantId(Long id, Long tenantId);

    List<Trip> findAllByTenantIdOrderById(Long tenantId);
}
