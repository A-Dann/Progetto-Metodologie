package it.unicam.cs.mpgc.rpg129547.gui.controllers;

import it.unicam.cs.mpgc.rpg129547.config.PathsConfig;
import it.unicam.cs.mpgc.rpg129547.gui.SceneManager;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextInputDialog;

import java.util.Optional;

/**
 * Controller managing the Main Menu interface events (New Game, Continue, Credits, Exit).
 */
public class MainMenuController {

    @FXML private Button newGameButton;
    @FXML private Button continueButton;
    @FXML private Button creditsButton;
    @FXML private Button exitButton;

    private final SceneManager sceneManager;

    /**
     * Dependency-injected constructor invoked by SceneManager ControllerFactory.
     *
     * @param sceneManager Central view navigation manager.
     */
    public MainMenuController(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
    }

    /**
     * Prompts the user for a player name and initiates a new game session.
     */
    @FXML
    private void handleNewGame() {
        TextInputDialog nameDialog = new TextInputDialog("John Doe");
        nameDialog.setTitle("Creating Player Profile");
        nameDialog.setHeaderText("New Game");
        nameDialog.setContentText("Select your name: ");

        Optional<String> result = nameDialog.showAndWait();

        if (result.isPresent()) {
            String playerName = result.get().trim();
            if (playerName.isEmpty()) {
                playerName = "John Doe";
            }
            sceneManager.startNewGame(playerName);
        }
    }

    /**
     * Navigates to the save selection menu (ContinueMenu.fxml).
     */
    @FXML
    private void handleContinue() {
        sceneManager.navigateTo(PathsConfig.CONTINUE_MENU_FXML_PATH);
    }

    /**
     * Navigates to the credits screen (Credits.fxml).
     */
    @FXML
    private void handleCredits() {
        sceneManager.navigateTo(PathsConfig.CREDITS_FXML_PATH);
    }

    /**
     * Gracefully terminates the application.
     */
    @FXML
    private void handleExit() {
        Platform.exit();
        System.exit(0);
    }
}