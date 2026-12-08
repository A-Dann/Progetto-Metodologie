package it.unicam.cs.mpgc.rpg129547.casinoservices.blackjack;

import it.unicam.cs.mpgc.rpg129547.casinoservices.casinointefaces.Paytable;
import it.unicam.cs.mpgc.rpg129547.casinoservices.core.*;
import it.unicam.cs.mpgc.rpg129547.models.Player;
import it.unicam.cs.mpgc.rpg129547.models.casino.Card;
import it.unicam.cs.mpgc.rpg129547.models.casino.CardsShoe;
import it.unicam.cs.mpgc.rpg129547.services.player.GamblingManager;
import it.unicam.cs.mpgc.rpg129547.services.player.LuckManager;

import java.util.*;

/**
 * Blackjack with a single hand, supporting hit, stand, double down and split.
 * Acts as the core game engine, coordinating the bet, hands, dealer turn, and payouts.
 * A round starts with startRound and ends with play, which also deals the cards if needed.
 */
public class Blackjack extends MultiBetCasinoGame {

    // ====================================================================================
    // 1. GAME CONFIGURATION & STATE
    // ====================================================================================

    private static final int MAX_HANDS = 6;
    private static final int DECKS = 4;
    private static final int TARGET_SCORE = 21;
    private static final int DEALER_STAND_SCORE = 17;

    private enum Phase { BETTING, PLAYING }

    private final Random random = new Random();
    private final Paytable<BlackjackOutcome> payTable;
    private final CasinoLuckEngine luckEngine; // Injected Engine
    private final CardsShoe shoe = new CardsShoe(DECKS);
    private final BlackjackHandsManager handsManager = new BlackjackHandsManager(MAX_HANDS);

    // Chips placed on the table for the next round
    private long mainBet = 0L;

    // Current wager of every hand of the round
    private final Map<BlackjackHand, Long> wagers = new LinkedHashMap<>();

    // Hands coming from a split (their 21 is not a natural Blackjack)
    private final Set<BlackjackHand> splitHands = Collections.newSetFromMap(new IdentityHashMap<>());

    private BlackjackHand dealerHand = new BlackjackHand(false);
    private LuckManager.LuckOutcome currentLuck = LuckManager.LuckOutcome.NONE;
    private Phase phase = Phase.BETTING;

    /**
     * Constructor initializing the Blackjack engine with its tier configuration,
     * its dedicated external payTable, and the centralized luck engine.
     *
     * @param initialTier the tier in which the game opens on.
     * @param payTable    the external payTable containing the payout rules.
     * @param luckEngine  the centralized engine managing casino luck configurations.
     */
    public Blackjack(Tier initialTier, Paytable<BlackjackOutcome> payTable, CasinoLuckEngine luckEngine) {
        super(initialTier.getTierName() + " Blackjack", initialTier);

        this.payTable = Objects.requireNonNull(payTable, "payTable cannot be null");
        this.luckEngine = Objects.requireNonNull(luckEngine, "luckEngine cannot be null");
    }

    // ====================================================================================
    // 2. BETTING MANAGEMENT
    // ====================================================================================

    /**
     * Registers chips on the single bet of the table, handling the table limits.
     * Bets are rejected once the cards have been dealt.
     * Blackjack has only one bet area, so the bet option is ignored.
     *
     * @param ignoredBetOption not used, there is only one bet area.
     * @param chipsBet         the amount of chips to add to the bet.
     * @return the exact amount of chips successfully registered and accepted on the board (0 if rejected).
     */
    @Override
    protected long registerBetOnBoard(Object ignoredBetOption, long chipsBet) {
        // 1. No new bets while a round is running
        if (phase != Phase.BETTING || chipsBet <= 0L) {
            return 0L;
        }

        // 2. The first placement MUST meet the minimum Tier bet
        if (mainBet == 0L && chipsBet < currentTier.getMinBet()) {
            System.out.println("[" + getGameName() + "] Bet rejected: The bet must be at least " + currentTier.getMinBet());
            return 0L; // Complete rejection, MultiBetCasinoGame will handle the refund
        }

        // 3. Accept only the chips that fit under the table max limit
        long acceptedChips = Math.min(chipsBet, currentTier.getMaxBet() - mainBet);
        if (acceptedChips <= 0) {
            return 0L;
        }

        // 4. Update the bet on the board
        mainBet += acceptedChips;
        return acceptedChips;
    }

