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
    // MAP ROOM NAMES & PARAMETERS
    // ============================================================
    public static final String EXIT = "Exit";
    public static final String LOBBY = "Lobby";
    public static final String GAMES_AREA = "Games Area";
    public static final String TABLE_GAMES = "Table Games";
    public static final String SLOTS = "Slots Room";
    public static final String CAFETERIA = "Cafeteria";
    public static final String BATHROOM = "Bathroom";

    /**
     * Record holding screen coordinates and direction for navigation arrows.
     */
    public record ArrowPos(Direction direction, double x, double y) {}

    // ============================================================
    // MAP OF ARROW POSITIONS PER ROOM
    // ============================================================
    public static final Map<String, List<ArrowPos>> ROOM_ARROW_POSITIONS = Map.of(
            EXIT, List.of(
                    new ArrowPos(Direction.UP, 600.0, 50.0)
            ),
            LOBBY, List.of(
                    new ArrowPos(Direction.UP, 600.0, 80.0),
                    new ArrowPos(Direction.DOWN, 600.0, 600.0),
                    new ArrowPos(Direction.RIGHT, 1150.0, 330.0)
            ),
            GAMES_AREA, List.of(
                    new ArrowPos(Direction.LEFT, 50.0, 330.0),
                    new ArrowPos(Direction.RIGHT, 600.0, 80.0),
                    new ArrowPos(Direction.DOWN, 600.0, 600.0)
            ),
            TABLE_GAMES, List.of(
                    new ArrowPos(Direction.DOWN, 600.0, 600.0)
            ),
            SLOTS, List.of(
                    new ArrowPos(Direction.DOWN, 600.0, 80.0)
            ),
            CAFETERIA, List.of(
                    new ArrowPos(Direction.DOWN, 600.0, 600.0),
                    new ArrowPos(Direction.LEFT, 50.0, 330.0)
            ),
            BATHROOM, List.of(
                    new ArrowPos(Direction.RIGHT, 1150.0, 330.0)
            )
    );
}