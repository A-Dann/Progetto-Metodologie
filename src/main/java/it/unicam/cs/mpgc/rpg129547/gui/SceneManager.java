package it.unicam.cs.mpgc.rpg129547.gui;

import it.unicam.cs.mpgc.rpg129547.config.Gender;
import it.unicam.cs.mpgc.rpg129547.config.PathsConfig;
import it.unicam.cs.mpgc.rpg129547.gui.controllers.ContinueMenuController;
import it.unicam.cs.mpgc.rpg129547.gui.controllers.CreditsController;
import it.unicam.cs.mpgc.rpg129547.gui.controllers.GameViewController;
import it.unicam.cs.mpgc.rpg129547.gui.controllers.MainMenuController;
import it.unicam.cs.mpgc.rpg129547.services.core.GameStateController;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Centralized scene navigator managing FXML view switching and controller dependency injection.
 */
public class SceneManager {

    private final Stage primaryStage;
    private final BorderPane rootLayout;
    private final GameStateController gameStateController;

    /**
     * Initializes the SceneManager with the primary stage and root layout container.
     *
     * @param primaryStage The main application JavaFX stage window.
     * @param rootLayout   The root BorderPane layout container.
     */
    public SceneManager(Stage primaryStage, BorderPane rootLayout) {
        this.primaryStage = primaryStage;
        this.rootLayout = rootLayout;
        this.gameStateController = new GameStateController();
    }

    /**
     * Generic view navigation method loading FXML resources and embedding them into the root layout center.
     *
     * @param fxmlPath The path to the target FXML resource.
     */
    public void navigateTo(String fxmlPath) {
        rootLayout.setBottom(null);
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));

            // Custom ControllerFactory injecting required dependencies
            loader.setControllerFactory(this::createController);

            Parent view = loader.load();
            rootLayout.setCenter(view);
        } catch (IOException e) {
            System.err.println("Error while loading view resource: " + fxmlPath);
            e.printStackTrace();
        }
    }

    /**
     * Custom Factory providing dependency-injected controller instances.
     *
     * @param controllerClass Target controller class requested by FXMLLoader.
     * @return Instantiated controller populated with required dependencies.
     */
    private Object createController(Class<?> controllerClass) {
        if (controllerClass == MainMenuController.class) {
            return new MainMenuController(this);
        } else if (controllerClass == ContinueMenuController.class) {
            return new ContinueMenuController(this, gameStateController);
        } else if (controllerClass == CreditsController.class) {
            return new CreditsController(this);
        } else if (controllerClass == GameViewController.class) {
            return new GameViewController(this, gameStateController);
        }

        // Fallback: Default constructor instantiation
        try {
            return controllerClass.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("Failed to instantiate controller class: " + controllerClass.getName(), e);
        }
    }

    /**
     * Starts a new game session with player registration and switches to the main game view.
     *
     * @param playerName    The name chosen for the player character.
     * @param playerGender  The gender chosen for the player character.
     */
    public void startNewGame(String playerName, Gender playerGender) {
        gameStateController.startNewGame(playerName, playerGender);
        navigateTo(PathsConfig.GAME_VIEW_FXML_PATH);
    }

    /**
     * Loads an existing saved game session by player ID and switches to the main game view.
     *
     * @param playerId The unique ID of the saved player profile.
     */
    public void loadExistingGame(String playerId) {
        gameStateController.loadGame(playerId);

        // Swaps to the game view only if player loading succeeded and player is alive
        if (gameStateController.getCurrentPlayer() != null && !gameStateController.isGameOver()) {
            navigateTo(PathsConfig.GAME_VIEW_FXML_PATH);
        }
    }

    /**
     * Displays the main menu screen.
     */
    public void showMainMenu() {
        navigateTo(PathsConfig.MAIN_MENU_FXML_PATH);
    }

    public BorderPane getRootLayout() {
        return rootLayout;
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }
}