    /**
     * Clears the bet placed on the table.
     */
    @Override
    public void clearRegisteredBets() {
        this.mainBet = 0L;
    }

    /**
     * Bets can be refunded only before the cards are dealt.
     */
    @Override
    protected boolean canClearBets() {
        return phase == Phase.BETTING;
    }

    // ====================================================================================
    // 3. ROUND ACTIONS
    // ====================================================================================

    /**
     * Deals the cards of a new round using the luck of the player.
     */
    public void startRound(Player player) {
        dealRound(LuckManager.evaluateLuck(player));
    }

    /**
     * Draws an additional card for the hand and returns it.
     */
    public Card hit(int handIndex) {
        BlackjackHand hand = getPlayableHand(handIndex);
        Card card = drawLuckyCard(hand);
        hand.addCard(card);
        finishIfDone(hand);
        return card;
    }

    /**
     * Ends the turn of the hand.
     */
    public void stand(int handIndex) {
        getPlayableHand(handIndex).setStood(true);
    }

    /**
     * Doubles the wager on a two-card hand, draws one card (without luck) and stands.
     */
    public void doubleDown(int handIndex, Player player) {
        Objects.requireNonNull(player, "player cannot be null");
        BlackjackHand hand = getPlayableHand(handIndex);
        if (hand.getHandCards().size() != 2) {
            throw new IllegalStateException("Double down is allowed only with two cards.");
        }

        long wager = wagers.get(hand);
        if (wager > currentTier.getMaxBet() - wager) {
            throw new IllegalStateException("Double down exceeds the table max bet.");
        }
        if (!GamblingManager.removeChips(player, wager)) {
            throw new IllegalStateException("Insufficient chips to double down.");
        }

        addToRoundBet(wager);
        wagers.put(hand, wager * 2L);

        hand.addCard(shoe.extractCard());
        hand.setStood(true);
    }

    /**
     * Splits a pair into two hands with the same wager. Split aces stand after one card.
     */
    public void split(int handIndex, Player player) {
        Objects.requireNonNull(player, "player cannot be null");
        BlackjackHand original = getPlayableHand(handIndex);
        if (!original.isSplittable()) {
            throw new IllegalStateException("Hand cannot be split.");
        }
        if (!handsManager.canAddHand()) {
            throw new IllegalStateException("Maximum number of hands reached.");
        }

        long wager = wagers.get(original);
        if (!GamblingManager.removeChips(player, wager)) {
            throw new IllegalStateException("Insufficient chips to split.");
        }

        boolean splittingAces = original.getHandCards().getFirst().getRank() == Card.Ranks.ACE;

        BlackjackHand newHand = handsManager.splitHand(handIndex);
        addToRoundBet(wager);
        wagers.put(newHand, wager);
        splitHands.add(original);
        splitHands.add(newHand);

        original.addCard(shoe.extractCard());
        newHand.addCard(shoe.extractCard());

        if (splittingAces) {
            original.setStood(true);
            newHand.setStood(true);
        } else {
            finishIfDone(original);
            finishIfDone(newHand);
        }
    }

    // ====================================================================================
    // GETTERS FOR UI
    // ====================================================================================

    public boolean isRoundInProgress() {
        return phase == Phase.PLAYING;
    }

    /**
     * @return the player hands of the round: one, or more after a split.
     */
    public List<BlackjackHand> getPlayerHands() {
        return handsManager.getHands();
    }

    public long getWager(int handIndex) {
        return wagers.get(getHand(handIndex));
    }

    /**
     * @return the visible card of the dealer, or null before the deal.
     */
    public Card getDealerUpCard() {
        List<Card> cards = dealerHand.getHandCards();
        return cards.isEmpty() ? null : cards.getFirst();
    }

    public boolean areAllHandsFinished() {
        return phase == Phase.PLAYING && handsManager.areAllHandsFinished();
    }

    // ====================================================================================
    // 4. CORE GAME LOOP (DEALER TURN & PAYOUTS)
    // ====================================================================================

