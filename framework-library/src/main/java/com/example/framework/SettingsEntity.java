package com.example.framework;

import jakarta.persistence.*;

@Entity
@Table(name = "settings")
public class SettingsEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)   // combined with tenantId for uniqueness logically
    private String settingsId;

    @Column(nullable = false)
    private String tenantId;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String jsonData;

    public SettingsEntity() {}

    public SettingsEntity(String settingsId, String tenantId, String jsonData) {
        this.settingsId = settingsId;
        this.tenantId = tenantId;
        this.jsonData = jsonData;
    }

    public Long getId() { return id; }
    public String getSettingsId() { return settingsId; }
    public String getTenantId() { return tenantId; }
    public String getJsonData() { return jsonData; }

    public void setId(Long id) { this.id = id; }
    public void setSettingsId(String settingsId) { this.settingsId = settingsId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
    public void setJsonData(String jsonData) { this.jsonData = jsonData; }
}