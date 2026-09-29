package it.unicam.cs.mpgc.rpg129547.services.persistence;


import static it.unicam.cs.mpgc.rpg129547.config.PathsConfig.PLAYER_PROFILES_FOLDER_PATH;
import static it.unicam.cs.mpgc.rpg129547.config.PlayerConfig.INVENTORY_SLOTS;

import it.unicam.cs.mpgc.rpg129547.config.PlayerConfig.*;
import it.unicam.cs.mpgc.rpg129547.models.items.GenericObject;
import it.unicam.cs.mpgc.rpg129547.models.items.LuckyCharm;
import it.unicam.cs.mpgc.rpg129547.models.Inventory;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Paths;
import java.util.Set;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

/**
 * Utility class responsible for low-level XML serialization and DOM parsing
 * of player profile files.
 */
public final class XMLUtil
{

    // Suppress default constructor for noninstantiability
    private XMLUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    /**
     * Resolves the profile file path.
     */
    public static File getProfileFilePath(String playerId) {
        return Paths.get(PLAYER_PROFILES_FOLDER_PATH, playerId + ".xml").toFile();
    }

    /**
     * Creates a new blank DOM Document.
     */
    public static Document createNewDocument() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        return builder.newDocument();
    }

    /**
     * Reads and parses an existing XML profile file into a DOM Document.
     */
    public static Document readDocument(File file) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(file);
        document.getDocumentElement().normalize();
        return document;
    }

    public static Document readDocument(InputStream inputStream) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(inputStream);
        document.getDocumentElement().normalize();
        return document;
    }

    /**
     * Writes a DOM Document structure to an XML file with clean formatting.
     */
    public static void writeDocument(Document document, File file) throws Exception {
        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        Transformer transformer = transformerFactory.newTransformer();

        // Setup formatting and indentation
        transformer.setOutputProperty(javax.xml.transform.OutputKeys.INDENT, "yes");
        transformer.setOutputProperty("{https://xml.apache.org/xslt}indent-amount", "4");

        DOMSource source = new DOMSource(document);
        StreamResult result = new StreamResult(file);

        transformer.transform(source, result);
    }

    /**
     * Helper to create a standard text element node.
     */
    public static Element createTextElement(Document doc, String tagName, String value) {
        Element element = doc.createElement(tagName);
        element.appendChild(doc.createTextNode(value));
        return element;
    }

    /**
     * Generates a structural <states> DOM element populated with each player state.
     */
    public static Element buildStatesElement(Document doc, Set<String> playerStates) {
        Element statesElement = doc.createElement("states");

        for (String state : playerStates) {
            Element stateElement = createTextElement(doc, "state", state);
            statesElement.appendChild(stateElement);
        }

        return statesElement;
    }

    /**
     * Generates a structural <inventory> DOM element populated with slots and lucky charms.
     */
    public static Element buildInventoryElement(Document doc, Inventory inventory) {
        Element inventoryElement = doc.createElement("inventory");
        GenericObject[] currentSlots = inventory.getSlotsSnapshot();

        // Map live slots or default to empty strings
        for (int i = 0; i < INVENTORY_SLOTS; i++) {
            Element slot = doc.createElement("slot");
            slot.setAttribute("index", String.valueOf(i));
            GenericObject obj = (i < currentSlots.length) ? currentSlots[i] : null;
            slot.setAttribute("item_id", obj != null ? obj.getId() : "");
            inventoryElement.appendChild(slot);
        }

        // Map equipped lucky charm
        Element equippedLucky = doc.createElement("equipped_lucky");
        LuckyCharm charm = inventory.getEquippedLuckyCharm();
        equippedLucky.setAttribute("item_id", charm != null ? charm.getId() : "");
        inventoryElement.appendChild(equippedLucky);

        return inventoryElement;
    }
}