package it.unicam.cs.mpgc.rpg129547.gui.controllers;

import it.unicam.cs.mpgc.rpg129547.config.PathsConfig;
import it.unicam.cs.mpgc.rpg129547.gui.SceneManager;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import it.unicam.cs.mpgc.rpg129547.config.Gender;
import javafx.scene.control.*;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

/**
 * Controller managing the Main Menu interface events (New Game, Continue, Credits, Exit).
 */
public class MainMenuController {

    @FXML private BorderPane mainMenuPane;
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


    @FXML
    public void initialize() {
        InputStream imgStream = getClass().getResourceAsStream(PathsConfig.MAIN_MENU_BG);
        if (imgStream != null) {
            mainMenuPane.setBackground(new Background(new BackgroundImage(
                    new Image(imgStream),
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundPosition.CENTER,
                    new BackgroundSize(100, 100, true, true, true, true)
            )));
        }
    }

    /**
     * Opens a custom character creation modal to collect player name and gender and start a new game.
     */
    @FXML
    private void handleNewGame() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PathsConfig.NEW_GAME_DIALOG_FXML_PATH));
            VBox dialogContent = loader.load();

            javafx.stage.Stage dialogStage = new javafx.stage.Stage();
            dialogStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            dialogStage.initStyle(javafx.stage.StageStyle.UNDECORATED); // Removes Windows/Mac title bar

            if (mainMenuPane.getScene() != null) {
                dialogStage.initOwner(mainMenuPane.getScene().getWindow());
            }

            javafx.scene.Scene scene = new javafx.scene.Scene(dialogContent);
            scene.setFill(javafx.scene.paint.Color.TRANSPARENT); // Transparent background for rounded corners
            dialogStage.setScene(scene);

            // Get component references from FXML
            Button startBtn = (Button) dialogContent.lookup("#startButton");
            Button cancelBtn = (Button) dialogContent.lookup("#cancelButton");
            TextField nameInput = (TextField) dialogContent.lookup("#nameInput");
            RadioButton femaleRadio = (RadioButton) dialogContent.lookup("#femaleRadio");

            // START button
            if (startBtn != null) {
                startBtn.setOnAction(e -> {
                    String playerName = nameInput.getText().trim();
                    if (playerName.isEmpty()) playerName = "John Doe";

                    Gender playerGender = (femaleRadio != null && femaleRadio.isSelected()) ? Gender.FEMALE : Gender.MALE;

                    dialogStage.close(); // Close dialog window
                    sceneManager.startNewGame(playerName, playerGender); // Switch scene
                });
            }

            // CANCEL button
            if (cancelBtn != null) {
                cancelBtn.setOnAction(e -> dialogStage.close());
            }

            dialogStage.showAndWait();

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