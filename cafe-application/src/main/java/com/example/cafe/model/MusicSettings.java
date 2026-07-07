package com.example.cafe.model;

// What it is: The internal Model object representing music settings.
// Why it's important: Serves as the core representation of music settings within the application.
// How to use it: Used by services and repositories to process and store music settings.
// Why it exists: Separates internal representation from external DTOs, allowing for flexibility and encapsulation.
// What it is: The internal representation used for validation and persistence (via JSON). It can be the same shape as DTO or slightly different if your domain needs it.
public class MusicSettings {
    private Integer volume;
    private String playlist;
    private String ambience;

    public MusicSettings() {}

    public MusicSettings(Integer volume, String playlist, String ambience) {
        this.volume = volume;
        this.playlist = playlist;
        this.ambience = ambience;
    }

    public Integer getVolume() { return volume; }
    public void setVolume(Integer volume) { this.volume = volume; }

    public String getPlaylist() { return playlist; }
    public void setPlaylist(String playlist) { this.playlist = playlist; }

    public String getAmbience() { return ambience; }
    public void setAmbience(String ambience) { this.ambience = ambience; }
}