package com.example.framework;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SettingsRepository extends JpaRepository<SettingsEntity, Long> {
    Optional<SettingsEntity> findBySettingsIdAndTenantId(String settingsId, String tenantId);
    void deleteBySettingsIdAndTenantId(String settingsId, String tenantId);
}