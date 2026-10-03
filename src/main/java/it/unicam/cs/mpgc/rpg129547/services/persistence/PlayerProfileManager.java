package it.unicam.cs.mpgc.rpg129547.services.persistence;

import static it.unicam.cs.mpgc.rpg129547.config.PathsConfig.PLAYER_PROFILES_FOLDER_PATH;
import static it.unicam.cs.mpgc.rpg129547.config.PlayerConfig.*;
import static it.unicam.cs.mpgc.rpg129547.config.RoomsConfig.*;

import it.unicam.cs.mpgc.rpg129547.config.Gender;
import it.unicam.cs.mpgc.rpg129547.models.items.GenericObject;
import it.unicam.cs.mpgc.rpg129547.models.items.LuckyCharm;
import it.unicam.cs.mpgc.rpg129547.models.Inventory;
import it.unicam.cs.mpgc.rpg129547.models.Player;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import it.unicam.cs.mpgc.rpg129547.services.inventory.InventoryManager;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Utility class that handles player profile persistence via XML.
 * This class is stateless and operates through static methods.
 */
public final class PlayerProfileManager
{
    // Static initializer block
    static {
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
     * Private constructor to prevent instantiation of this utility class.
     */
    private PlayerProfileManager() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated.");
    }

    /**
     * Creates a new XML save file on disk with default starting stats.
     * Automatically loads and returns the newly created player profile.
     *
     * @param playerName    The name of the new player character.
     * @param gender        The gender of the new player character.
     * @return The newly created Player, or null if creation fails.
     */
    public static Player createNewProfile(String playerName, Gender gender) {
        try {
            Player player = new Player.Builder()
                    .name(playerName)
                    .gender(gender)
                    .build();

            File file = XMLUtil.getProfileFilePath(player.getId());

            // Create an empty XML file using Profile Serializer
            Document document = XMLUtil.createNewDocument();

            // Create the main tag: <player id="player_name">
            Element root = document.createElement("player");
            root.setAttribute("id", player.getId());
            document.appendChild(root);

            // Fill the file with default starting stats from GameConfig
            root.appendChild(XMLUtil.createTextElement(document, "name", playerName));
            root.appendChild(XMLUtil.createTextElement(document, "gender", player.getGender().name()));
            root.appendChild(XMLUtil.createTextElement(document, "health", String.valueOf(STARTING_HEALTH)));
            root.appendChild(XMLUtil.createTextElement(document, "hunger", String.valueOf(STARTING_HUNGER)));
            root.appendChild(XMLUtil.createTextElement(document, "thirst", String.valueOf(STARTING_THIRST)));
            root.appendChild(XMLUtil.createTextElement(document, "chips", String.valueOf(STARTING_CHIPS)));
            root.appendChild(XMLUtil.createTextElement(document, "current_room", player.getCurrentRoomName()));

            // TODO: Move this property to a dedicated WorldSave system in the future.
            // It is currently stored here as it's the only persistent global state that doesn't strictly belong to the player model.
            root.appendChild(XMLUtil.createTextElement(document, "shady_guy_room", ""));

            root.appendChild(XMLUtil.buildStatesElement(document, Set.of()));
            root.appendChild(XMLUtil.buildInventoryElement(document, new Inventory()));

            // Tell the Serializer to save everything into the XML file
            XMLUtil.writeDocument(document, file);
            System.out.println("New XML profile successfully created for: " + playerName);

            // Loads the newly created player
            return loadPlayerProfile(player.getId());

        } catch (Exception e) {
            System.err.println("Error while creating the profile!");
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Reads the XML profile that has the same playerID, parses its data nodes,
     * and reconstructs the Player instance.
     *
     * @param playerId The unique profile identifier matching the filename.
     * @return The fully populated Player instance, or null if the file is missing or corrupted.
     */
    public static Player loadPlayerProfile(String playerId) {
        try {
            File file = XMLUtil.getProfileFilePath(playerId);

            if (!file.exists()) {
                System.err.println("[Load] Error: The file for '" + playerId + "' does not exist!");
                return null;
            }

            // Read the XML file and get the root tag
            Document document = XMLUtil.readDocument(file);
            Element root = document.getDocumentElement();

            // 1. Extract raw data from XML tags before instantiation
            Node nameNode = root.getElementsByTagName("name").item(0);
            String playerName = (nameNode != null) ? nameNode.getTextContent() : "Unknown";

            Node genderNode = root.getElementsByTagName("gender").item(0);
            Gender playerGender = (genderNode != null) ? Gender.valueOf(genderNode.getTextContent().trim().toUpperCase()) : Gender.MALE;

            Node healthNode = root.getElementsByTagName("health").item(0);
            int playerHealth = (healthNode != null) ? Integer.parseInt(healthNode.getTextContent()) : STARTING_HEALTH;

            Node hungerNode = root.getElementsByTagName("hunger").item(0);
            int playerHunger = (hungerNode != null) ? Integer.parseInt(hungerNode.getTextContent()) : STARTING_HUNGER;

            Node thirstNode = root.getElementsByTagName("thirst").item(0);
            int playerThirst = (thirstNode != null) ? Integer.parseInt(thirstNode.getTextContent()) : STARTING_THIRST;

            Node chipsNode = root.getElementsByTagName("chips").item(0);
            long playerChips = (chipsNode != null) ? Long.parseLong(chipsNode.getTextContent()) : STARTING_CHIPS;

            Node currentRoomNode = root.getElementsByTagName("current_room").item(0);
            String playerCurrentRoom = (currentRoomNode != null) ? currentRoomNode.getTextContent() : STARTING_ROOM;

            Player player = new Player.Builder()
                    .id(playerId)
                    .name(playerName)
                    .gender(playerGender)
                    .health(playerHealth)
                    .hunger(playerHunger)
                    .thirst(playerThirst)
                    .chips(playerChips)
                    .currentRoomName(playerCurrentRoom)
                    .build();

            // TODO: Move this property to a dedicated WorldSave system in the future.
            // It is currently stored here as it's the only persistent global state that doesn't strictly belong to the player model.
            Node currentShadyGuyRoomNode = root.getElementsByTagName("shady_guy_room").item(0);
            String playerCurrentShadyGuyRoom = (currentShadyGuyRoomNode != null) ? currentShadyGuyRoomNode.getTextContent() : SHADY_GUY_SPAWN_ROOM;
            player.setShadyGuyRoomName(playerCurrentShadyGuyRoom);

            // 2. Loads every state into the player's activeStates Set
            // Get all <state> tags and load them into the currentPlayer Set
            NodeList states = root.getElementsByTagName("state");
            for (int i = 0; i < states.getLength(); i++) {
                Element stateElement = (Element) states.item(i);
                String stateName = stateElement.getTextContent().trim();
                player.addState(stateName);
            }

            // 3. Loads items into the inventory
            // Get all <slot> tags and use ItemLoader to reconstruct the actual game objects
            NodeList slots = root.getElementsByTagName("slot");
            for (int i = 0; i < slots.getLength(); i++) {
                Element slot = (Element) slots.item(i);
                String itemID = slot.getAttribute("item_id");

                if (!itemID.isEmpty()) {
                    GenericObject item = ItemLoader.findObjectById(itemID);
                    if (item != null) {
                        InventoryManager.addObjectToSlot(player, item);
                        System.out.println("[Load] Added '" + itemID + "' to inventory.");
                    } else {
                        System.err.println("[Load] Warning: Item '" + itemID + "' not found in database.");
                    }
                }
            }

            // 4. Loads the equipped lucky charm
            // Check if there was an item equipped inside the <equipped_lucky> tag
            Node luckyNode = root.getElementsByTagName("equipped_lucky").item(0);
            if (luckyNode != null) {
                Element equippedLucky = (Element) luckyNode;
                String luckyCharmID = equippedLucky.getAttribute("item_id");

                if (!luckyCharmID.isEmpty()) {
                    GenericObject foundCharm = ItemLoader.findObjectById(luckyCharmID);
                    if (foundCharm instanceof LuckyCharm charm) {
                        InventoryManager.addLuckCharm(player, charm);
                        System.out.println("[Load] Equipped lucky charm '" + luckyCharmID + "' into dedicated slot.");
                    } else if (foundCharm != null) {
                        System.err.println("[Load] Warning: Item '" + luckyCharmID + "' is not a LuckyCharm instance!");
                    } else {
                        System.err.println("[Load] Warning: LuckyCharm '" + luckyCharmID + "' not found in database.");
                    }
                }
            }

            System.out.println("Profile for \"" + playerName + "\" successfully loaded and synced via Managers!");
            return player;

        } catch (Exception e) {
            System.err.println("Critical error while loading the profile!");
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Serializes changes from the current Player and overwrites
     * the matching profile XML save file.
     *
     * @param currentPlayer The active player object containing dirty properties to save.
     */
    public static void savePlayerChanges(Player currentPlayer) {
        if (currentPlayer == null) {
            System.err.println("[Save] Error: No active player in RAM to save!");
            return;
        }

        String currentPlayerId = currentPlayer.getId();

        try {
            File file = XMLUtil.getProfileFilePath(currentPlayerId);
            Document document = XMLUtil.createNewDocument();

            // Create the main structural root for the save file
            Element root = document.createElement("player");
            root.setAttribute("id", currentPlayerId);
            document.appendChild(root);

            root.appendChild(XMLUtil.createTextElement(document, "name", currentPlayer.getName()));
            root.appendChild(XMLUtil.createTextElement(document, "gender", currentPlayer.getGender().name()));

            // Get live values from the Player object in RAM and write them into the XML tags
            root.appendChild(XMLUtil.createTextElement(document, "health", String.valueOf(currentPlayer.getHealth())));
            root.appendChild(XMLUtil.createTextElement(document, "hunger", String.valueOf(currentPlayer.getHunger())));
            root.appendChild(XMLUtil.createTextElement(document, "thirst", String.valueOf(currentPlayer.getThirst())));
            root.appendChild(XMLUtil.createTextElement(document, "chips", String.valueOf(currentPlayer.getChips())));
            root.appendChild(XMLUtil.createTextElement(document, "current_room", currentPlayer.getCurrentRoomName()));

            // TODO: Move this property to a dedicated WorldSave system in the future.
            // It is currently stored here as it's the only persistent global state that doesn't strictly belong to the player model.
            root.appendChild(XMLUtil.createTextElement(document, "shady_guy_room", currentPlayer.getShadyGuyRoomName()));

            root.appendChild(XMLUtil.buildStatesElement(document, currentPlayer.getActiveStates()));
            root.appendChild(XMLUtil.buildInventoryElement(document, currentPlayer.getInventory()));

            // Permanently save the updated file to the disk
            XMLUtil.writeDocument(document, file);
            System.out.println("[Save] Progress for \"" + currentPlayer.getName() + "\" saved to disk.");

        } catch (Exception e) {
            System.err.println("[Save] Critical error while saving progress!");
            e.printStackTrace();
        }
    }

    /**
     * Deletes a player profile XML file from the disk based on the provided player ID.
     *
     * @param playerId The unique identifier of the player whose file has to be deleted.
     */
    public static void deletePlayerProfile(String playerId) {
        try {
            File file = XMLUtil.getProfileFilePath(playerId);
            if (file.exists()) {
                boolean deleted = file.delete();
                if (deleted) {
                    System.out.println("[Persistence] Profilo eliminato definitivamente dal disco.");
                }
            }
        } catch (Exception e) {
            System.err.println("[Persistence Error] Impossibile eliminare il profilo: " + e.getMessage());
        }
    }

    /**
     * Scans the profiles directory and returns a list of lightweight previews for the UI menu.
     * @return A list of SavePreview records found on disk.
     */
    public static List<SavePreview> getAllSavePreviews() {
        List<SavePreview> previews = new ArrayList<>();
        File folder = new File(PLAYER_PROFILES_FOLDER_PATH);

        // 1. Filter and grab only XML files from the directory
        File[] files = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".xml"));
        if (files == null) {
            return previews;
        }

        // 2. Loop through each file using helper method
        for (File file : files) {
            try {
                SavePreview preview = extractSavePreview(file);
                previews.add(preview);
            } catch (Exception e) {
                // If an individual file is corrupted, skip it safely without crashing the list
                System.err.println("[Preview] Skipping corrupted save file (" + file.getName() + "): " + e.getMessage());
            }
        }
        return previews;
    }

    /**
     * Helper support method that parses a single XML file using XMLUtil and extracts data for the preview.
     * @param file The XML save file to parse.
     * @return A populated SavePreview record.
     * @throws Exception If the XML structure is invalid or tag parsing fails.
     */
    private static SavePreview extractSavePreview(File file) throws Exception {
        // We use XMLUtil to parse the file into a DOM Document
        Document document = XMLUtil.readDocument(file);
        Element root = document.getDocumentElement();

        // 1. Extract the unique profile ID from the root attribute
        String id = root.getAttribute("id");
        if (id.isEmpty()) {
            throw new IllegalArgumentException("Missing 'id' attribute in root player tag.");
        }

        // 2. Extract the player's name tag
        Node nameNode = root.getElementsByTagName("name").item(0);
        String name = (nameNode != null) ? nameNode.getTextContent() : "Unknown";

        // 3. Extract the current chips balance tag
        Node chipsNode = root.getElementsByTagName("chips").item(0);
        long chips = (chipsNode != null) ? Long.parseLong(chipsNode.getTextContent()) : 0;

        // Return the lightweight data package
        return new SavePreview(id, name, chips);
    }
}