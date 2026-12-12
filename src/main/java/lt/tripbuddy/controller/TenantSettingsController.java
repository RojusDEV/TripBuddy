package lt.tripbuddy.controller;

import jakarta.validation.Valid;
import lt.tripbuddy.model.dto.TenantSettings;
import lt.tripbuddy.service.TenantSettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/settings")
public class TenantSettingsController {

    private final TenantSettingsService tenantSettingsService;

    @GetMapping
    public TenantSettings getSettings() {
        return tenantSettingsService.getSettings();
    }

    @PutMapping
    public TenantSettings updateSettings(@Valid @RequestBody TenantSettings settings) {
        return tenantSettingsService.updateSettings(settings);
    }
}
