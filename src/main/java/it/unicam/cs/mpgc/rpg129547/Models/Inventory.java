package it.unicam.cs.mpgc.rpg129547.Models;

import it.unicam.cs.mpgc.rpg129547.CoreItems.GenericObject;
import it.unicam.cs.mpgc.rpg129547.CoreItems.LuckyObject;

public class Inventory {
    private final GenericObject<?>[] slots;
    private LuckyObject equippedLuckyObject;

    public Inventory(int numberOfSlots) {
        this.slots = new GenericObject<?>[numberOfSlots];
        this.equippedLuckyObject = null;
    }

    public GenericObject<?>[] getSlots() {
        return slots;
    }

    public LuckyObject getEquippedLuckyObject() {
        return equippedLuckyObject;
    }

    public void setEquippedLuckyObject(LuckyObject luckyObject) {
        this.equippedLuckyObject = luckyObject;
    }
}