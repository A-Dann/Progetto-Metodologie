package it.unicam.cs.mpgc.rpg129547.services.core;

import it.unicam.cs.mpgc.rpg129547.config.Direction;
import it.unicam.cs.mpgc.rpg129547.config.GameConfig;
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
     * Creates all rooms, links them via directional paths,
     * and registers them into the central lookup registry.
     */
    private static void initializeMap() {
        // 1. Instantiate the rooms with their name and background asset path
        MapRoom exit = new MapRoom(GameConfig.EXIT, "/assets/images/exit.jpg");
        MapRoom lobby = new MapRoom(GameConfig.LOBBY, "/assets/images/lobby.jpg");
        MapRoom gamesArea = new MapRoom(GameConfig.GAMES_ARES, "/assets/images/games.jpg");
        MapRoom tableGames = new MapRoom(GameConfig.TABLE_GAMES, "/assets/images/tables.jpg");
        MapRoom slotsRoom = new MapRoom(GameConfig.SLOTS, "/assets/images/slots.jpg");
        MapRoom cafeteria = new MapRoom(GameConfig.CAFETERIA, "/assets/images/cafeteria.jpg");
        MapRoom bathroom = new MapRoom(GameConfig.BATHROOM, "/assets/images/bathroom.jpg");

        // 2. Connect the rooms dynamically matching the structural UI grid
        // From Exit
        exit.connectRoom(Direction.UP, lobby);

        // From Main Lobby
        lobby.connectRoom(Direction.DOWN, exit);
        lobby.connectRoom(Direction.UP, cafeteria);
        lobby.connectRoom(Direction.RIGHT, gamesArea);

        // From Games Area
        gamesArea.connectRoom(Direction.LEFT, lobby);
        gamesArea.connectRoom(Direction.UP, tableGames);
        gamesArea.connectRoom(Direction.DOWN, slotsRoom);

        // From Table Games
        tableGames.connectRoom(Direction.DOWN, gamesArea);

        // From Slots Room
        slotsRoom.connectRoom(Direction.UP, gamesArea);

        // From Cafeteria
        cafeteria.connectRoom(Direction.DOWN, lobby);
        cafeteria.connectRoom(Direction.LEFT, bathroom);

        // From Bathroom
        bathroom.connectRoom(Direction.RIGHT, cafeteria);

        // 3. Populate the central registry map
        roomsRegistry.put(exit.getRoomName(), exit);
        roomsRegistry.put(lobby.getRoomName(), lobby);
        roomsRegistry.put(gamesArea.getRoomName(), gamesArea);
        roomsRegistry.put(tableGames.getRoomName(), tableGames);
        roomsRegistry.put(slotsRoom.getRoomName(), slotsRoom);
        roomsRegistry.put(cafeteria.getRoomName(), cafeteria);
        roomsRegistry.put(bathroom.getRoomName(), bathroom);

        // 4. Populate the shady guy allowed places to go
        shadyGuyValidRooms.put(lobby.getRoomName(), lobby);
        shadyGuyValidRooms.put(tableGames.getRoomName(), tableGames);
        shadyGuyValidRooms.put(slotsRoom.getRoomName(), slotsRoom);
        shadyGuyValidRooms.put(bathroom.getRoomName(), bathroom);
    }

    /**
     * @return the Shady Guy spawning MapRoom.
     */
    public static MapRoom getShadyGuySpawnRoom() {
        return roomsRegistry.get(GameConfig.SHADY_GUY_SPAWN_ROOM);
    }

    public static MapRoom getRoomByName(String roomName) {
        return roomsRegistry.get(roomName);
    }

    public static java.util.Collection<MapRoom> getShadyGuyValidRooms() {
        return shadyGuyValidRooms.values();
    }
}