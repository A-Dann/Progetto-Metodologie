package it.unicam.cs.mpgc.rpg129547.services;

import static it.unicam.cs.mpgc.rpg129547.config.GameConfig.*;
import it.unicam.cs.mpgc.rpg129547.coreItems.GenericObject;
import it.unicam.cs.mpgc.rpg129547.coreItems.LuckyObject;
import it.unicam.cs.mpgc.rpg129547.models.Inventory;
import it.unicam.cs.mpgc.rpg129547.models.Player;

import java.io.File;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * This manager handles all the information regarding the player currently active in the game.
 */
public class PlayerProfileManager
{
    private Player currentPlayer;

    public PlayerProfileManager() {
        // At startup, if the save folder doesn't exist, create it
        File folder = new File(PLAYER_PROFILES_FOLDER_PATH);
        if (!folder.exists()) {
            boolean success = folder.mkdirs();
            if (!success) {
                System.err.println("[Warning] Failed to create profiles directory! Saves might not work.");
            }
        }
    }

    /**
     * Creates a brand-new XML file for a new player.
     * If the file already exists, it automatically loads it instead.
     */
    public void createNewProfile(String playerId) {
        try {
            File file = ProfileSerializer.getProfileFilePath(playerId);

            if (file.exists()) {
                System.out.println("Profile already exists! Starting loading process...");
                loadPlayerProfile(playerId);
                return;
            }

            // Create an empty XML file using Profile Serializer
            Document document = ProfileSerializer.createNewDocument();

            // Create the main tag: <player id="player_name">
            Element root = document.createElement("player");
            root.setAttribute("id", playerId);
            document.appendChild(root);

            // Fill the file with default starting stats from GameConfig
            root.appendChild(ProfileSerializer.createTextElement(document, "health", String.valueOf(STARTING_HEALTH)));
            root.appendChild(ProfileSerializer.createTextElement(document, "hunger", String.valueOf(STARTING_HUNGER)));
            root.appendChild(ProfileSerializer.createTextElement(document, "thirst", String.valueOf(STARTING_THIRST)));
            root.appendChild(ProfileSerializer.createTextElement(document, "chips", String.valueOf(STARTING_CHIPS)));
            root.appendChild(ProfileSerializer.buildInventoryElement(document, new Inventory()));

            // Tell the Serializer to save everything into the XML file
            ProfileSerializer.writeDocument(document, file);
            System.out.println("New XML profile successfully created for: " + playerId);

            // Loads the newly created player
            loadPlayerProfile(playerId);

        } catch (Exception e) {
            System.err.println("Error while creating the profile!");
            e.printStackTrace();
        }
    }

