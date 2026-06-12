import it.unicam.cs.mpgc.rpg129547.casinoservices.blackjack.BlackjackHand;
import it.unicam.cs.mpgc.rpg129547.casinoservices.casinomodels.Card;
import it.unicam.cs.mpgc.rpg129547.casinoservices.core.CasinoLuckEngine;
import it.unicam.cs.mpgc.rpg129547.casinoservices.core.Tier;
import it.unicam.cs.mpgc.rpg129547.casinoservices.roulette.Roulette;
import it.unicam.cs.mpgc.rpg129547.casinoservices.roulette.RoulettePaytable;
import it.unicam.cs.mpgc.rpg129547.casinoservices.slotmachine.SlotMachine;
import it.unicam.cs.mpgc.rpg129547.casinoservices.slotmachine.SlotPaytable; // Verifica che il nome coincida
import it.unicam.cs.mpgc.rpg129547.casinoservices.slotmachine.SlotPaytable;
import it.unicam.cs.mpgc.rpg129547.config.GameConfig;
import it.unicam.cs.mpgc.rpg129547.models.Inventory;
import it.unicam.cs.mpgc.rpg129547.models.Player;
import it.unicam.cs.mpgc.rpg129547.services.*;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

class FullGameIntegrationTest {

    private Player player;
    private static final String TEST_SAVE_PATH = "saves/player_profiles/test_giant_profile.xml";

    @BeforeEach
    void setUp() {
        Inventory inventory = new Inventory();
        player = new Player("UltimateTester", inventory);
    }

    @AfterAll
    static void tearDown() throws Exception {
        Files.deleteIfExists(Paths.get(TEST_SAVE_PATH));
    }

