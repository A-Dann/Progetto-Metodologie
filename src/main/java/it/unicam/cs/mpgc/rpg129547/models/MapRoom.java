package it.unicam.cs.mpgc.rpg129547.models;

import it.unicam.cs.mpgc.rpg129547.config.Direction;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a location inside the casino world.
 * Acts as a container for background graphic assets, available games,
 * and clickable directional links to other rooms.
 */
public class MapRoom {

    private final String roomName;
    private final String imagePath;
    private final Map<Direction, MapRoom> connectedRooms = new HashMap<>();

    /**
     * Constructs a room with a unique identifier and its visual asset path.
     *
     * @param roomName  The descriptive name of the area.
     * @param imagePath The file system path to the room's background image asset.
     */
    public MapRoom(String roomName, String imagePath) {
        this.roomName = roomName;
        this.imagePath = imagePath;
    }

    /**
     * Retrieves an unmodifiable view of all directional connections from this room.
     *
     * @return Map of Direction to connected MapRoom instances.
     */
    public Map<Direction, MapRoom> getConnectedRooms() {
        return java.util.Collections.unmodifiableMap(connectedRooms);
    }

    /**
     * Establishes a one-way directional link from this room to anoter room.
     *
     * @param direction  The structural layout keyword (e.g., "UP", "RIGHT", "LEFT", "DOWN")
     * @param targetRoom The destination MapRoom linked to this direction.
     */
    public void connectRoom(Direction direction, MapRoom targetRoom) {
        if (direction == null || targetRoom == null){
            return;
        }

        this.connectedRooms.put(direction, targetRoom);
    }

    // ====================================================================================
    // GETTERS FOR UI EVENT PROCESSING AND GRAPHIC RENDERING
    // ====================================================================================

    public String getRoomName() {
        return roomName;
    }

    public String getImagePath() {
        return imagePath;
    }

    /**
     * Retrieves the adjacent room connected in the specified direction.
     *
     * @param direction The layout keyword to lookup.
     * @return The connected MapRoom, or null if the path is invalid.
     */
    public MapRoom getConnectedRoom(Direction direction) {
        if(direction == null) {
            return null;
        }

        return this.connectedRooms.get(direction);
    }
}