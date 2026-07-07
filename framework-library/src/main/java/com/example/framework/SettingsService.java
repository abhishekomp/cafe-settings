package com.example.framework;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class SettingsService {

    private final Map<String, SettingsConfig> registry = new HashMap<>();
    private final SettingsRepository repository;
    private final ObjectMapper objectMapper;

    public SettingsService(List<SettingsProvider> providers,
                           SettingsRepository repository,
                           ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;

        // Register all provided SettingsConfigs. So basically this is the plugin mechanism and all the plugins that implement SettingsProvider are discovered by Spring and injected here.
        // The SettingsService class then maintains a registry of all available settings configurations which is used later to route requests to the appropriate handlers.
        for (SettingsProvider p : providers) {
            SettingsConfig cfg = p.getConfig();
            registry.put(cfg.getId(), cfg);
            System.out.println("Registered settings config: " + cfg.getId());
        }
    }

    public Map<String, SettingsConfig> getRegistry() {
        return registry;
    }

    @Transactional
    public <D, M> D upsert(String settingsId, String tenantId, D dto) throws Exception {
        SettingsConfig cfg = requireConfig(settingsId);

        // Dto is converted to Model inside the Service layer and validated before persistence

        @SuppressWarnings("unchecked")
        SettingsMapper<D, M> mapper = (SettingsMapper<D, M>) cfg.getMapper();
        @SuppressWarnings("unchecked")
        SettingsValidator<M> validator = (SettingsValidator<M>) cfg.getValidator();

        M model = mapper.toModel(dto);
        if (validator != null) validator.validate(model);

        // Serialize to JSON (converts the Model java object to JSON string)
        String json = objectMapper.writeValueAsString(model);

        // Upsert into DB
        SettingsEntity entity = repository
                .findBySettingsIdAndTenantId(settingsId, tenantId)
                .orElse(new SettingsEntity(settingsId, tenantId, json));

        entity.setJsonData(json);
        repository.save(entity);

        return mapper.toDto(model);
    }

    @Transactional(readOnly = true)
    public <D, M> Optional<D> get(String settingsId, String tenantId) throws Exception {
        SettingsConfig cfg = requireConfig(settingsId);

        @SuppressWarnings("unchecked")
        SettingsMapper<D, M> mapper = (SettingsMapper<D, M>) cfg.getMapper();

        Optional<SettingsEntity> opt = repository.findBySettingsIdAndTenantId(settingsId, tenantId);
        if (opt.isEmpty()) return Optional.empty();

        M model = objectMapper.readValue(opt.get().getJsonData(), (Class<M>) cfg.getModelClass());
        return Optional.of(mapper.toDto(model));
    }

    @Transactional
    public void delete(String settingsId, String tenantId) {
        requireConfig(settingsId);
        repository.deleteBySettingsIdAndTenantId(settingsId, tenantId);
    }

    private SettingsConfig requireConfig(String settingsId) {
        SettingsConfig cfg = registry.get(settingsId);
        if (cfg == null) throw new IllegalArgumentException("Unknown settings ID: " + settingsId);
        return cfg;
    }
}