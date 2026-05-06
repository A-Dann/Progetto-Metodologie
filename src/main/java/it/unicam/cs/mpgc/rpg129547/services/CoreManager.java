package it.unicam.cs.mpgc.rpg129547.services;

public abstract class CoreManager {
    protected static boolean isOverMax(int current, int max) {
        return current > max;
    }

    protected static boolean isUnderMin(int current, int min) {
        return current <= min;
    }
}