    /**
     * Plays the dealer turn, pays every hand through the Paytable,
     * and outputs the final combined result to the parent class.
     */
    @Override
    protected GameResult runGameLogic(Player player, LuckManager.LuckOutcome luck) {
        // Check to ensure that bets are placed
        if (mainBet <= 0L) {
            return new GameResult(0L, "Error: No bet was placed on the table!");
        }

        // Deal the cards if the round wasn't started by the player
        if (phase == Phase.BETTING) {
            dealRound(luck);
        }

        playDealerTurn();

        // Prepare the detailed summary report of the round
        StringBuilder summary = new StringBuilder();
        summary.append("Dealer: ").append(describe(dealerHand.getHandCards()))
                .append(" (").append(dealerHand.getHandScore()).append(")\n");

        long totalPayout = 0L;
        List<BlackjackHand> hands = handsManager.getHands();

        // Process every individual hand on the table
        for (int i = 0; i < hands.size(); i++) {
            BlackjackHand hand = hands.get(i);
            long wager = wagers.get(hand);

            // Payout and win evaluation is delegated to the Paytable
            BlackjackOutcome outcome = evaluate(hand);
            long payout = payTable.getPayout(outcome, wager);
            totalPayout += payout;

            long profit = payout - wager;
            summary.append("   -> Hand #").append(i).append(" ")
                    .append(describe(hand.getHandCards()))
                    .append(" (").append(hand.getHandScore()).append("): ")
                    .append(outcome).append(" ")
                    .append(profit > 0 ? "+" : "").append(profit).append(" chips\n");
        }

        // Clean the table and reshuffle the shoe if the cut card was reached
        boolean reshuffle = shoe.isCutCardReached();
        resetRound();

        if (reshuffle) {
            shoe.resetShoe();
            summary.append("[Cut card reached: the shoe has been reshuffled]");
        }

        return new GameResult(totalPayout, summary.toString().trim());
    }

    // ====================================================================================
    // PRIVATE HELPER METHODS
    // ====================================================================================

    /**
     * Creates the hand of the bet and deals two cards to it and to the dealer.
     */
    private void dealRound(LuckManager.LuckOutcome luck) {
        if (phase != Phase.BETTING) {
            throw new IllegalStateException("A round is already in progress.");
        }
        if (mainBet <= 0L) {
            throw new IllegalStateException("Cannot start a round without a bet.");
        }

        this.currentLuck = (luck != null) ? luck : LuckManager.LuckOutcome.NONE;
        this.dealerHand = new BlackjackHand(false);

        wagers.put(handsManager.createHand(false), mainBet);

        for (BlackjackHand hand : handsManager.getHands()) {
            hand.addCard(shoe.extractCard());
        }
        dealerHand.addCard(shoe.extractCard());

        for (BlackjackHand hand : handsManager.getHands()) {
            hand.addCard(shoe.extractCard());
            finishIfDone(hand);
        }
        dealerHand.addCard(shoe.extractCard());

        this.phase = Phase.PLAYING;
    }

    /**
     * The dealer draws until 17, unless every hand is already decided.
     */
    private void playDealerTurn() {
        boolean anyHandToBeat = handsManager.getHands().stream()
                .anyMatch(hand -> !hand.isBust() && !isNatural(hand));

        if (anyHandToBeat && !dealerHand.isBlackjack()) {
            while (dealerHand.getHandScore() < DEALER_STAND_SCORE) {
                dealerHand.addCard(shoe.extractCard());
            }
        }
    }

    /**
     * Compares a hand with the dealer hand.
     */
    private BlackjackOutcome evaluate(BlackjackHand hand) {
        if (hand.isBust()) {
            return BlackjackOutcome.LOSS;
        }

        boolean playerNatural = isNatural(hand);
        boolean dealerNatural = dealerHand.isBlackjack();

        if (playerNatural && dealerNatural) {
            return BlackjackOutcome.PUSH;
        }
        if (playerNatural) {
            return BlackjackOutcome.BLACKJACK;
        }
        if (dealerNatural) {
            return BlackjackOutcome.LOSS;
        }

        if (dealerHand.isBust() || hand.getHandScore() > dealerHand.getHandScore()) {
            return BlackjackOutcome.WIN;
        }
        if (hand.getHandScore() == dealerHand.getHandScore()) {
            return BlackjackOutcome.PUSH;
        }
        return BlackjackOutcome.LOSS;
    }

    /**
     * A natural Blackjack is a two-card 21 not coming from a split.
     */
    private boolean isNatural(BlackjackHand hand) {
        return hand.isBlackjack() && !splitHands.contains(hand);
    }

