package com.example.cafe.mapper;

import com.example.cafe.dto.MusicSettingsDto;
import com.example.cafe.model.MusicSettings;
import com.example.framework.SettingsMapper;

// What it is: Mapper between MusicSettingsDto and MusicSettings model.
// Why it's important: Translates between external DTOs and internal Models for processing.
// How to use it: Implement the toModel and toDto methods to convert between DTO and Model.
// Why it exists: Separates concerns of data representation and internal processing, allowing for flexibility in both layers.
// What it is: The coder’s glue between API and domain.
// Why it exists: Decouples external API fields from internal representation, and centralizes conversion logic.
public class MusicSettingsMapper implements SettingsMapper<MusicSettingsDto, MusicSettings> {
    @Override
    public MusicSettings toModel(MusicSettingsDto dto) {
        if (dto == null) return null;
        MusicSettings m = new MusicSettings();
        m.setVolume(dto.getVolume());
        m.setPlaylist(dto.getPlaylist());
        m.setAmbience(dto.getAmbience());
        return m;
    }

    @Override
    public MusicSettingsDto toDto(MusicSettings model) {
        if (model == null) return null;
        MusicSettingsDto dto = new MusicSettingsDto();
        dto.setVolume(model.getVolume());
        dto.setPlaylist(model.getPlaylist());
        dto.setAmbience(model.getAmbience());
        return dto;
    }
}