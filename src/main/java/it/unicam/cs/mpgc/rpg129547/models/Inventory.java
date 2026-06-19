package it.unicam.cs.mpgc.rpg129547.models;

import it.unicam.cs.mpgc.rpg129547.config.GameConfig;
import it.unicam.cs.mpgc.rpg129547.coreItems.GenericObject;
import it.unicam.cs.mpgc.rpg129547.coreItems.LuckyObject;

public class Inventory
{
    private final GenericObject[] slots;
    private LuckyObject equippedLuckyObject;

    public Inventory() {
        this.slots = new GenericObject[GameConfig.INVENTORY_SLOTS];
        this.equippedLuckyObject = null;
    }

    public GenericObject[] getSlotsSnapshot() {
        return slots.clone();
    }

    public GenericObject getObjectAt(int index) {
        return this.slots[index];
    }

    public LuckyObject getEquippedLuckyObject() {
        return equippedLuckyObject;
    }

    public void setObjectAt(int index, GenericObject slot) {
        this.slots[index] = slot;
    }

    public void setEquippedLuckyObject(LuckyObject value) {
        this.equippedLuckyObject = value;
    }
}