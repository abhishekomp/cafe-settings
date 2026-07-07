package com.example.cafe.plugin;

import com.example.cafe.dto.MusicSettingsDto;
import com.example.cafe.mapper.MusicSettingsMapper;
import com.example.cafe.model.MusicSettings;
import com.example.cafe.validator.MusicSettingsValidator;
import com.example.framework.SettingsConfig;
import com.example.framework.SettingsProvider;
import org.springframework.stereotype.Service;


// What it is: Plugin providing configuration for Music Settings.
// Why it's important: Registers MusicSettings with the framework for handling via generic settings APIs.
// How to use it: Implement the getConfig method to return a SettingsConfig specific to MusicSettings.
// Why it exists: Allows the framework to manage MusicSettings through a standardized interface.
/*
What it is: A tiny class annotated with @Service so Spring can discover it.
What it does: Returns a SettingsConfig that names the feature (id="music-settings") and supplies the dtoClass, modelClass, mapper, and validator.
This is the only class that ties your feature to the framework.
 */
@Service
public class MusicSettingsPlugin implements SettingsProvider {

    @Override
    public SettingsConfig getConfig() {
        return SettingsConfig.builder()
                .id("music-settings")
                .dtoClass(MusicSettingsDto.class)
                .modelClass(MusicSettings.class)
                .mapper(new MusicSettingsMapper())
                .validator(new MusicSettingsValidator())
                .build();
    }
}