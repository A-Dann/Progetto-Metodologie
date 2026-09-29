package it.unicam.cs.mpgc.rpg129547.models;

import it.unicam.cs.mpgc.rpg129547.config.PlayerConfig;
import it.unicam.cs.mpgc.rpg129547.models.items.GenericObject;
import it.unicam.cs.mpgc.rpg129547.models.items.LuckyCharm;

public class Inventory
{
    private final GenericObject[] slots;
    private LuckyCharm equippedLuckyObject;

    public Inventory() {
        this.slots = new GenericObject[PlayerConfig.INVENTORY_SLOTS];
        this.equippedLuckyObject = null;
    }

    public GenericObject[] getSlotsSnapshot() {
        return slots.clone();
    }

    public GenericObject getObjectAt(int index) {
        return this.slots[index];
    }

    public LuckyCharm getEquippedLuckyCharm() {
        return equippedLuckyObject;
    }

    public void setObjectAt(int index, GenericObject item) {
        this.slots[index] = item;
    }

    public void setEquippedLuckyObject(LuckyCharm value) {
        this.equippedLuckyObject = value;
    }
}