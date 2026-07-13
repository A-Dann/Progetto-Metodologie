package it.unicam.cs.mpgc.rpg129547.gui;

import it.unicam.cs.mpgc.rpg129547.services.core.GameStateController;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;
import java.io.IOException;

/**
 * Manages UI scene transitions and persistence layouts within the application.
 */
public class SceneManager {
    private final BorderPane rootLayout;
    private final GameStateController gameStateController;

    // Centralized base resolution
    private static final double WIDTH = 1280;
    private static final double HEIGHT = 720;

    public SceneManager(BorderPane rootLayout) {
        this.rootLayout = rootLayout;
        this.gameStateController = new GameStateController();
    }

    /**
     * Loads and displays the main menu view.
     */
    public void showMainMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/MainMenu.fxml"));
            loader.setControllerFactory(type -> {
                if (type == MainMenuController.class) {
                    return new MainMenuController(this);
                }
                try {
                    return type.getDeclaredConstructor().newInstance();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });

            Parent menuView = loader.load();
            rootLayout.setCenter(menuView);
        } catch (IOException e) {
            System.err.println("Error loading the Main Menu!");
            e.printStackTrace();
        }
    }

    public void startNewGame(String playerName){
        gameStateController.startNewGame(playerName);
    }

    /**
     * Displays the "Continue Game" menu with a split layout:
     * Detailed preview on the left, interactive real save list on the right.
     */
    public void showContinueMenu() {
        // Main horizontal split container
        HBox splitLayout = new HBox(20);
        splitLayout.setStyle("-fx-background-color: #121212;");
        splitLayout.setPadding(new Insets(40));
        splitLayout.setPrefSize(WIDTH, HEIGHT);

        // --- LEFT SIDE: Detailed Preview & Confirmation ---
        VBox leftDetailsPane = new VBox(25);
        leftDetailsPane.setAlignment(Pos.CENTER);
        leftDetailsPane.setStyle("-fx-background-color: #1a1a1a; -fx-background-radius: 10;");
        leftDetailsPane.setPadding(new Insets(30));
        HBox.setHgrow(leftDetailsPane, javafx.scene.layout.Priority.ALWAYS);

        // Placeholder text when no game is selected
        Text noSelectionText = new Text("Select a playthrough from the list to preview details");
        noSelectionText.setFont(Font.font("Arial", FontPosture.ITALIC, 18));
        noSelectionText.setFill(Color.GRAY);
        noSelectionText.setWrappingWidth(400);
        noSelectionText.setTextAlignment(TextAlignment.CENTER);
        leftDetailsPane.getChildren().add(noSelectionText);

        // Action button (disabled by default until a save card is clicked)
        javafx.scene.control.Button launchGameButton = new javafx.scene.control.Button("LOAD GAME");
        launchGameButton.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        launchGameButton.setStyle("-fx-background-color: #333; -fx-text-fill: #888; -fx-background-radius: 5;");
        launchGameButton.setDisable(true);
        launchGameButton.setPrefWidth(300);
        leftDetailsPane.getChildren().add(launchGameButton);

        // --- RIGHT SIDE: List of Existing Matches ---
        VBox rightListPane = new VBox(15);
        rightListPane.setPrefWidth(450);
        rightListPane.setAlignment(Pos.TOP_CENTER);
        rightListPane.setStyle("-fx-background-color: #1a1a1a; -fx-background-radius: 10;");
        rightListPane.setPadding(new Insets(20));

        Text listTitle = new Text("EXISTING MATCHES");
        listTitle.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        listTitle.setFill(Color.LIGHTGRAY);
        rightListPane.getChildren().add(listTitle);

        // ScrollPane enclosure to safely handle long lists of save files
        javafx.scene.control.ScrollPane scrollPane = new javafx.scene.control.ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #1a1a1a; -fx-border-color: transparent; -fx-background-color: transparent;");

        VBox saveCardsContainer = new VBox(10);
        saveCardsContainer.setStyle("-fx-background-color: #1a1a1a;");

        // Fetch real data from the disk via the PlayerProfileManager
        java.util.List<it.unicam.cs.mpgc.rpg129547.services.persistence.SavePreview> saves =
                it.unicam.cs.mpgc.rpg129547.services.persistence.PlayerProfileManager.getAllSavePreviews();

        if (saves.isEmpty()) {
            Text noSavesText = new Text("No save files found.");
            noSavesText.setFont(Font.font("Arial", 16));
            noSavesText.setFill(Color.DARKGRAY);
            saveCardsContainer.getChildren().add(noSavesText);
        } else {
            for (it.unicam.cs.mpgc.rpg129547.services.persistence.SavePreview save : saves) {
                // Visual Card structure for each save file
                VBox saveCard = new VBox(5);
                saveCard.setPadding(new Insets(15));
                saveCard.setStyle("-fx-background-color: #262626; -fx-background-radius: 5; -fx-cursor: hand;");

                Text cardTitle = new Text(save.name());
                cardTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
                cardTitle.setFill(Color.WHITE);

                Text cardSub = new Text("ID: " + save.id() + " | Chips: " + save.chips());
                cardSub.setFont(Font.font("Arial", 12));
                cardSub.setFill(Color.GRAY);

                saveCard.getChildren().addAll(cardTitle, cardSub);

                // Interaction logic on Selection
                saveCard.setOnMouseClicked(event -> {
                    leftDetailsPane.getChildren().clear();

                    Text detailTitle = new Text(save.name().toUpperCase());
                    detailTitle.setFont(Font.font("Arial", FontWeight.BOLD, 28));
                    detailTitle.setFill(Color.WHITE);

                    String detailsTemplate = String.format("Profile Identifier: %s\n\nWallet Balance: %d Chips", save.id(), save.chips());
                    Text detailBody = new Text(detailsTemplate);
                    detailBody.setFont(Font.font("Arial", 18));
                    detailBody.setFill(Color.LIGHTGRAY);
                    detailBody.setWrappingWidth(450);
                    detailBody.setTextAlignment(TextAlignment.CENTER);

                    // Activate and color code the load button dynamically
                    launchGameButton.setDisable(false);
                    launchGameButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-background-radius: 5; -fx-cursor: hand;");
                    launchGameButton.setOnAction(e -> {
                        System.out.println("[Menu] Requesting load for profile ID: " + save.id());
                        // TODO: Bind your actual world/state engine loading procedure here:
                        // it.unicam.cs.mpgc.rpg129547.models.Player p = PlayerProfileManager.loadPlayerProfile(save.id());
                    });

                    leftDetailsPane.getChildren().addAll(detailTitle, detailBody, launchGameButton);
                });

                // Visual feedback on Hover
                saveCard.setOnMouseEntered(e -> saveCard.setStyle("-fx-background-color: #333333; -fx-background-radius: 5; -fx-cursor: hand;"));
                saveCard.setOnMouseExited(e -> saveCard.setStyle("-fx-background-color: #262626; -fx-background-radius: 5;"));

                saveCardsContainer.getChildren().add(saveCard);
            }
        }

        scrollPane.setContent(saveCardsContainer);
        rightListPane.getChildren().add(scrollPane);

        // Dynamic Layout mapping
        splitLayout.getChildren().addAll(leftDetailsPane, rightListPane);
        rootLayout.setCenter(splitLayout);
    }

    /**
     * Builds and plays the interactive credit roll scene.
     */
    public void showCredits() {
        // Base container setup
        AnchorPane rootCreditsPane = new AnchorPane();
        rootCreditsPane.setStyle("-fx-background-color: black;");
        rootCreditsPane.setPrefSize(WIDTH, HEIGHT);

        // Safe clipping mask to keep scrolling text contained within boundaries
        Rectangle clip = new Rectangle(WIDTH, HEIGHT);
        rootCreditsPane.setClip(clip);

        // Main vertical container for all credit blocks and text elements
        VBox textContainer = new VBox(0);
        textContainer.setAlignment(Pos.CENTER);

        // Populate staff credits
        addCreditBlock(textContainer, "GAME DIRECTOR", "Adriano D'Annunzio");
        addCreditBlock(textContainer, "LEAD PROGRAMMER", "Adriano D'Annunzio");
        addCreditBlock(textContainer, "GRAPHIC DESIGNER", "Adriano D'Annunzio");
        addCreditBlock(textContainer, "LEVEL DESIGNER", "Adriano D'Annunzio");
        addCreditBlock(textContainer, "SOUND ENGINEER", "Adriano D'Annunzio");
        addCreditBlock(textContainer, "QUALITY ASSURANCE", "Adriano D'Annunzio");
        addCreditBlock(textContainer, "THE GUY WHO MADE THIS CREDIT SCENE", "Adriano D'Annunzio");
        addCreditBlock(textContainer, "SPECIAL THANKS TO", "Adriano D'Annunzio and his other several personalities");

        // Game Dedication Block
        Text dedicationText = new Text("This game is dedicated to all those people who pour their hearts into creating new and unique personal projects, who don't care if their creations are never made public, but who still strive every day to turn their dreams into reality.\n\nAnd deep deep down... also to those who just don't have the patience to sit through the credits.");
        dedicationText.setFont(Font.font("Arial", FontPosture.ITALIC, 22));
        dedicationText.setFill(Color.LIGHTGRAY);
        dedicationText.setTextAlignment(TextAlignment.CENTER);
        dedicationText.setWrappingWidth(900.0);
        VBox.setMargin(dedicationText, new Insets(200, 0, 0, 0));
        textContainer.getChildren().add(dedicationText);

        // First dynamic final thanks text
        Text finalThanksText = new Text("Thank you for everything.");
        finalThanksText.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        finalThanksText.setFill(Color.WHITE);
        finalThanksText.setTextAlignment(TextAlignment.CENTER);
        VBox.setMargin(finalThanksText, new Insets(650, 0, 0, 0));
        textContainer.getChildren().add(finalThanksText);

        // The ultimate delayed whisper ("truly...")
        Text trulyText = new Text("truly...");
        trulyText.setFont(Font.font("Arial", FontPosture.ITALIC, 20));
        trulyText.setFill(Color.GRAY);
        trulyText.setTextAlignment(TextAlignment.CENTER);
        VBox.setMargin(trulyText, new Insets(650, 0, 0, 0));
        textContainer.getChildren().add(trulyText);

        // Expand VBox horizontally to maintain proper alignment
        AnchorPane.setLeftAnchor(textContainer, 0.0);
        AnchorPane.setRightAnchor(textContainer, 0.0);

        // Static overlay warning/instruction text
        Text instructionText = new Text("Click to scroll faster");
        instructionText.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        instructionText.setFill(Color.GRAY);
        AnchorPane.setTopAnchor(instructionText, 40.0);
        AnchorPane.setLeftAnchor(instructionText, 40.0);

        rootCreditsPane.getChildren().addAll(textContainer, instructionText);

        // Animation Engine Configuration
        final int[] scrollDirection = {1}; // 1 = Normal Scroll Up, -1 = Troll Rewind Down
        Timeline timeline = new Timeline();

        KeyFrame keyFrame = new KeyFrame(Duration.millis(10), event -> {
            double currentSpeed = (scrollDirection[0] == 1) ? 0.5 : 2.0;
            textContainer.setTranslateY(textContainer.getTranslateY() - (currentSpeed * scrollDirection[0]));

            if (scrollDirection[0] == 1) {
                // Calculate precise layout location where the last word "truly..." ends
                double trulyBottomOffset = trulyText.getBoundsInParent().getMaxY();

                // Switch scene seamlessly the exact instant the final word disappears off-screen
                if (textContainer.getTranslateY() + trulyBottomOffset < 0) {
                    timeline.stop();
                    showMainMenu();
                }
            }

            // Hard clamp at baseline to prevent the credits from scrolling down infinitely
            if (scrollDirection[0] == -1 && textContainer.getTranslateY() > HEIGHT) {
                textContainer.setTranslateY(HEIGHT);
            }
        });

        timeline.getKeyFrames().add(keyFrame);
        timeline.setCycleCount(Timeline.INDEFINITE);

        // Mouse Events handling the interactive reverse-troll behavior
        rootCreditsPane.setOnMousePressed(event -> {
            scrollDirection[0] = -1;
            instructionText.setText("Seriously, can't you just wait?");
            instructionText.setFill(Color.RED);
        });

        rootCreditsPane.setOnMouseReleased(event -> {
            scrollDirection[0] = 1;
            instructionText.setText("Click to scroll faster");
            instructionText.setFill(Color.GRAY);
        });

        // Initialize display and start the timeline from the screen bottom
        rootLayout.setCenter(rootCreditsPane);
        textContainer.setTranslateY(HEIGHT);
        timeline.play();
    }

    /**
     * Helper method to generate uniform, spaced out structural credit blocks.
     */
    private void addCreditBlock(VBox mainContainer, String role, String name) {
        VBox block = new VBox(15);
        block.setAlignment(Pos.CENTER);
        VBox.setMargin(block, new Insets(0, 0, 45, 0));

        Text roleText = new Text(role);
        roleText.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        roleText.setFill(Color.DARKGRAY);

        Text nameText = new Text(name);
        nameText.setFont(Font.font("Arial", 24));
        nameText.setFill(Color.WHITE);

        block.getChildren().addAll(roleText, nameText);
        mainContainer.getChildren().add(block);
    }
}