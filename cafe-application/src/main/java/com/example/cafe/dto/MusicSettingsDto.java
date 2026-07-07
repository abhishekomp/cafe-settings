package com.example.cafe.dto;

//What it is: The request/response shape. Fields match the JSON you send/receive on the API.
public class MusicSettingsDto {
    private Integer volume;      // 0..100
    private String playlist;     // required if ambience != null
    private String ambience;     // e.g., "jazz", "pop", "ambient"

    public MusicSettingsDto() {}

    public Integer getVolume() { return volume; }
    public void setVolume(Integer volume) { this.volume = volume; }

    public String getPlaylist() { return playlist; }
    public void setPlaylist(String playlist) { this.playlist = playlist; }

    public String getAmbience() { return ambience; }
    public void setAmbience(String ambience) { this.ambience = ambience; }
}