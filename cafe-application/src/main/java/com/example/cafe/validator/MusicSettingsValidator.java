package com.example.cafe.validator;

import com.example.cafe.model.MusicSettings;
import com.example.framework.SettingsValidator;
import com.example.framework.ValidationException;

// What it is: Validator for MusicSettings model.
// Why it's important: Enforces business rules specific to music settings before processing or saving.
// How to use it: Implement the validate method to check MusicSettings fields and throw ValidationException on violations.
// Why it exists: Different features have different validation needs; this class encapsulates the rules for music settings.
// What it is: Business validation logic for MusicSettings model.
// Why it exists: Ensures that MusicSettings conform to business rules before being processed or stored.
// What it is: Feature-specific business rules. For Music: volume 0–100, playlist must be present if ambience is set, etc.
public class MusicSettingsValidator implements SettingsValidator<MusicSettings> {

    @Override
    public void validate(MusicSettings model) throws ValidationException {
        if (model == null) {
            throw new ValidationException("Music settings cannot be null");
        }
        Integer vol = model.getVolume();
        if (vol == null || vol < 0 || vol > 100) {
            throw new ValidationException("Volume must be between 0 and 100");
        }
        if (model.getAmbience() != null && (model.getPlaylist() == null || model.getPlaylist().isBlank())) {
            throw new ValidationException("Playlist is required when ambience is set");
        }
    }
}