package it.unicam.cs.mpgc.rpg129547.config;

/**
 * Enum representing player gender and providing its portrait asset path.
 */
public enum Gender {
    MALE,
    FEMALE;

    /**
     * Builds the resource path for the player portraits.
     * Example: "/assets/images/player/female/"
     */
    public String getPortraitGenderPath() {
        return PathsConfig.PLAYER_PORTRAITS_PATH + name().toLowerCase() + "/";
    }
}