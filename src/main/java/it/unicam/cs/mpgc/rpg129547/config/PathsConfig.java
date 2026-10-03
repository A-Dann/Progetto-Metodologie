package it.unicam.cs.mpgc.rpg129547.config;

public class PathsConfig
{
    // ============================================================
    // FILE SYSTEM & FOLDER PATHS
    // ============================================================
    public static final String PLAYER_PROFILES_FOLDER_PATH =
            java.nio.file.Paths.get("saves", "player_profiles").toString();

    // ============================================================
    // INTERNAL RESOURCE PATHS (XML & FXML)
    // ============================================================
    public static final String ITEMS_DATABASE_PATH = "/assets/data/items_database.xml";
    public static final String MAIN_MENU_FXML_PATH = "/MainMenu.fxml";
    public static final String NEW_GAME_DIALOG_FXML_PATH = "/NewGameDialog.fxml";
    public static final String CONTINUE_MENU_FXML_PATH = "/ContinueMenu.fxml";
    public static final String CREDITS_FXML_PATH = "/Credits.fxml";
    public static final String GAME_VIEW_FXML_PATH = "/GameView.fxml";
    public static final String PAUSE_MENU_FXML_PATH = "/PauseMenu.fxml";
    // ============================================================
    // UI ASSET PATHS
    // ============================================================
    public static final String PLAYER_PORTRAITS_PATH = "/assets/images/potraits/";
    public static final String NAV_ARROW_ICON_PATH = "/assets/images/ui/arrow.png";

    // ============================================================
    // ROOM BACKGROUND ASSET PATHS
    // ============================================================
    public static final String MAIN_MENU_BG      = "/assets/images/rooms/main_menu.jpg";
    public static final String ROOM_EXIT_BG      = "/assets/images/rooms/exit.jpg";
    public static final String ROOM_LOBBY_BG     = "/assets/images/rooms/lobby.jpg";
    public static final String ROOM_GAMES_BG     = "/assets/images/rooms/games_area.jpg";
    public static final String ROOM_TABLES_BG    = "/assets/images/rooms/table_games.jpg";
    public static final String ROOM_SLOTS_BG     = "/assets/images/rooms/slots_room.jpg";
    public static final String ROOM_CAFETERIA_BG = "/assets/images/rooms/cafeteria.jpg";
    public static final String ROOM_BATHROOM_BG  = "/assets/images/rooms/bathroom.jpg";
}

