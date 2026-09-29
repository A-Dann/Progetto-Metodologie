package it.unicam.cs.mpgc.rpg129547.services.inventory;

import it.unicam.cs.mpgc.rpg129547.config.PlayerConfig;
import it.unicam.cs.mpgc.rpg129547.models.items.GenericObject;
import it.unicam.cs.mpgc.rpg129547.models.items.LuckyCharm;
import it.unicam.cs.mpgc.rpg129547.models.Player;
import it.unicam.cs.mpgc.rpg129547.services.persistence.ItemLoader;
import it.unicam.cs.mpgc.rpg129547.services.player.GamblingManager;

/**
 * Service manager responsible for handling all shop actions,
 * including validation, processing, and inventory allocation.
 */
public class ShopManager
{
    /**
     * Processes the purchase of an item bought by a player.
     *
     * @param player The player buying the item.
     * @param item   The item being purchased.
     * @return true if the transaction succeeded, false otherwise.
     */
    public static boolean buyItem(Player player, GenericObject item){
        if(player == null || item == null){
            return false;
        }

        // Instantiate the object that is being bought
        GenericObject itemBought = ItemLoader.findObjectById(item.getId());
        if (itemBought == null) {
            System.err.println("[Shop] Error: Item ID '" + item.getId() + "' could not be fetched from database.");
            return false;
        }

        boolean itemIsLuckyCharm = InventoryManager.isLuckyCharm(itemBought);

        // 1. Pre-purchase space validation based on item type
        if(itemIsLuckyCharm){
            if(InventoryManager.hasLuckyCharm(player)){
                return false;
            }
        }
        else{
            if(InventoryManager.isInventoryFull(player))
                return false;
        }

        // 2. Transaction phase
        int itemPrice = itemBought.getPrice();
        boolean payed = GamblingManager.removeChips(player, itemPrice);

        boolean addedSuccesfully;

        // 3. Asset allocation phase based on item type
        if(payed)
        {
            if(itemIsLuckyCharm)
            {
                addedSuccesfully = addLuckyCharmToInventory(player, (LuckyCharm) itemBought);
            } else
            {
                addedSuccesfully = addItemToInventory(player, itemBought);
            }

            // 4. Refund player in case the item couldn't be added after a successful payment
            if(!addedSuccesfully){
                refundPlayer(player,itemPrice);
                return false;
            }

            return  true;
        }

        return false;
    }

    private static boolean addItemToInventory(Player player, GenericObject item){
        return InventoryManager.addObjectToSlot(player, item);
    }

    private static  boolean addLuckyCharmToInventory(Player player, LuckyCharm item){
        return InventoryManager.addLuckCharm(player,item);
    }

    private static void refundPlayer(Player player, long amount){
        GamblingManager.addChips(player, amount);
    }

    /**
     * Processes the sale of an item owned by a player.
     * Removes the item and gives the player the correspondent chips.
     *
     * @param player The player selling the item.
     * @param item   The item being sold.
     * @return true if the item was successfully sold, false otherwise.
     */
    public static boolean sellItem(Player player, GenericObject item){
        if(player == null || item == null){
            return false;
        }


        if(InventoryManager.removeObject(player, item)) {
            int sellPrice = (int) (item.getPrice() * PlayerConfig.SELL_PRICE_MULTIPLIER);
            boolean payed = GamblingManager.addChips(player, sellPrice);

            if(!payed)
            {
                if(InventoryManager.isLuckyCharm(item))
                {
                    InventoryManager.addLuckCharm(player, (LuckyCharm) item);
                } else
                {
                    InventoryManager.addObjectToSlot(player, item);
                }

                return false;
            }

            return true;
        }

        return false;
    }
}
