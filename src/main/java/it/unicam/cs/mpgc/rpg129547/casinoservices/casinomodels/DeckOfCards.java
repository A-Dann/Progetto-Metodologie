package it.unicam.cs.mpgc.rpg129547.casinoservices.casinomodels;

import java.util.*;

public class DeckOfCards
{
    private final List<Card> deck;
    private final int numberOfDecks;

    public DeckOfCards(int numberOfDecks){
        this.deck = new ArrayList<>();
        this.numberOfDecks = numberOfDecks;
        generateDeck(this.numberOfDecks);
        shuffleDeck();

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
    public Card estraiCarta(){

        if(deck.isEmpty()) {
            generateDeck(numberOfDecks);
            shuffleDeck();
        }

        return deck.removeFirst();
    }
}








