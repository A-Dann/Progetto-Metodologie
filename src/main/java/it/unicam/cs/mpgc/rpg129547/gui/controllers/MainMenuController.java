package it.unicam.cs.mpgc.rpg129547.gui.controllers;

import it.unicam.cs.mpgc.rpg129547.config.PathsConfig;
import it.unicam.cs.mpgc.rpg129547.gui.SceneManager;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.VBox;
import it.unicam.cs.mpgc.rpg129547.config.Gender;
import javafx.geometry.Insets;
import javafx.scene.control.*;

import java.io.IOException;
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
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PathsConfig.NEW_GAME_DIALOG_FXML_PATH));
            VBox dialogContent = loader.load();

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("New Game");
            dialog.setHeaderText("Create Your Character");
            dialog.getDialogPane().setContent(dialogContent);

            ButtonType startButtonType = new ButtonType("Start", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(startButtonType, ButtonType.CANCEL);

            Optional<ButtonType> result = dialog.showAndWait();

            if (result.isPresent() && result.get() == startButtonType) {
                TextField nameInput = (TextField) dialogContent.lookup("#nameInput");
                RadioButton femaleRadio = (RadioButton) dialogContent.lookup("#femaleRadio");

                String playerName = nameInput.getText().trim();
                if (playerName.isEmpty()) playerName = "John Doe";

                Gender playerGender = femaleRadio.isSelected() ? Gender.FEMALE : Gender.MALE;

                sceneManager.startNewGame(playerName, playerGender);
            }
        } catch (IOException e) {
            e.printStackTrace();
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