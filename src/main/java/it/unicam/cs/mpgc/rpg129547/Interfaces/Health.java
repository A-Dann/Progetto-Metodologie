package it.unicam.cs.mpgc.rpg129547.Interfaces;

public interface Health extends StatLimits
{
    int getHealth();                // Returns the current health points

    void setHealth(int value);     // Command to update the value of health
}
