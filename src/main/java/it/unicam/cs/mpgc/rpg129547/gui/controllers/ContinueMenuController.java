package it.unicam.cs.mpgc.rpg129547.gui.controllers;

import it.unicam.cs.mpgc.rpg129547.gui.SceneManager;
import it.unicam.cs.mpgc.rpg129547.services.core.GameStateController;
import it.unicam.cs.mpgc.rpg129547.services.persistence.PlayerProfileManager;
import it.unicam.cs.mpgc.rpg129547.services.persistence.SavePreview;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.util.List;

/**
 * Controller managing the save selection menu, displaying player save profiles,
 * and initiating session restoration via SceneManager.
 */
public class ContinueMenuController {

    private static final String CARD_IDLE_STYLE = "-fx-background-color: #262626; -fx-background-radius: 5; -fx-cursor: hand;";
    private static final String CARD_HOVER_STYLE = "-fx-background-color: #333333; -fx-background-radius: 5; -fx-cursor: hand;";
    private static final String LOAD_BTN_ENABLED_STYLE = "-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-background-radius: 5; -fx-font-size: 20px; -fx-font-weight: bold; -fx-cursor: hand;";

    @FXML private VBox leftDetailsPane;
    @FXML private VBox saveCardsContainer;
    @FXML private Label detailTitleLabel;
    @FXML private Label detailBodyLabel;
    @FXML private Button loadGameButton;

    private final SceneManager sceneManager;
    private final GameStateController gameStateController;
    private SavePreview selectedSave;

    /**
     * Dependency-injected constructor invoked by SceneManager ControllerFactory.
     *
     * @param sceneManager        Central view navigation manager.
     * @param gameStateController Core session and player state manager.
     */
    public ContinueMenuController(SceneManager sceneManager, GameStateController gameStateController) {
        this.sceneManager = sceneManager;
        this.gameStateController = gameStateController;
    }

    @FXML
    public void initialize() {
        if (loadGameButton != null) {
            loadGameButton.setDisable(true);
        }
        populateSaveList();
    }

    /**
     * Loads the selected save game profile and switches to the main game view.
     */
    @FXML
    public void handleLoadGame() {
        if (selectedSave != null) {
            sceneManager.loadExistingGame(selectedSave.id());
        }
    }

    /**
     * Navigates back to the main menu screen.
     */
    @FXML
    public void handleBack() {
        sceneManager.showMainMenu();
    }

    /**
     * Reads all existing save previews from persistence and renders save card items.
     */
    private void populateSaveList() {
        saveCardsContainer.getChildren().clear();
        List<SavePreview> saves = PlayerProfileManager.getAllSavePreviews();

        if (saves.isEmpty()) {
            renderEmptySaveMessage();
            return;
        }

        for (SavePreview save : saves) {
            VBox saveCard = createSaveCard(save);
            saveCardsContainer.getChildren().add(saveCard);
        }
    }

    /**
     * Renders placeholder text when no save profiles exist.
     */
    private void renderEmptySaveMessage() {
        Text noSavesText = new Text("No save files found.");
        noSavesText.setFont(Font.font("Arial", 16));
        noSavesText.setFill(Color.DARKGRAY);
        saveCardsContainer.getChildren().add(noSavesText);
    }

    /**
     * Constructs an interactive visual card component representing a save profile.
     *
     * @param save Target SavePreview record.
     * @return Configured VBox container node.
     */
    private VBox createSaveCard(SavePreview save) {
        VBox saveCard = new VBox(5);
        saveCard.setPadding(new Insets(15));
        saveCard.setStyle(CARD_IDLE_STYLE);

        Text cardTitle = new Text(save.name());
        cardTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        cardTitle.setFill(Color.WHITE);

        Text cardSub = new Text("ID: " + save.id() + " | Chips: " + save.chips());
        cardSub.setFont(Font.font("Arial", 12));
        cardSub.setFill(Color.GRAY);

        saveCard.getChildren().addAll(cardTitle, cardSub);

        // Selection event listener
        saveCard.setOnMouseClicked(event -> showDetails(save));

        // Hover visual effects
        saveCard.setOnMouseEntered(e -> saveCard.setStyle(CARD_HOVER_STYLE));
        saveCard.setOnMouseExited(e -> saveCard.setStyle(CARD_IDLE_STYLE));

        return saveCard;
    }

    /**
     * Updates details pane and enables load button for the selected save profile.
     *
     * @param save The clicked SavePreview profile.
     */
    private void showDetails(SavePreview save) {
        this.selectedSave = save;

        // Header Title
        detailTitleLabel.setText(save.name().toUpperCase());
        detailTitleLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        // Body Details
        String detailsText = String.format("Profile Identifier: %s\n\nWallet Balance: %d Chips", save.id(), save.chips());
        detailBodyLabel.setText(detailsText);
        detailBodyLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #d3d3d3;");

        // Enable Load Game Button
        if (loadGameButton != null) {
            loadGameButton.setDisable(false);
            loadGameButton.setStyle(LOAD_BTN_ENABLED_STYLE);
        }
    }
}