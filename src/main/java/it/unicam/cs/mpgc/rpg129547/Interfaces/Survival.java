package it.unicam.cs.mpgc.rpg129547.Interfaces;

/**
 * Interface for managing player sustenance needs.
 * Handles the logic for hunger and thirst consumption/replenishment.
 */
public interface Survival extends StatLimits, Health
{
    int getHunger();
    void setHunger(int valore);

    int getThirst();
    void setThirst(int valore);
}
