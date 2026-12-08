package it.unicam.cs.mpgc.rpg129547.casinoservices.slotmachine;

import it.unicam.cs.mpgc.rpg129547.casinoservices.casinointefaces.Paytable;

import java.util.EnumMap;
import java.util.Map;

/**
 * Handles the payout rules and multipliers for the Slot Machine.
 */
public class SlotPayTable implements Paytable<SlotMachine.SpinResult>
{
    /**
     * The single static instance of the payTable.
     */
    private static final SlotPayTable INSTANCE = new SlotPayTable();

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
    private SlotPayTable() {}

    /**
     * Provides global access to the single instance of this class.
     * @return the SlotPayTable instance.
     */
    public static SlotPayTable getInstance() {
        return INSTANCE;
    }

    /**
     * Calculates the chips paid for a spin: the wager times the multiplier of the winning symbol.
     *
     * @param spinResult the result of the slot machine spin.
     * @param wager      the chips bet.
     * @return the chips paid (0 if lost).
     */
    @Override
    public long getPayout(SlotMachine.SpinResult spinResult, long wager) {
        return spinResult.isWin() ? wager * PAYTABLE.getOrDefault(spinResult.winningSymbol(), 0) : 0L;
    }
}