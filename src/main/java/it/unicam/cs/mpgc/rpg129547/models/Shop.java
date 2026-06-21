package it.unicam.cs.mpgc.rpg129547.models;

import it.unicam.cs.mpgc.rpg129547.models.items.GenericObject;
import it.unicam.cs.mpgc.rpg129547.services.persistence.ItemLoader;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a game shop with its available inventory stock.
 * It automatically populates its items upon instantiation by using ItemLoader.
 */
public class Shop {
    private final String shopName;
    private final List<GenericObject> stock;

    /**
     * Constructs a new Shop and automatically fetches its items from the XML database.
     * @param shopName The unique name identifier of the shop (e.g., "bar", "shady_guy").
     */
    public Shop(String shopName) {
        this.shopName = shopName;
        this.stock = new ArrayList<>();

        ItemLoader.populateShop(this);
    }

    public String getShopName() {
        return shopName;
    }

    public GenericObject getItemByID(String itemID) {
        if (itemID == null || itemID.isEmpty()) {
            return null;
        }

        for (GenericObject item : stock) {
            if (item.getId().equals(itemID)) {
                return item;
            }
        }
        return null;
    }

    public void addItemToStock(GenericObject item) {
        if (item != null) {
            stock.add(item);
        }
    }

    /**
     * Checks if a specific item is currently available in the shop's stock.
     * @param item The item instance to check.
     * @return True if the item is in stock, false otherwise.
     */
    public boolean hasItem(GenericObject item) {
        return stock.contains(item);
    }

    /**
     * @return A snapshot of the stock items.
     */
    public List<GenericObject> getStockSnapshot() {
        return List.copyOf(stock);
    }
}