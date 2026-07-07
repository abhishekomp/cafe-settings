package com.example.framework;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/settings")
public class GenericSettingsController {

    private final SettingsService service;
    private final ObjectMapper objectMapper;

    public GenericSettingsController(SettingsService service, ObjectMapper objectMapper) {
        this.service = service;
        this.objectMapper = objectMapper;
    }

    @PutMapping("/{settingsId}")
    public ResponseEntity<?> put(
            @PathVariable String settingsId,
            @RequestHeader("X-Tenant-Id") String tenantId,
            @RequestBody Map<String, Object> body) {
        try {
            SettingsConfig cfg = service.getRegistry().get(settingsId);
            if (cfg == null) return ResponseEntity.notFound().build();

            // Convert request body to DTO
            Object dto = objectMapper.convertValue(body, cfg.getDtoClass());
            Object result = service.upsert(settingsId, tenantId, dto);
            return ResponseEntity.ok(result);
        } catch (ValidationException ve) {
            return ResponseEntity.badRequest().body(Map.of("error", ve.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Internal server error"));
        }
    }

    @GetMapping("/{settingsId}")
    public ResponseEntity<?> get(
            @PathVariable String settingsId,
            @RequestHeader("X-Tenant-Id") String tenantId) {
        try {
            return service.get(settingsId, tenantId)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Internal server error"));
        }
    }

    @DeleteMapping("/{settingsId}")
    public ResponseEntity<?> delete(
            @PathVariable String settingsId,
            @RequestHeader("X-Tenant-Id") String tenantId) {
        try {
            service.delete(settingsId, tenantId);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Internal server error"));
        }
    }
}