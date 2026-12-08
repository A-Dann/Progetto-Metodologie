package it.unicam.cs.mpgc.rpg129547.casinoservices.blackjack;

import it.unicam.cs.mpgc.rpg129547.models.casino.Card;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Manages the collection of active player hands during a Blackjack round,
 * including hand limits, turn completion checks, and splitting.
 */
public class BlackjackHandsManager {

    private final List<BlackjackHand> activePlayerHands;
    private final int maxHands;

    public BlackjackHandsManager(int maxHands) {
        if (maxHands <= 0) {
            throw new IllegalArgumentException("maxHands must be at least 1");
        }
        this.maxHands = maxHands;
        this.activePlayerHands = new ArrayList<>();
    }

    public int getMaxHands() {
        return maxHands;
    }

    public List<BlackjackHand> getHands() {
        return Collections.unmodifiableList(activePlayerHands);
    }

    public boolean canAddHand() {
        return activePlayerHands.size() < maxHands;
    }

    public BlackjackHand createHand(boolean isSplitted) {
        if (!canAddHand()) {
            throw new IllegalStateException("Maximum number of hands reached: " + maxHands);
        }
        BlackjackHand hand = new BlackjackHand(isSplitted);
        activePlayerHands.add(hand);
        return hand;
    }

    public void addHand(BlackjackHand hand) {
        Objects.requireNonNull(hand, "hand cannot be null");
        if (!canAddHand()) {
            throw new IllegalStateException("Maximum number of hands reached: " + maxHands);
        }
        activePlayerHands.add(hand);
    }

    /**
     * Splits the hand at the given index, creating a new hand with isSplitted = true
     * and returning it so the caller can associate its bet and deal additional cards.
     */
    public BlackjackHand splitHand(int handIndex) {
        if (handIndex < 0 || handIndex >= activePlayerHands.size()) {
            throw new IndexOutOfBoundsException("Invalid hand index: " + handIndex);
        }
        if (!canAddHand()) {
            throw new IllegalStateException("Cannot split: maximum number of hands reached");
        }

        BlackjackHand originalHand = activePlayerHands.get(handIndex);
        Card movedCard = originalHand.removeCardForSplit();

        BlackjackHand newHand = new BlackjackHand(true);
        newHand.addCard(movedCard);

        activePlayerHands.add(handIndex + 1, newHand);
        return newHand;
    }

    public boolean areAllHandsFinished() {
        for (BlackjackHand hand : activePlayerHands) {
            if (!hand.isStood() && !hand.isBust() && !hand.isBlackjack()) {
                return false;
            }
        }
        return true;
    }

    public void clearHands() {
        activePlayerHands.clear();
    }
}