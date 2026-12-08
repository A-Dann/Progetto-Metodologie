package it.unicam.cs.mpgc.rpg129547.models.casino;

import java.util.*;

public class CardsShoe
{
    private final List<Card> deck;
    private final Random random = new Random();
    private final int numberOfDecks;
    private final int minCardsLeft;
    private boolean cutCardReached;

    public CardsShoe(int numberOfDecks) {
        if (numberOfDecks < 2) {
            throw new IllegalArgumentException("At least 2 decks of cards");
        }

        this.numberOfDecks = numberOfDecks;
        this.deck = new ArrayList<>();
        this.minCardsLeft = (numberOfDecks * 52) * 22 / 100;
        resetShoe();
    }

    public final void resetShoe() {
        generateDeck(numberOfDecks);
        shuffleDeck();
        this.cutCardReached = false;
    }

    /**
     * Creates as many complete decks as specified by the
     * @param numberOfDecks parameter.
     */
    private void generateDeck(int numberOfDecks) {
        deck.clear();
        // Loop to create multiple decks
        for (int i = 0; i < numberOfDecks; i++) {
            // Loops through the suits
            for (Card.Suits suit : Card.Suits.values()) {
                // Loops through the ranks
                for (Card.Ranks rank : Card.Ranks.values()) {
                    deck.add(new Card(suit, rank));
                }
            }
        }
    }

    private void shuffleDeck(){
        Collections.shuffle(deck);
    }

    /**
     * Checks if the deck contains at least one card.
     * If empty, it regenerates and shuffles the deck.
     * @return the top card of the deck.
     */
    public Card extractCard() {
        if (deck.isEmpty()) {
            throw new IllegalStateException("Shoe is empty");
        }
        Card card = deck.removeLast();
        if (deck.size() <= minCardsLeft) {
            cutCardReached = true;
        }
        return card;
    }

    /**
     * Puts a card back into the shoe at a random position.
     */
    public void returnCard(Card card) {
        deck.add(random.nextInt(deck.size() + 1), card);
    }

    public boolean isCutCardReached() {
        return cutCardReached;
    }
}








