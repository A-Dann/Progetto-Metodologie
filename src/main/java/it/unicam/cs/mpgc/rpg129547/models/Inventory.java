package it.unicam.cs.mpgc.rpg129547.models;

import it.unicam.cs.mpgc.rpg129547.coreItems.GenericObject;
import it.unicam.cs.mpgc.rpg129547.coreItems.LuckyObject;

public class Inventory {
    private final int numberOfSlots;
    private final GenericObject<?>[] slots;
    private LuckyObject equippedLuckyObject;

    public Inventory(int numberOfSlots) {
        this.numberOfSlots = numberOfSlots;
        this.slots = new GenericObject<?>[this.numberOfSlots];
        this.equippedLuckyObject = null;
    }

    public GenericObject<?>[] getSlotsSnapshot() {
        return slots.clone();
    }

    public LuckyObject getEquippedLuckyObject() {
        return equippedLuckyObject;
    }


    /* --- CORE SLOTS LOGIC --- */

    /**
     * Attempts to add an object to the first available slot.
     * @param object The object to add. Must be Not Null and not a LuckyObject
     * @return true if the object was added, false if the inventory is full.
     */
    public boolean addToFirstFreeSlot(GenericObject<?> object) {
        if(object == null || object instanceof LuckyObject) {
            return false;
        }

        int slot = firstFreeSlot();
        if (slot != -1) {
            slots[slot] = object;
            return true;
        }
        return false;
    }

    /**
     * Finds the first available slot (null) in the inventory.
     * @return The index of the first free slot, or -1 if the inventory is full.
     */
    public int firstFreeSlot() {
        for(int i = 0; i < numberOfSlots; i++){
            if(isSlotEmpty(i)){
                return i;
            }
        }

        return -1;
    }

    public boolean removeObject(int slot) {
        if(!isSlotEmpty(slot)){
            slots[slot] = null;
            return true;
        }
        return false;
    }

    public boolean isSlotEmpty(int index) {
        return isValidIndex(index) && slots[index] == null;
    }

    public boolean isValidIndex(int index) {
        return index >= 0 && index < numberOfSlots;
    }


    /* --- CORE LUCKY OBJECT LOGIC --- */

    public boolean addLuckCharm(LuckyObject luckyObject) {
        if(luckyObject == null || hasLuckyObject()) {
            return false;
        }

        equippedLuckyObject = luckyObject;
        return true;
    }

    public boolean removeLuckyObject() {
        if(!hasLuckyObject()) {
            return false;
        }

        equippedLuckyObject = null;
        return true;
    }

    /**
     * Checks if a lucky object is currently equipped.
     * @return true if equippedLuckyObject is not null, false otherwise.
     */
    public boolean hasLuckyObject() {
        return this.equippedLuckyObject != null;
    }
}