package it.unicam.cs.mpgc.rpg129547.services.core;

import it.unicam.cs.mpgc.rpg129547.config.RoomsConfig;
import it.unicam.cs.mpgc.rpg129547.config.RoomsConfig.*;
import it.unicam.cs.mpgc.rpg129547.models.MapRoom;
import java.util.HashMap;
import java.util.Map;

/**
 * Static registry and configuration manager for the casino world layout.
 * It initializes the map once at class load time and provides global access
 * to all rooms and the starting point without requiring instantiation.
 */
public final class MapManager {

    private static final Map<String, MapRoom> roomsRegistry = new HashMap<>();
    private static final Map<String, MapRoom> shadyGuyValidRooms = new HashMap<>();


    // Static initializer block: runs automatically when the class is loaded
    static {
        initializeMap();
    }

    // Private constructor to prevent any instantiation of this utility class
    private MapManager() {
        throw new UnsupportedOperationException("This is a static utility class and cannot be instantiated.");
    }

    /**
     * Reads RoomsConfig.ROOM_GRAPH to dynamically instantiate rooms,
     * establish directional connections, and populate lookups.
     */
    private static void initializeMap() {
        Map<String, RoomData> graph = RoomsConfig.ROOMS_GRAPH;

        // 1. Creates all MapRoom objects and store them in the registry
        for (RoomData roomData : graph.values()) {
            roomsRegistry.put(roomData.name(), new MapRoom(roomData.name(), roomData.imagePath()));
        }

        // 2. Connect rooms using destinationRoom and direction from each RoomLink
        for (RoomData roomData : graph.values()) {
            MapRoom sourceRoom = roomsRegistry.get(roomData.name());

            for (RoomLink link : roomData.links()) {
                MapRoom targetRoom = roomsRegistry.get(link.destinationRoom());
                if (targetRoom != null) {
                    sourceRoom.connectRoom(link.direction(), targetRoom);
                }
            }
        }

        // 3. Populate Shady Guy allowed rooms
        shadyGuyValidRooms.put(RoomsConfig.LOBBY, roomsRegistry.get(RoomsConfig.LOBBY));
        shadyGuyValidRooms.put(RoomsConfig.TABLE_GAMES, roomsRegistry.get(RoomsConfig.TABLE_GAMES));
        shadyGuyValidRooms.put(RoomsConfig.SLOTS, roomsRegistry.get(RoomsConfig.SLOTS));
        shadyGuyValidRooms.put(RoomsConfig.BATHROOM, roomsRegistry.get(RoomsConfig.BATHROOM));
    }

    public static MapRoom getShadyGuySpawnRoom() {
        return roomsRegistry.get(RoomsConfig.SHADY_GUY_SPAWN_ROOM);
    }

    public static MapRoom getRoomByName(String roomName) {
        return roomsRegistry.get(roomName);
    }

    public static java.util.Collection<MapRoom> getShadyGuyValidRooms() {
        return shadyGuyValidRooms.values();
    }
}