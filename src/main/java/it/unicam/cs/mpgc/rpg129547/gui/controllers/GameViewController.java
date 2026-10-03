package it.unicam.cs.mpgc.rpg129547.gui.controllers;

import it.unicam.cs.mpgc.rpg129547.config.Direction;
import it.unicam.cs.mpgc.rpg129547.config.PathsConfig;
import it.unicam.cs.mpgc.rpg129547.config.RoomsConfig;
import it.unicam.cs.mpgc.rpg129547.config.RoomsConfig.RoomData;
import it.unicam.cs.mpgc.rpg129547.config.RoomsConfig.RoomLink;
import it.unicam.cs.mpgc.rpg129547.gui.SceneManager;
import it.unicam.cs.mpgc.rpg129547.interfaces.InitializableController;
import it.unicam.cs.mpgc.rpg129547.models.MapRoom;
import it.unicam.cs.mpgc.rpg129547.models.Player;
import it.unicam.cs.mpgc.rpg129547.services.core.GameStateController;
import it.unicam.cs.mpgc.rpg129547.services.core.MapManager;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.net.URL;
import java.util.EnumMap;
import java.util.Map;

/**
 * Controller managing room rendering, dynamic background graphics switching,
 * HUD status updates (health, hunger, thirst, chips), dynamic mood portrait changes,
 * and directional navigation arrows driven by backend room connectivity.
 */
public class GameViewController implements InitializableController {

    @FXML private ImageView backgroundImageView;
    @FXML private Label dialogueLabel;

    // HUD FXML Bindings
    @FXML private ProgressBar healthBar;
    @FXML private ProgressBar hungerBar;
    @FXML private ProgressBar thirstBar;
    @FXML private Label chipsLabel;
    @FXML private ImageView playerPortraitView;

    // Directional Navigation Buttons
    @FXML private Button btnUp;
    @FXML private Button btnDown;
    @FXML private Button btnLeft;
    @FXML private Button btnRight;

    private final Map<Direction, Button> arrowButtons = new EnumMap<>(Direction.class);
    private SceneManager sceneManager;
    private GameStateController gameStateController;
    private MapRoom currentRoom;

    /**
     * Default no-arg constructor required by JavaFX.
     */
    public GameViewController() {
    }

    /**
     * Saves the managers passed by SceneManager and refreshes the screen.
     *
     * @param sceneManager        Manager used to switch scenes.
     * @param gameStateController Manager tracking the player and game state.
     */
    @Override
    public void init(SceneManager sceneManager, GameStateController gameStateController) {
        this.sceneManager = sceneManager;
        this.gameStateController = gameStateController;

        updateGameState();
    }

    @FXML
    public void initialize() {
        // 1. Map direction enums to FXML button elements
        arrowButtons.put(Direction.UP, btnUp);
        arrowButtons.put(Direction.RIGHT, btnRight);
        arrowButtons.put(Direction.DOWN, btnDown);
        arrowButtons.put(Direction.LEFT, btnLeft);

        // 2. Load the arrow asset and apply directional rotations
        URL iconUrl = getClass().getResource(PathsConfig.NAV_ARROW_ICON_PATH);
        Image arrowImage = (iconUrl != null) ? new Image(iconUrl.toExternalForm()) : null;

        configureArrowButton(btnUp, arrowImage, 0.0);
        configureArrowButton(btnRight, arrowImage, 90.0);
        configureArrowButton(btnDown, arrowImage, 180.0);
        configureArrowButton(btnLeft, arrowImage, 270.0);

        // 3. Attach movement handlers to directional buttons
        arrowButtons.forEach((dir, btn) -> {
            if (btn != null) {
                btn.setOnAction(_ -> moveToDirection(dir));
            }
        });
    }

    /**
     * Opens the custom pause and settings modal dialog.
     */
    @FXML
    private void handleOpenSettings() {
        if (sceneManager != null) {
            sceneManager.navigateTo(PathsConfig.PAUSE_MENU_FXML_PATH);
        }
    }

    /**
     * Sets up graphic assets, icons, and rotation angles for a directional navigation button.
     *
     * @param button        The target JavaFX Button element.
     * @param image         The directional arrow PNG image asset.
     * @param rotationAngle The rotation angle in degrees (0, 90, 180, 270).
     */
    private void configureArrowButton(Button button, Image image, double rotationAngle) {
        if (button == null) {
            return;
        }

        if (image != null) {
            ImageView iconView = new ImageView(image);
            iconView.setFitWidth(48.0);
            iconView.setFitHeight(48.0);
            iconView.setPreserveRatio(true);
            button.setGraphic(iconView);
            button.setText("");
        } else {
            button.setText("▲"); // Fallback text when asset is missing
        }
        button.setRotate(rotationAngle);
        button.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
    }

