package it.unicam.cs.mpgc.rpg129547.services;

import static it.unicam.cs.mpgc.rpg129547.config.GameConfig.*;

import it.unicam.cs.mpgc.rpg129547.coreItems.GenericObject;
import it.unicam.cs.mpgc.rpg129547.coreItems.LuckyObject;
import it.unicam.cs.mpgc.rpg129547.models.Inventory;
import it.unicam.cs.mpgc.rpg129547.models.Player;

import java.io.File;
import java.nio.file.Paths;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

/**
 * Service manager responsible for orchestrating player data states.
 * It acts as a bridge between the presentation/game layer and the persistence layer.
 * Keeps track of active players currently in RAM to avoid redundant disk I/O operations.
 */
public class PlayerProfileManager
{
    private Player currentPlayer;

    public PlayerProfileManager() {
        // Automatically ensures the directory structure exists at startup
        File folder = new File(PLAYER_PROFILES_FOLDER_PATH);
        if (!folder.exists()) {
            folder.mkdirs();
        }
    }

    public void createNewProfile(String playerId) {
        try {
            // Using Paths.get to build the file destination cleanly
            File file = Paths.get(PLAYER_PROFILES_FOLDER_PATH, playerId + ".xml").toFile();

            if (file.exists()) {
                System.out.println("Existing profile found! Loading profile in progress...");
                loadPlayerProfile(playerId);
                return;
            }

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.newDocument();

            // Root element <player id="name">
            Element root = document.createElement("player");
            root.setAttribute("id", playerId);
            document.appendChild(root);

            // ============================================================
            // STRUCTURING THE FILE (Using constants from GameConfig)
            // ============================================================

            // tag <health>
            Element health = document.createElement("health");
            health.appendChild(document.createTextNode(String.valueOf(STARTING_HEALTH)));
            root.appendChild(health);

            // tag <hunger>
            Element hunger = document.createElement("hunger");
            hunger.appendChild(document.createTextNode(String.valueOf(STARTING_HUNGER)));
            root.appendChild(hunger);

            // tag <thirst>
            Element thirst = document.createElement("thirst");
            thirst.appendChild(document.createTextNode(String.valueOf(STARTING_THIRST)));
            root.appendChild(thirst);

            // tag <chips>
            Element chips = document.createElement("chips");
            chips.appendChild(document.createTextNode(String.valueOf(STARTING_CHIPS)));
            root.appendChild(chips);

            // tag <inventory> dynamically structured based on configuration constants
            Element inventory = document.createElement("inventory");

            for (int i = 0; i < INVENTORY_SLOTS; i++) {
                Element slot = document.createElement("slot");
                slot.setAttribute("index", String.valueOf(i));
                slot.setAttribute("item_name", "");
                inventory.appendChild(slot);
            }

            // tag <equipped_lucky>
            Element equippedLucky = document.createElement("equipped_lucky");
            equippedLucky.setAttribute("item_name", "");
            inventory.appendChild(equippedLucky);

            root.appendChild(inventory);

            // ============================================================
            // CREATING THE FILE
            // ============================================================

            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();

            // Setup formatting and indentation
            transformer.setOutputProperty(javax.xml.transform.OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{https://xml.apache.org/xslt}indent-amount", "4");

            DOMSource source = new DOMSource(document);
            StreamResult result = new StreamResult(file);

            // Save DOM structure to the XML file
            transformer.transform(source, result);

            System.out.println("Initial XML profile successfully created for: " + playerId);

            // Load the newly created profile
            loadPlayerProfile(playerId);

        } catch (Exception e) {
            System.err.println("Error during profile creation!");
            e.printStackTrace();
        }
    }

    public void loadPlayerProfile(String playerId) {
        try {
            // 1. FIND AND OPEN THE PLAYER'S XML FILE
            File file = Paths.get(PLAYER_PROFILES_FOLDER_PATH, playerId + ".xml").toFile();
            if (!file.exists()) {
                System.err.println("[Load] Error: Profile file for player '" + playerId + "' not found!");
                return;
            }

            Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file);
            document.getDocumentElement().normalize();

            Element root = document.getDocumentElement();

            // 2. INITIALIZE THE PLAYER WITH AN EMPTY INVENTORY FIRST
            this.currentPlayer = new Player(playerId, new Inventory());

            // 3. LOAD ITEMS INTO SLOTS VIA ITEMLOADER
            NodeList slots = root.getElementsByTagName("slot");

            for (int i = 0; i < slots.getLength(); i++) {
                Element slot = (Element) slots.item(i);
                String itemName = slot.getAttribute("item_name");

                if (!itemName.isEmpty()) {
                    GenericObject<?> item = ItemLoader.findObjectByName(itemName);

                    if (item != null) {
                        InventoryManager.addObjectToSlot(currentPlayer, item);
                        System.out.println("[Load] Successfully added '" + itemName + "' to player inventory.");
                    } else {
                        System.err.println("[Load] Warning: Skipping item '" + itemName + "' (not found in database).");
                    }
                }
            }

            // 4. LOAD EQUIPPED LUCKY CHARM (WITH NULL SAFETY CHECK)
            Node equippedLuckyNode = root.getElementsByTagName("equipped_lucky").item(0);
            if (equippedLuckyNode != null) {
                Element equippedLucky = (Element) equippedLuckyNode;
                String luckyCharmName = equippedLucky.getAttribute("item_name");

                if (!luckyCharmName.isEmpty()) {
                    GenericObject<?> foundCharm = ItemLoader.findObjectByName(luckyCharmName);

                    if (foundCharm != null) {
                        InventoryManager.addLuckCharm(this.currentPlayer, (LuckyObject) foundCharm);
                        System.out.println("[Load] Successfully equipped lucky charm '" + luckyCharmName + "'.");
                    }
                }
            }

            // 5. LOAD CHARACTER STATS AND CHIPS (WITH NULL SAFETY CHECKS & CONSTANT FALLBACKS)

            // Health
            Node healthNode = root.getElementsByTagName("health").item(0);
            int xmlHealth = (healthNode != null) ? Integer.parseInt(healthNode.getTextContent()) : STARTING_HEALTH;
            HealthManager.setHealth(this.currentPlayer, xmlHealth);

            // Hunger
            Node hungerNode = root.getElementsByTagName("hunger").item(0);
            int xmlHunger = (hungerNode != null) ? Integer.parseInt(hungerNode.getTextContent()) : STARTING_HUNGER;
            SurvivalManager.setHunger(this.currentPlayer, xmlHunger);

            // Thirst
            Node thirstNode = root.getElementsByTagName("thirst").item(0);
            int xmlThirst = (thirstNode != null) ? Integer.parseInt(thirstNode.getTextContent()) : STARTING_THIRST;
            SurvivalManager.setThirst(this.currentPlayer, xmlThirst);

            // Chips
            Node chipsNode = root.getElementsByTagName("chips").item(0);
            int xmlChips = (chipsNode != null) ? Integer.parseInt(chipsNode.getTextContent()) : STARTING_CHIPS;
            GamblingManager.setChips(this.currentPlayer, xmlChips);

            System.out.println("Profile for \"" + playerId + "\" successfully loaded and synchronized via Managers!");

        } catch (Exception e) {
            System.err.println("Critical error during profile loading!");
            e.printStackTrace();
        }
    }

    /**
     * Gathers the live player data from RAM and overwrites the existing XML file.
     * Keeps stats and inventory completely synced.
     */
    public void updatePlayerChanges() {
        if (this.currentPlayer == null) {
            System.err.println("[Save] Error: No active player profile loaded to save changes!");
            return;
        }

        String playerId = this.currentPlayer.getId();

        try {
            File file = Paths.get(PLAYER_PROFILES_FOLDER_PATH, playerId + ".xml").toFile();

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            Document document = factory.newDocumentBuilder().newDocument();

            // 1. CREATE ROOT
            Element root = document.createElement("player");
            root.setAttribute("id", playerId);
            document.appendChild(root);

            // 2. LIVE STATS
            Element health = document.createElement("health");
            health.appendChild(document.createTextNode(String.valueOf(this.currentPlayer.getHealth())));
            root.appendChild(health);

            // 3. LIVE HUNGER
            Element hunger = document.createElement("hunger");
            hunger.appendChild(document.createTextNode(String.valueOf(this.currentPlayer.getHunger())));
            root.appendChild(hunger);

            // 4. LIVE THIRST
            Element thirst = document.createElement("thirst");
            thirst.appendChild(document.createTextNode(String.valueOf(this.currentPlayer.getThirst())));
            root.appendChild(thirst);

            // 5. LIVE CHIPS
            Element chips = document.createElement("chips");
            chips.appendChild(document.createTextNode(String.valueOf(this.currentPlayer.getChips())));
            root.appendChild(chips);

            // 6. LIVE INVENTORY
            Element inventoryElement = document.createElement("inventory");
            Inventory liveInventory = this.currentPlayer.getInventory();

            GenericObject<?>[] currentSlots = liveInventory.getSlotsSnapshot();

            // Save the item slots dynamically using the snapshot array
            for (int i = 0; i < INVENTORY_SLOTS; i++) {
                Element slot = document.createElement("slot");
                slot.setAttribute("index", String.valueOf(i));

                GenericObject<?> obj = (i < currentSlots.length) ? currentSlots[i] : null;

                slot.setAttribute("item_name", obj != null ? obj.getName() : "");
                inventoryElement.appendChild(slot);
            }

            // Save the equipped lucky charm slot dynamically using your real getter name
            Element equippedLucky = document.createElement("equipped_lucky");
            LuckyObject charm = liveInventory.getEquippedLuckyObject();
            equippedLucky.setAttribute("item_name", charm != null ? charm.getName() : "");
            inventoryElement.appendChild(equippedLucky);

            root.appendChild(inventoryElement);

            // 7. WRITE DOM STRUCTURE BACK TO VISUAL XML
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();

            transformer.setOutputProperty(javax.xml.transform.OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{https://xml.apache.org/xslt}indent-amount", "4");

            DOMSource source = new DOMSource(document);
            StreamResult result = new StreamResult(file);
            transformer.transform(source, result);

            System.out.println("[Save] Profile changes for \"" + playerId + "\" saved successfully.");

        } catch (Exception e) {
            System.err.println("[Save] Critical error while saving data for player: " + playerId);
            e.printStackTrace();
        }
    }

    /**
     * Forces the saving of current data and unloads the player from RAM.
     * Call this when the user logs out or returns to the main menu to prevent
     * stale states during the next game session.
     */
    public void clearCurrentProfile() {
        if (this.currentPlayer != null) {
            updatePlayerChanges();
            System.out.println("[Manager] Profile for '" + this.currentPlayer.getId() + "' saved and cleared from RAM.");
            this.currentPlayer = null;
        }
    }

    public Player getCurrentPlayer() {
        return this.currentPlayer;
    }
}