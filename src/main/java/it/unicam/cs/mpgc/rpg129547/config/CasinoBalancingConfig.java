package it.unicam.cs.mpgc.rpg129547.config;

public class CasinoBalancingConfig
{
    // SLOT MACHINE: SYMBOLS WEIGHT SHIFTS AND REEL BOOSTS
    // SYMBOLS SHIFT SHOULD ALWAYS ADD UP TO 0.
    public static final int SLOT_LOW_CHERRY        = -2;    public static final int SLOT_LOW_BAR    = 2;
    public static final int SLOT_LOW_LEMON         = -2;    public static final int SLOT_LOW_SEVEN  = 2;
    public static final int SLOT_LOW_REEL2_BOOST   = 6;
    public static final int SLOT_LOW_REEL3_BOOST   = 6;

    public static final int SLOT_MED_CHERRY        = -4;    public static final int SLOT_MED_BAR    = 3;
    public static final int SLOT_MED_LEMON         = -4;    public static final int SLOT_MED_SEVEN  = 5;
    public static final int SLOT_MED_REEL2_BOOST   = 14;
    public static final int SLOT_MED_REEL3_BOOST   = 14;

    public static final int SLOT_HIGH_CHERRY       = -8;    public static final int SLOT_HIGH_BAR   = 6;
    public static final int SLOT_HIGH_LEMON        = -8;    public static final int SLOT_HIGH_SEVEN = 10;
    public static final int SLOT_HIGH_REEL2_BOOST  = 24;
    public static final int SLOT_HIGH_REEL3_BOOST  = 24;

    // ROULETTE: CROUPIER VIRTUAL INTENTION AND LAUNCH PRECISION
    // Format: (CroupierIntention, SingleNumberPrecision, GroupBetPrecision)
    public static final int ROULETTE_LOW_INTENTION_CHANCE   = 40;
    public static final int ROULETTE_LOW_SINGLE_BET_CHANCE  = 10;
    public static final int ROULETTE_LOW_GROUP_BET_CHANCE   = 40;

    public static final int ROULETTE_MED_INTENTION_CHANCE   = 45;
    public static final int ROULETTE_MED_SINGLE_BET_CHANCE  = 15;
    public static final int ROULETTE_MED_GROUP_BET_CHANCE   = 45;

    public static final int ROULETTE_HIGH_INTENTION_CHANCE  = 50;
    public static final int ROULETTE_HIGH_SINGLE_BET_CHANCE = 20;
    public static final int ROULETTE_HIGH_GROUP_BET_CHANCE  = 50;

    // BLACKJACK: GAP FROM 21 UNDER WHICH THE LUCK STOPS HELPING,
    // AND CHANCE OF THE LUCK TRIGGERING ON EACH HIT OF THE PLAYER
    public static final int BJ_LOW_DEACTIVATE_GAP    = 4;
    public static final int BJ_MED_DEACTIVATE_GAP    = 3;
    public static final int BJ_HIGH_DEACTIVATE_GAP   = 0;

    public static final int BJ_LOW_CHANCE            = 15;
    public static final int BJ_MED_CHANCE            = 30;
    public static final int BJ_HIGH_CHANCE           = 50;
}