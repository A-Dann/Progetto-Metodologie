package it.unicam.cs.mpgc.rpg129547.services;

import static it.unicam.cs.mpgc.rpg129547.config.GameConfig.ITEMS_DATABASE_PATH;
import it.unicam.cs.mpgc.rpg129547.coreItems.GenericObject;
import it.unicam.cs.mpgc.rpg129547.items.Food;
import it.unicam.cs.mpgc.rpg129547.items.Drink;
import it.unicam.cs.mpgc.rpg129547.items.LuckyCharm;
import it.unicam.cs.mpgc.rpg129547.items.Medicine;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;

/**
 * This class acts as a read-only database loader for game items.
 * It scans the global items_database.xml from the resources folder to reconstruct specific game objects.
 */
public class ItemLoader
{
    /**
     * Searches the global XML database for an item by its name and returns its specific object instance.
     * @param name The unique name of the item to find.
     * @return A specific subclass of GenericObject if found, or null if the item doesn't exist or is invalid.
     */
    public static GenericObject<?> findObjectByName(String name) {
        // 1. OPEN THE FILE FROM RESOURCES AS AN INPUT STREAM
        try (InputStream inputStream = ItemLoader.class.getResourceAsStream(ITEMS_DATABASE_PATH)) {

            if (inputStream == null) {
                System.err.println("[Database] Error: items_database.xml not found in resources!");
                return null;
            }

            // 2. PARSE THE XML STREAM
            Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(inputStream);

            Element root = document.getDocumentElement();

            // 3. GET ALL <item> TAGS FROM THE DATABASE
            NodeList items = root.getElementsByTagName("item");
            for (int i = 0; i < items.getLength(); i++) {
                Element itemElement = (Element) items.item(i);

                // If we find the item with the matching name attribute
                if (itemElement.getAttribute("name").equals(name)) {

                    // 4. EXTRACT ALL DATA PROPERTIES
                    int price = Integer.parseInt(itemElement.getAttribute("price"));
                    int value = Integer.parseInt(itemElement.getAttribute("value"));
                    String description = itemElement.getAttribute("description");

                    // Identify the category from the parent node name (<foods>, <drinks>, <medicines>, <luckycharms>)
                    String category = itemElement.getParentNode().getNodeName();

                    // 5. INSTANTIATE AND RETURN THE CORRECT SPECIFIC OBJECT TYPE
                    return switch (category)
                    {
                        case "foods" -> new Food(name, description, price, value);
                        case "drinks" -> new Drink(name, description, price, value);
                        case "medicines" -> new Medicine(name, description, price, value);
                        case "luckycharms" -> new LuckyCharm(name, description, price, value);
                        default ->
                        {
                            System.err.println("[Database] Warning: Unknown item category detected '" + category + "' for item: " + name);
                            yield null;
                        }
                    };
                }
            }
        } catch (Exception e) {
            System.err.println("[Database] Critical error while fetching item from resources: " + name);
            e.printStackTrace();
        }

        System.err.println("[Database] Item not found in database: " + name);
        return null;
    }
}