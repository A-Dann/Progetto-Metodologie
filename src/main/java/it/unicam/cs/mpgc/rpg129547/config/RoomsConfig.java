package it.unicam.cs.mpgc.rpg129547.config;

import java.util.List;
import java.util.Map;

public class RoomsConfig
{
    // ============================================================
    // GLOBAL INITIALIZATION PARAMETERS
    // ============================================================
    public static final String STARTING_ROOM = RoomsConfig.BATHROOM;
    public static final String SHADY_GUY_SPAWN_ROOM = RoomsConfig.LOBBY;

    // ============================================================
    // MAP ROOM NAMES
    // ============================================================
    public static final String EXIT = "Exit";
    public static final String LOBBY = "Lobby";
    public static final String GAMES_AREA = "Games Area";
    public static final String TABLE_GAMES = "Table Games";
    public static final String SLOTS = "Slots Room";
    public static final String CAFETERIA = "Cafeteria";
    public static final String BATHROOM = "Bathroom";

    /**
     * Metadata for a single casino room.
     *
     * @param name         The name identifying the room.
     * @param imagePath    The file path to the room's image asset.
     * @param links        The list of directions and arrow coordinates of connected rooms.
     */
    public record RoomData(
            String name,
            String imagePath,
            List<RoomLink> links
    ) {}

    /**
     * Represents a directional path to an adjacent room.
     *
     * @param direction        The direction (UP, DOWN, LEFT, RIGHT) from the current room.
     * @param destinationRoom  The name of the room linked to the current room.
     * @param x                The horizontal pixel coordinate for the arrow button.
     * @param y                The vertical pixel coordinate for the arrow button.
     */
    public record RoomLink(
            Direction direction,
            String destinationRoom,
            double x,
            double y
    ) {}

    // ============================================================
    // ROOMS GRAPH & LINKS REGISTRY
    // ============================================================
    public static final Map<String, RoomData> ROOMS_GRAPH = Map.of(
            EXIT, new RoomData(
                    EXIT,
                    PathsConfig.ROOM_EXIT_BG,
                    List.of(
                            new RoomLink(Direction.DOWN, LOBBY, 600.0, 50.0)
                    )
            ),

            LOBBY, new RoomData(
                    LOBBY,
                    PathsConfig.ROOM_LOBBY_BG,
                    List.of(
                            new RoomLink(Direction.UP, CAFETERIA, 485.0, 275.0),
                            new RoomLink(Direction.DOWN, EXIT, 600.0, 575.0),
                            new RoomLink(Direction.RIGHT, GAMES_AREA, 1050.0, 330.0)
                    )
            ),

            CAFETERIA, new RoomData(
                    CAFETERIA,
                    PathsConfig.ROOM_CAFETERIA_BG,
                    List.of(
                            new RoomLink(Direction.DOWN, LOBBY, 600.0, 575.0),
                            new RoomLink(Direction.LEFT, BATHROOM, 150.0, 330.0)
                    )
            ),

            BATHROOM, new RoomData(
                    BATHROOM,
                    PathsConfig.ROOM_BATHROOM_BG,
                    List.of(
                            new RoomLink(Direction.DOWN, CAFETERIA, 600.0, 575.0)
                    )
            ),

            GAMES_AREA, new RoomData(
                    GAMES_AREA,
                    PathsConfig.ROOM_GAMES_BG,
                    List.of(
                            new RoomLink(Direction.DOWN, LOBBY, 600.0, 575.0),
                            new RoomLink(Direction.LEFT, SLOTS, 425.0, 330.0),
                            new RoomLink(Direction.RIGHT, TABLE_GAMES, 775.0, 330.0)

                    )
            ),

            TABLE_GAMES, new RoomData(
                    TABLE_GAMES,
                    PathsConfig.ROOM_TABLES_BG,
                    List.of(
                            new RoomLink(Direction.DOWN, GAMES_AREA, 600.0, 600.0)
                    )
            ),

            SLOTS, new RoomData(
                    SLOTS,
                    PathsConfig.ROOM_SLOTS_BG,
                    List.of(
                            new RoomLink(Direction.DOWN, GAMES_AREA, 600.0, 600.0)
                    )
            )
    );
}