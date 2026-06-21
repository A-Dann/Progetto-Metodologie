package it.unicam.cs.mpgc.rpg129547.services.core;

public abstract class CoreManager {
    public static boolean isOverMax(int current, int max) {
        return current > max;
    }

    public static boolean isUnderMin(int current, int min) {
        return current <= min;
    }
}