    /**
     * A hand with 21 or more has nothing left to do.
     */
    private void finishIfDone(BlackjackHand hand) {
        if (hand.getHandScore() >= TARGET_SCORE) {
            hand.setStood(true);
        }
    }

    private BlackjackHand getHand(int handIndex) {
        List<BlackjackHand> hands = handsManager.getHands();
        if (handIndex < 0 || handIndex >= hands.size()) {
            throw new IndexOutOfBoundsException("Invalid hand index: " + handIndex);
        }
        return hands.get(handIndex);
    }

    private BlackjackHand getPlayableHand(int handIndex) {
        if (phase != Phase.PLAYING) {
            throw new IllegalStateException("No round in progress.");
        }
        BlackjackHand hand = getHand(handIndex);
        if (hand.isStood()) {
            throw new IllegalStateException("Hand #" + handIndex + " has already finished its turn.");
        }
        return hand;
    }

    /**
     * Cleans the table after a round.
     */
    private void resetRound() {
        handsManager.clearHands();
        wagers.clear();
        splitHands.clear();
        clearRegisteredBets();
        dealerHand = new BlackjackHand(false);
        currentLuck = LuckManager.LuckOutcome.NONE;
        phase = Phase.BETTING;
    }

    // ====================================================================================
    // LUCK
    // ====================================================================================

    /**
     * Draws the card of a hit. When the luck is active, more cards are drawn
     * and the best one is kept, the others go back into the shoe.
     * The first two cards, double down and split never use the luck.
     */
    private Card drawLuckyCard(BlackjackHand hand) {
        Card best = shoe.extractCard();

        if (currentLuck == LuckManager.LuckOutcome.NONE) {
            return best;
        }

        // 1. Fetch the specific luck configuration for Blackjack
        BlackjackLuckConfig config = luckEngine.getBlackjackConfig(currentLuck);
        if (random.nextInt(100) >= config.activationChance()) {
            return best;
        }

        // 2. Luck helps only when the hand is far enough from 21
        int gapToTarget = TARGET_SCORE - hand.getHandScore();
        if (gapToTarget <= deactivationGap(config)) {
            return best;
        }

        // 3. Keep the best of the extra cards drawn
        for (int i = 0; i < extraDraws(); i++) {
            Card candidate = shoe.extractCard();
            if (isBetter(hand, candidate, best)) {
                shoe.returnCard(best);
                best = candidate;
            } else {
                shoe.returnCard(candidate);
            }
        }
        return best;
    }

    private int deactivationGap(BlackjackLuckConfig config) {
        return switch (currentLuck) {
            case LOW -> config.lowDeactivationGap();
            case MEDIUM -> config.mediumDeactivationGap();
            case HIGH -> config.highDeactivationGap();
            case NONE -> Integer.MAX_VALUE;
        };
    }

    private int extraDraws() {
        return switch (currentLuck) {
            case LOW -> 1;
            case MEDIUM -> 2;
            case HIGH -> 3;
            case NONE -> 0;
        };
    }

    /**
     * A card is better if the hand ends closer to 21 without busting.
     */
    private boolean isBetter(BlackjackHand hand, Card candidate, Card current) {
        int candidateScore = scoreWith(hand, candidate);
        int currentScore = scoreWith(hand, current);

        if (candidateScore > TARGET_SCORE && currentScore > TARGET_SCORE) {
            return candidateScore < currentScore;
        }
        if (candidateScore > TARGET_SCORE) {
            return false;
        }
        if (currentScore > TARGET_SCORE) {
            return true;
        }
        return candidateScore > currentScore;
    }

    /**
     * Score the hand would have with the card, aces included.
     */
    private int scoreWith(BlackjackHand hand, Card card) {
        BlackjackHand preview = new BlackjackHand(false);
        hand.getHandCards().forEach(preview::addCard);
        preview.addCard(card);
        return preview.getHandScore();
    }

    private static String describe(List<Card> cards) {
        StringBuilder text = new StringBuilder("[");
        for (int i = 0; i < cards.size(); i++) {
            if (i > 0) {
                text.append(", ");
            }
            text.append(cards.get(i).getRank()).append(" ").append(cards.get(i).getSuit());
        }
        return text.append("]").toString();
    }
}