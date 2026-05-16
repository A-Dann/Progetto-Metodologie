package it.unicam.cs.mpgc.rpg129547.casinoservices.slotmachine;

import it.unicam.cs.mpgc.rpg129547.casinoservices.casinointefaces.Paytable;

import java.util.EnumMap;
import java.util.Map;

/**
 * Handles the payout rules and multipliers for the Slot Machine.
 */
public class SlotPaytable implements Paytable<SlotMachine.SpinResult>
{
    /**
     * The single static instance of the paytable.
     */
    private static final SlotPaytable INSTANCE = new SlotPaytable();

    /**
     * Map that stores the association between slot symbols and their winning multipliers.
     */
    private static final Map<SlotMachine.Symbols, Integer> PAYTABLE = new EnumMap<>(SlotMachine.Symbols.class);

    static
    {
        PAYTABLE.put(SlotMachine.Symbols.CHERRY, 2);
        PAYTABLE.put(SlotMachine.Symbols.LEMON, 3);
        PAYTABLE.put(SlotMachine.Symbols.ORANGE, 5);
        PAYTABLE.put(SlotMachine.Symbols.GRAPE, 7);
        PAYTABLE.put(SlotMachine.Symbols.BELL, 12);
        PAYTABLE.put(SlotMachine.Symbols.BAR, 17);
        PAYTABLE.put(SlotMachine.Symbols.SEVEN, 25);
    }

    /**
     * Private constructor to prevent external instantiation.
     */
    private SlotPaytable() {}

    /**
     * Provides global access to the single instance of this class.
     * @return the SlotPaytable instance.
     */
    public static SlotPaytable getInstance() {
        return INSTANCE;
    }

    /**
     * Calculates the multiplier based on the spin result.
     *
     * @param spinResult the result of the slot machine spin.
     * @return the winning multiplier (0 if lost).
     */
    public int getMultiplier(SlotMachine.SpinResult spinResult) {
        return spinResult.isWin() ? PAYTABLE.getOrDefault(spinResult.winningSymbol(), 0) : 0;
    }
}