    /**
     * Reads the XML file, extracts the data, and recreates the Player.
     */
    public void loadPlayerProfile(String playerId) {
        try {
            File file = ProfileSerializer.getProfileFilePath(playerId);

            if (!file.exists()) {
                System.err.println("[Load] Error: The file for '" + playerId + "' does not exist!");
                return;
            }

            // Read the XML file and get the root tag
            Document document = ProfileSerializer.readDocument(file);
            Element root = document.getDocumentElement();

            // Initialize the player session with an empty inventory
            this.currentPlayer = new Player(playerId, new Inventory());

            // 1. Loads items into the inventory
            // Get all <slot> tags and use ItemLoader to reconstruct the actual game objects
            NodeList slots = root.getElementsByTagName("slot");
            for (int i = 0; i < slots.getLength(); i++) {
                Element slot = (Element) slots.item(i);
                String itemName = slot.getAttribute("item_name");

                if (!itemName.isEmpty()) {
                    GenericObject<?> item = ItemLoader.findObjectByName(itemName);
                    if (item != null) {
                        InventoryManager.addObjectToSlot(currentPlayer, item);
                        System.out.println("[Load] Added '" + itemName + "' to inventory.");
                    } else {
                        System.err.println("[Load] Warning: Item '" + itemName + "' not found in database.");
                    }
                }
            }

            // 2. Loads the equipped lucky charm
            // Check if there was an item equipped inside the <equipped_lucky> tag
            Node luckyNode = root.getElementsByTagName("equipped_lucky").item(0);
            if (luckyNode != null) {
                Element equippedLucky = (Element) luckyNode;
                String luckyCharmName = equippedLucky.getAttribute("item_name");

                if (!luckyCharmName.isEmpty()) {
                    GenericObject<?> foundCharm = ItemLoader.findObjectByName(luckyCharmName);
                    if (foundCharm != null) {
                        InventoryManager.addLuckCharm(this.currentPlayer, (LuckyObject) foundCharm);
                        System.out.println("[Load] Equipped lucky charm '" + luckyCharmName + "'.");
                    }
                }
            }

            // 3. Loads stats (Health, Hunger, Thirst, Chips)
            // Read values from the XML. If a tag is missing, use default constants as a fallback
            Node healthNode = root.getElementsByTagName("health").item(0);
            int xmlHealth = (healthNode != null) ? Integer.parseInt(healthNode.getTextContent()) : STARTING_HEALTH;
            HealthManager.setHealth(this.currentPlayer, xmlHealth);

            Node hungerNode = root.getElementsByTagName("hunger").item(0);
            int xmlHunger = (hungerNode != null) ? Integer.parseInt(hungerNode.getTextContent()) : STARTING_HUNGER;
            SurvivalManager.setHunger(this.currentPlayer, xmlHunger);

            Node thirstNode = root.getElementsByTagName("thirst").item(0);
            int xmlThirst = (thirstNode != null) ? Integer.parseInt(thirstNode.getTextContent()) : STARTING_THIRST;
            SurvivalManager.setThirst(this.currentPlayer, xmlThirst);

            Node chipsNode = root.getElementsByTagName("chips").item(0);
            int xmlChips = (chipsNode != null) ? Integer.parseInt(chipsNode.getTextContent()) : STARTING_CHIPS;
            GamblingManager.setChips(this.currentPlayer, xmlChips);

            System.out.println("Profile for \"" + playerId + "\" successfully loaded and synced via Managers!");

        } catch (Exception e) {
            System.err.println("Critical error while loading the profile!");
            e.printStackTrace();
        }
    }

    /**
     * Takes the current player data and overwrites the XML file.
     * This is used to save the game progress.
     */
    public void updatePlayerChanges() {
        if (this.currentPlayer == null) {
            System.err.println("[Save] Error: No active player in RAM to save!");
            return;
        }

        String playerId = this.currentPlayer.getId();

        try {
            File file = ProfileSerializer.getProfileFilePath(playerId);
            Document document = ProfileSerializer.createNewDocument();

            // Create the main structural root for the save file
            Element root = document.createElement("player");
            root.setAttribute("id", playerId);
            document.appendChild(root);

            // Get live values from the Player object in RAM and write them into the XML tags
            root.appendChild(ProfileSerializer.createTextElement(document, "health", String.valueOf(currentPlayer.getHealth())));
            root.appendChild(ProfileSerializer.createTextElement(document, "hunger", String.valueOf(currentPlayer.getHunger())));
            root.appendChild(ProfileSerializer.createTextElement(document, "thirst", String.valueOf(currentPlayer.getThirst())));
            root.appendChild(ProfileSerializer.createTextElement(document, "chips", String.valueOf(currentPlayer.getChips())));
            root.appendChild(ProfileSerializer.buildInventoryElement(document, currentPlayer.getInventory()));

            // Permanently save the updated file to the disk
            ProfileSerializer.writeDocument(document, file);
            System.out.println("[Save] Progress for \"" + currentPlayer.getId() + "\" saved to disk.");

        } catch (Exception e) {
            System.err.println("[Save] Critical error while saving progress!");
            e.printStackTrace();
        }
    }

    /**
     * Saves current progress and unloads the player from RAM.
     * Use this when logging out or returning to the main menu.
     */
    public void clearCurrentProfile() {
        if (this.currentPlayer != null) {
            updatePlayerChanges();
            System.out.println("[Manager] Profile for '" + this.currentPlayer.getId() + "' cleared from RAM.");
            this.currentPlayer = null;
        }
    }

    /**
     * Returns the Player currently active in the game session.
     */
    public Player getCurrentPlayer() {
        return this.currentPlayer;
    }
}