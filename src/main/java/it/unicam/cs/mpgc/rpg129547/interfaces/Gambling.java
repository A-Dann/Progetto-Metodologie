package it.unicam.cs.mpgc.rpg129547.interfaces;

/**
 * Interface for managing currency (Chips) and the Luck stat.
 */
public interface Gambling
{
    int getChips();
    void setChips(int value);

    /**
     * Checks if the luckcharm toggle is active.
     * @return true if the entity has a luck charm equipped.
     */
    boolean hasLuckyObject();
}
