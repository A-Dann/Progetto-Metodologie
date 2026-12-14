package it.unicam.cs.mpgc.rpg129547.casinoservices.roulette;

import it.unicam.cs.mpgc.rpg129547.casinoservices.core.Bet;
import it.unicam.cs.mpgc.rpg129547.casinoservices.core.CasinoLuckEngine;
import it.unicam.cs.mpgc.rpg129547.services.player.LuckManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The croupier of the Roulette: spins the wheel and may nudge the ball according to the player's luck.
 * He targets a random bet made by the player.
 */
public class RouletteLuck {

    private final CasinoLuckEngine luckEngine;
    private final RoulettePayTable payTable;
    private final RouletteWheel wheel = new RouletteWheel();
    private final Random random = new Random();

    /**
     * @param luckEngine the engine providing the luck parameters of the Roulette.
     * @param payTable   the paytable that tells which numbers make a bet win.
     */
    public RouletteLuck(CasinoLuckEngine luckEngine, RoulettePayTable payTable) {
        this.luckEngine = luckEngine;
        this.payTable = payTable;
    }

    /**
     * @param luck the player's luck outcome.
     * @param bets the bets currently on the table.
     * @return the winning number.
     */
    public RouletteNumber spin(LuckManager.LuckOutcome luck, List<Bet<RouletteBetOption>> bets) {
        // 1. Without bets there is nothing to help.
        if (bets.isEmpty()) {
            return wheel.spin();
        }
        RouletteLuckConfig config = luckEngine.getRouletteConfig(luck);
        int interventionChance = config.interventionChance();

        // 2. Intervention: the croupier decides whether to act.
        if (interventionChance > 0 && random.nextInt(100) <= interventionChance) {
            RouletteBetOption target = bets.get(random.nextInt(bets.size())).getGameType();
            int precision = (target.type() == RouletteBetOption.BetType.SINGLE_NUMBER)
                    ? config.singleNumberPrecision()
                    : config.otherBetsPrecision();

            // 3. Precision: if it succeeds, the targeted bet wins.
            if (random.nextInt(100) < precision) {
                return pickWinningNumber(target);
            }
        }
        return wheel.spin();
    }

    // Picks one of the numbers that make the bet win.
    private RouletteNumber pickWinningNumber(RouletteBetOption betOption) {
        List<RouletteNumber> winningNumbers = new ArrayList<>();
        for (RouletteNumber number : RouletteNumber.values()) {
            if (payTable.isWin(betOption, number)) {
                winningNumbers.add(number);
            }
        }
        return winningNumbers.get(random.nextInt(winningNumbers.size()));
    }
}