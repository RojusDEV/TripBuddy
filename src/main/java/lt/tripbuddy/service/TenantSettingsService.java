package lt.tripbuddy.service;

import lt.tripbuddy.exception.UnknownTenantException;
import lt.tripbuddy.model.dto.TenantSettings;
import lt.tripbuddy.model.entity.Tenant;
import lt.tripbuddy.repository.TenantRepository;
import lt.tripbuddy.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TenantSettingsService {

    private final TenantRepository tenantRepository;

    @Transactional(readOnly = true)
    public TenantSettings getSettings() {
        return new TenantSettings(currentTenant().getRemainderPolicy());
    }

    @Transactional
    public TenantSettings updateSettings(TenantSettings settings) {
        currentTenant().setRemainderPolicy(settings.remainderPolicy());
        return settings;
    }

    private Tenant currentTenant() {
        return tenantRepository.findById(TenantContext.current())
                .orElseThrow(UnknownTenantException::new);
    }
}
