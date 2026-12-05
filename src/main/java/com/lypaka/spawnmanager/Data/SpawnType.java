package com.lypaka.spawnmanager.Data;

public enum SpawnType {

    GRASS("grass-spawns", "grassSpawnerSettings.conf"),
    CAVE("cave-spawns", "caveSpawnerSettings.conf"),
    FISH("fish-spawns", "fishSpawnerSettings.conf"),
    HEADBUTT("headbutt-spawns", "headbuttSpawnerSettings.conf"),
    NATURAL("natural-spawns", "naturalSpawnerSettings.conf"),
    ROCK_SMASH("rock-smash-spawns", "rockSmashSpawnerSettings.conf"),
    SURF("surf-spawns", "surfSpawnerSettings.conf");

    private final String directory;
    private final String settingsFile;

    SpawnType (String directory, String settingsFile) {

        this.directory = directory;
        this.settingsFile = settingsFile;

    }

    public String getDirectory() {

        return this.directory;

    }

    public String getSettingsFile() {

        return this.settingsFile;

    }

}
