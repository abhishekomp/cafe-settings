package com.example.framework;

public interface SettingsMapper<D, M> {
    // Converts a Data Transfer Object (DTO) to internal Model object
    M toModel(D dto);

    // Converts an internal Model object to Data Transfer Object (DTO)
    D toDto(M model);
}