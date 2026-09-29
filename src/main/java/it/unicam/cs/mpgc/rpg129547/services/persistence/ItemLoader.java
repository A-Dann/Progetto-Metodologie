package it.unicam.cs.mpgc.rpg129547.services.persistence;

import static it.unicam.cs.mpgc.rpg129547.config.PathsConfig.ITEMS_DATABASE_PATH;
import it.unicam.cs.mpgc.rpg129547.models.items.GenericObject;
import it.unicam.cs.mpgc.rpg129547.models.Shop;

import it.unicam.cs.mpgc.rpg129547.models.items.*;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import java.io.InputStream;

/**
 * Service responsible for high-level item orchestration, database fetching,
 * and shop population. It uses XMLUtil to extrapolate data from the XML files.
 */
public class ItemLoader
{
    /**
     * Fills the provided shop with its respective items from the global XML database.
     * @param shop The shop instance to populate.
     */
    public static void populateShop(Shop shop) {
        try (InputStream inputStream = ItemLoader.class.getResourceAsStream(ITEMS_DATABASE_PATH)) {
            if (inputStream == null) {
                System.err.println("[Database] Error: items_database.xml not found in resources!");
                return;
            }

            // 1. Calls XMLUtil to read the document
            Document document = XMLUtil.readDocument(inputStream);
            Element root = document.getDocumentElement();

            // 2. Find all <shop> tags in the XML
            NodeList shopNodes = root.getElementsByTagName("shop");
            for (int i = 0; i < shopNodes.getLength(); i++) {
                Element shopElement = (Element) shopNodes.item(i);

                // 3. Match the XML 'name' attribute with the Java Shop name (e.g., "bar" or "shady_guy")
                if (shopElement.getAttribute("name").equals(shop.getShopName())) {

                    // 4. Extract all <item> tags contained inside this specific shop block
                    NodeList items = shopElement.getElementsByTagName("item");

                    for (int j = 0; j < items.getLength(); j++) {
                        Element itemElement = (Element) items.item(j);

                        // 5. Instantiate the concrete object and add it directly to the shop's stock
                        GenericObject item = createItemFromElement(itemElement);
                        if (item != null) {
                            shop.addItemToStock(item);
                        }
                    }
                    break; // Target shop found and populated, stop scanning the XML
                }
            }
        } catch (Exception e) {
            System.err.println("[Database] Error while populating shop: " + shop.getShopName());
            e.printStackTrace();
        }
    }

    /**
     * Searches the global XML database for an item by its id returns its specific object instance.
     *
     * @param id The unique id of the item to find.
     * @return A subclass of GenericObject if found, or null if the item doesn't exist or is invalid.
     */
    public static GenericObject findObjectById(String id) {
        try (InputStream inputStream = ItemLoader.class.getResourceAsStream(ITEMS_DATABASE_PATH)) {
            if (inputStream == null) {
                System.err.println("[Database] Error: items_database.xml not found in resources!");
                return null;
            }

            // Calls XMLUtil to read the document
            Document document = XMLUtil.readDocument(inputStream);
            Element root = document.getDocumentElement();

            NodeList items = root.getElementsByTagName("item");
            for (int i = 0; i < items.getLength(); i++) {
                Element itemElement = (Element) items.item(i);

                if (itemElement.getAttribute("id").equals(id)) {
                    return createItemFromElement(itemElement);
                }
            }
        } catch (Exception e) {
            System.err.println("[Database] Critical error while fetching item from resources: " + id);
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Private helper to convert a DOM XML Element node into a concrete Java object.
     * @param itemElement The XML element representing the item.
     * @return A subclass instance of GenericObject, or null if the category is unknown.
     */
    private static GenericObject createItemFromElement(Element itemElement) {
        String category = itemElement.getParentNode().getNodeName();

        String id = itemElement.getAttribute("id");
        String name = itemElement.getAttribute("name");
        int price = Integer.parseInt(itemElement.getAttribute("price"));
        String description = itemElement.getAttribute("description");

        String status = "NONE";
        int points = 0;

        if(category.equals("victoryitems")) {
            status = itemElement.getAttribute("status");
        }
        else
            points = Integer.parseInt(itemElement.getAttribute("points"));

        return switch (category) {
            case "foods" -> new Food(id, name, description, price, points);
            case "drinks" -> new Drink(id, name, description, price, points);
            case "medicines" -> new Medicine(id, name, description, price, points);
            case "luckycharms" -> new LuckyCharm(id, name, description, price, points);
            case "victoryitems" -> new VictoryItem(id, name, description, price, status);
            default -> {
                System.err.println("[Database] Warning: Unknown item category detected '" + category + "' for item: " + name);
                yield null;
            }
        };
    }
}