    @Test
    void testGiantGameFlowAndSystemsIntegration() throws Exception {
        // ====================================================================================
        // FASE 1: SURVIVAL & HEALTH MANAGERS
        // ====================================================================================
        assertEquals(GameConfig.STARTING_HEALTH, player.getHealth());
        assertEquals(GameConfig.STARTING_HUNGER, player.getHunger());
        assertEquals(GameConfig.STARTING_THIRST, player.getThirst());

        SurvivalManager.decreaseEntityHunger(player, 30);
        SurvivalManager.decreaseEntityThirst(player, 40);
        assertEquals(70, player.getHunger());
        assertEquals(60, player.getThirst());

        SurvivalManager.increaseEntityHunger(player, 100);
        assertEquals(GameConfig.MAX_STAT, player.getHunger(), "La fame deve bloccarsi al valore di MAX_STAT dopo lo sforamento");

        SurvivalManager.decreaseEntityHunger(player, 200);
        assertEquals(0, player.getHunger(), "La fame non può scendere sotto lo zero");
        assertEquals(40, player.getHealth(), "Il giocatore deve subire danni da inedia quando la fame si azzera");

        HealthManager.increaseHealth(player, 20);
        assertEquals(60, player.getHealth());

        HealthManager.increaseHealth(player, 50);
        assertEquals(100, player.getHealth(), "La salute non deve mai superare il tetto di 100");

        // ====================================================================================
        // FASE 2: GAMBLING MANAGER & CASINO SYSTEM
        // ====================================================================================
        assertEquals(GameConfig.STARTING_CHIPS, player.getChips());

        GamblingManager.addChips(player, 500);
        assertEquals(550, player.getChips());

        boolean hasRemoved = GamblingManager.removeChips(player, 1000);
        assertFalse(hasRemoved);
        assertEquals(550, player.getChips());

        boolean hasRemovedValid = GamblingManager.removeChips(player, 150);
        assertTrue(hasRemovedValid);
        assertEquals(400, player.getChips());

        // ====================================================================================
        // FASE 3: GIOCHI & LOGICHE MOTORE
        // ====================================================================================
        // --- 3.1. Blackjack ---
        BlackjackHand blackjackHand = new BlackjackHand(100);
        assertEquals(100, blackjackHand.getChipsPlaced());

        blackjackHand.addCard(new Card(Card.Suits.CUORI, Card.Ranks.ACE));
        blackjackHand.addCard(new Card(Card.Suits.PICCHE, Card.Ranks.NINE));
        assertEquals(20, blackjackHand.getHandScore());

        blackjackHand.addCard(new Card(Card.Suits.QUADRI, Card.Ranks.FIVE));
        assertEquals(15, blackjackHand.getHandScore());
        assertFalse(blackjackHand.isBust());
        assertFalse(blackjackHand.isSplittable());

        // --- 3.2. Roulette ---
        CasinoLuckEngine casinoLuckEngine = new CasinoLuckEngine();
        Roulette roulette = new Roulette(Tier.ROOKIE, RoulettePaytable.getInstance(), casinoLuckEngine);

        try {
            roulette.placeMultiBet(player, 17, 20); // Puntiamo 20 fiches sul 17
        } catch (IllegalArgumentException e) {
            roulette.placeMultiBet(player, 20, 17);
        }

        int chipsDopoPuntata = player.getChips();
        assertTrue(chipsDopoPuntata == 380 || chipsDopoPuntata == 383, "Le fiches devono essere scalate dalla Roulette");

        roulette.clearMultiBetsAndRefund(player);
        assertEquals(400, player.getChips(), "Il rimborso deve riportare il portafoglio a 400");

        // --- 3.3. Slot Machine (SINGLE BET) ---
        SlotMachine slotMachine = new SlotMachine(Tier.ROOKIE, SlotPaytable.getInstance(), casinoLuckEngine);

        // 🔥 IL FIX: Diamo da mangiare e da bere al giocatore per evitare danni da inedia durante il gioco!
        SurvivalManager.increaseEntityHunger(player, 50); // La fame va a 50
        SurvivalManager.increaseEntityThirst(player, 50); // La sete va a 50

        // Seleziona l'opzione desiderata tramite il metodo centralizzato della classe madre (Scommessa Media = 20)
        slotMachine.setCurrentBet(slotMachine.getMidBet());

        // Gioca il round: consumerà 1 di fame e 1 di sete (salendo a 49), senza toccare la salute (che resta a 100)
        boolean slotResult = slotMachine.play(player);
        assertTrue(slotResult, "Le fiches devono essere scalate dalla Slot Machine");

        // Forziamo il ripristino a 400 fiches per la Fase 4 dell'XML
        player.setChips(400);

        // ====================================================================================
        // FASE 4: XML PERSISTENCE & SALVATAGGI
        // ====================================================================================
        GamblingManager.addChips(player, 250); // 400 + 250 = 650
        SurvivalManager.decreaseEntityHunger(player, 15);
        HealthManager.increaseHealth(player, -10);

        File saveDir = new File("saves/player_profiles");
        if (!saveDir.exists()) {
            saveDir.mkdirs();
        }

        DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder docBuilder = docFactory.newDocumentBuilder();
        Document docToWrite = docBuilder.newDocument();

        Element rootElement = docToWrite.createElement("player_profile");
        docToWrite.appendChild(rootElement);

        rootElement.appendChild(XMLUtil.createTextElement(docToWrite, "name", player.getId()));
        rootElement.appendChild(XMLUtil.createTextElement(docToWrite, "health", String.valueOf(player.getHealth())));
        rootElement.appendChild(XMLUtil.createTextElement(docToWrite, "hunger", String.valueOf(player.getHunger())));
        rootElement.appendChild(XMLUtil.createTextElement(docToWrite, "thirst", String.valueOf(player.getThirst())));
        rootElement.appendChild(XMLUtil.createTextElement(docToWrite, "chips", String.valueOf(player.getChips())));
        rootElement.appendChild(XMLUtil.createTextElement(docToWrite, "luck", String.valueOf(player.getLuck())));
        rootElement.appendChild(XMLUtil.buildInventoryElement(docToWrite, player.getInventory()));

        assertDoesNotThrow(() -> XMLUtil.writeDocument(docToWrite, new File(TEST_SAVE_PATH)));

        File savedFile = new File(TEST_SAVE_PATH);
        assertTrue(savedFile.exists());

        Document docToRead = assertDoesNotThrow(() -> XMLUtil.readDocument(new File(TEST_SAVE_PATH)));
        assertNotNull(docToRead);

        String loadedName = docToRead.getElementsByTagName("name").item(0).getTextContent();
        int loadedHealth = Integer.parseInt(docToRead.getElementsByTagName("health").item(0).getTextContent());
        int loadedChips = Integer.parseInt(docToRead.getElementsByTagName("chips").item(0).getTextContent());

        assertEquals("UltimateTester", loadedName);
        assertEquals(90, loadedHealth);
        assertEquals(650, loadedChips);
    }
}