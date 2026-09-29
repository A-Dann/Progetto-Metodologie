package it.unicam.cs.mpgc.rpg129547.gui.controllers;

import it.unicam.cs.mpgc.rpg129547.config.Direction;
import it.unicam.cs.mpgc.rpg129547.config.PathsConfig;
import it.unicam.cs.mpgc.rpg129547.config.RoomsConfig;
import it.unicam.cs.mpgc.rpg129547.config.RoomsConfig.ArrowPos;
import it.unicam.cs.mpgc.rpg129547.gui.SceneManager;
import it.unicam.cs.mpgc.rpg129547.models.MapRoom;
import it.unicam.cs.mpgc.rpg129547.models.Player;
import it.unicam.cs.mpgc.rpg129547.services.core.GameStateController;
import it.unicam.cs.mpgc.rpg129547.services.core.MapManager;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

import java.io.InputStream;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Controller managing room rendering, dynamic background graphics switching,
 * and directional arrow button positioning driven by backend room connectivity.
 */
public class GameViewController {

    @FXML private ImageView backgroundImageView;
    @FXML private Pane hotspotsContainer;
    @FXML private Label dialogueLabel;

    @FXML private Button btnUp;
    @FXML private Button btnDown;
    @FXML private Button btnLeft;
    @FXML private Button btnRight;

    private final Map<Direction, Button> arrowButtons = new EnumMap<>(Direction.class);
    private final SceneManager sceneManager;
    private final GameStateController gameStateController;
    private MapRoom currentRoom;

    /**
     * Dependency-injected constructor aligned with SceneManager ControllerFactory.
     *
     * @param sceneManager        The central UI navigation manager.
     * @param gameStateController Core session and player state manager.
     */
    public GameViewController(SceneManager sceneManager, GameStateController gameStateController) {
        this.sceneManager = sceneManager;
        this.gameStateController = gameStateController;
    }

    @FXML
    public void initialize() {
        // 1. Map direction enums to FXML button elements
        arrowButtons.put(Direction.UP, btnUp);
        arrowButtons.put(Direction.RIGHT, btnRight);
        arrowButtons.put(Direction.DOWN, btnDown);
        arrowButtons.put(Direction.LEFT, btnLeft);

        // 2. Load the arrow asset and apply directional rotations
        InputStream iconStream = getClass().getResourceAsStream(PathsConfig.NAV_ARROW_ICON_PATH);
        Image arrowImage = (iconStream != null) ? new Image(iconStream) : null;

        configureArrowButton(btnUp, arrowImage, 0.0);
        configureArrowButton(btnRight, arrowImage, 90.0);
        configureArrowButton(btnDown, arrowImage, 180.0);
        configureArrowButton(btnLeft, arrowImage, 270.0);

        // 3. Attach movement handlers to directional buttons
        arrowButtons.forEach((dir, btn) -> {
            if (btn != null) {
                btn.setOnAction(e -> moveToDirection(dir));
            }
        });

        // 4. Load current room
        refreshCurrentRoom();
    }

    /**
     * Sets up graphic assets, icons, and rotation angles for an arrow button.
     *
     * @param button        The target JavaFX Button element.
     * @param image         The single directional arrow PNG image asset.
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
            button.setText("▲"); // Fallback text when asset is absent
        }
        button.setRotate(rotationAngle);
        button.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
    }

    /**
     * Reads player location from GameStateController and loads the corresponding room.
     */
    private void refreshCurrentRoom() {
        String currentRoomName = gameStateController.getCurrentPlayer().getCurrentRoomName();
        loadRoom(MapManager.getRoomByName(currentRoomName));
    }

    /**
     * Loads the target room, switches the background graphic asset,
     * and refreshes the navigation arrow overlay.
     *
     * @param room The destination MapRoom instance.
     */
    public void loadRoom(MapRoom room) {
        if (room == null) {
            return;
        }

        this.currentRoom = room;

        // Safely load room background image
        InputStream imgStream = getClass().getResourceAsStream(room.getImagePath());
        if (imgStream != null) {
            backgroundImageView.setImage(new Image(imgStream));
        } else {
            System.err.println("Failed to locate room asset resource: " + room.getImagePath());
        }

        // Refresh dynamic directional arrows according to room connectivity
        renderDirectionalArrows();

        if (dialogueLabel != null) {
            dialogueLabel.setText(room.getRoomName());
        }
    }

    /**
     * Evaluates connected rooms against coordinate registries
     * to position, rotate, and toggle visibility for active arrow buttons.
     */
    private void renderDirectionalArrows() {
        if (currentRoom == null) {
            return;
        }

        // 1. Reset: Hide all navigation arrow buttons
        arrowButtons.values().forEach(btn -> {
            if (btn != null) {
                btn.setVisible(false);
            }
        });

        // 2. Retrieve active connected rooms and coordinate mappings for current room
        Map<Direction, MapRoom> connections = currentRoom.getConnectedRooms();
        List<ArrowPos> positions = RoomsConfig.ROOM_ARROW_POSITIONS.get(currentRoom.getRoomName());

        if (positions == null || connections == null) {
            return;
        }

        // 3. Position and display arrows only for existing directional room links
        for (ArrowPos pos : positions) {
            Direction dir = pos.direction();
            if (connections.containsKey(dir)) {
                Button btn = arrowButtons.get(dir);
                if (btn != null) {
                    btn.setLayoutX(pos.x());
                    btn.setLayoutY(pos.y());
                    btn.setVisible(true);
                }
            }
        }
    }

    /**
     * Handles navigation when a directional arrow is clicked.
     * Delegates all logic to the GameStateController before updating the UI state.
     *
     * @param dir The Direction associated with the clicked arrow button.
     */
    private void moveToDirection(Direction dir) {
        if (currentRoom == null || gameStateController == null) {
            return;
        }

        // 1. Delegate movement, survival costs, and event handling to the core
        gameStateController.changeRoom(dir);

        // 2. Reload room view only if active game session is still ongoing
        if (!gameStateController.isGameOver()) {
            refreshCurrentRoom();
        }
    }
}