    /**
     * Fetches current player data from GameStateController,
     * updates the room view and refreshes all player HUD components.
     */
    private void updateGameState() {
        if (gameStateController == null) {
            return;
        }

        Player player = gameStateController.getCurrentPlayer();
        if (player != null) {
            // Load the current bg image
            loadRoom(MapManager.getRoomByName(player.getCurrentRoomName()));

            // Update the player stats
            updatePlayerUI(player);

            // Dynamically select and load portrait image based on player status/mood
            updatePlayerPortrait(player);
        }
    }

    /**
     * Updates all HUD visual elements reflecting the current player stats.
     *
     * @param player The active Player.
     */
    private void updatePlayerUI(Player player) {
        if (player == null) {
            return;
        }

        // Convert 0-100 stat ranges to 0.0-1.0 for JavaFX ProgressBars
        if (healthBar != null) {
            healthBar.setProgress(player.getHealth() / 100.0);
        }
        if (hungerBar != null) {
            hungerBar.setProgress(player.getHunger() / 100.0);
        }
        if (thirstBar != null) {
            thirstBar.setProgress(player.getThirst() / 100.0);
        }

        // Update player chips counter
        if (chipsLabel != null) {
            chipsLabel.setText(String.format("%,d", player.getChips()));
        }
    }

    /**
     * Evaluates the player's physical and financial condition to decide
     * which avatar portrait represents their current mood.
     *
     * @param player The active Player.
     */
    private void updatePlayerPortrait(Player player) {
        if (playerPortraitView == null || player == null) {
            return;
        }

        double healthPct = player.getHealth() / 100.0;
        double hungerPct = player.getHunger() / 100.0;
        double thirstPct = player.getThirst() / 100.0;

        String portraitPath;

        // Determine mood based on critical thresholds or financial wealth
        if (healthPct < 0.25 || hungerPct < 0.20 || thirstPct < 0.20) {
            // Critical condition / suffering
            portraitPath = "/assets/images/player/portrait_critical.png";
        } else if (hungerPct < 0.50 || thirstPct < 0.50) {
            // Exhausted / annoyed / unhappy
            portraitPath = "/assets/images/player/portrait_sad.png";
        } else if (player.getChips() >= 5000) {
            // Wealthy / confident / happy
            portraitPath = "/assets/images/player/portrait_happy.png";
        } else {
            // Default neutral expression
            portraitPath = "/assets/images/player/portrait_normal.png";
        }

        // Load portrait asset with a safe fallback mechanism
        URL portraitUrl = getClass().getResource(portraitPath);
        if (portraitUrl == null) {
            portraitUrl = getClass().getResource("/assets/images/player/portrait_normal.png");
        }

        if (portraitUrl != null) {
            playerPortraitView.setImage(new Image(portraitUrl.toExternalForm()));
        }
    }

    /**
     * Loads the target room, switches the background graphic asset,
     * and refreshes the navigation arrow overlay.
     *
     * @param room The destination MapRoom model instance.
     */
    public void loadRoom(MapRoom room) {
        if (room == null) {
            return;
        }

        this.currentRoom = room;

        // Safely load room background image
        URL imgUrl = getClass().getResource(room.getImagePath());
        if (imgUrl != null) {
            backgroundImageView.setImage(new Image(imgUrl.toExternalForm()));
        } else {
            System.err.println("Failed to locate room asset resource: " + room.getImagePath());
        }

        // Refresh dynamic directional arrows according to room links
        renderDirectionalArrows();

        if (dialogueLabel != null) {
            dialogueLabel.setText(room.getRoomName());
        }
    }

    /**
     * Positions and displays navigation arrows for the current room.
     * Reads direction and coordinate from the currentRoom links to show only the available arrows.
     */
    private void renderDirectionalArrows() {
        if (currentRoom == null) {
            return;
        }

        // 1. Reset: hide all navigation buttons
        arrowButtons.values().forEach(btn -> {
            if (btn != null) {
                btn.setVisible(false);
            }
        });

        // 2. Fetch room configuration graph from RoomsConfig
        RoomData roomData = RoomsConfig.ROOMS_GRAPH.get(currentRoom.getRoomName());
        if (roomData == null || roomData.links() == null) {
            return;
        }

        // 3. Position and show buttons for each available link
        for (RoomLink link : roomData.links()) {
            Button btn = arrowButtons.get(link.direction());
            if (btn != null) {
                btn.setLayoutX(link.x());
                btn.setLayoutY(link.y());
                btn.setVisible(true);
            }
        }
    }

    /**
     * Handles movement logic when a directional arrow button is clicked.
     * Delegates game logic to GameStateController before refreshing the UI.
     *
     * @param dir The Direction associated with the clicked navigation button.
     */
    private void moveToDirection(Direction dir) {
        if (currentRoom == null || gameStateController == null) {
            return;
        }

        // 1. Process room change, stat decay, and random events
        gameStateController.changeRoom(dir);

        // 2. Refresh game view if session is still active
        if (!gameStateController.isGameOver()) {
            updateGameState();
        }
    }
}