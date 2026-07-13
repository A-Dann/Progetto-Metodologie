package it.unicam.cs.mpgc.rpg129547.interfaces;

public interface Health
{
    int getHealth();            // Returns the current health points

    void declareDead();  // It's needed to change the variable isDead from false to true

    void setHealth(int value);  // Command to update the value of health
}
