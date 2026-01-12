import logic.Client;
import logic.Serveur;
import view.Carte;
import classesPrincipales.Rarete;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.concurrent.CountDownLatch;
import java.util.ArrayList;

/**
 * Unit tests for the Client class.
 * Tests client logic including card management and interactions with the server stub.
 */
public class ClientTest {

    private Client client;
    private StubServeur stubServeur;

    /**
     * Initializes the JavaFX Toolkit before all tests.
     * Required because Client uses ObservableList and creates Carte objects (JavaFX Nodes).
     * @throws InterruptedException if the latch is interrupted
     */
    @BeforeAll
    public static void initJavaFX() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(() -> latch.countDown());
        } catch (IllegalStateException e) {
            // Toolkit already initialized
            latch.countDown();
        }
        latch.await();
    }

    /**
     * Sets up the test environment before each test.
     * Creates a new Client (using default constructor) and injects a StubServeur.
     */
    @BeforeEach
    public void setUp() {
        // Use default constructor to avoid triggering database/music logic
        client = new Client();
        
        stubServeur = new StubServeur();
        client.setServeur(stubServeur);
        
        // Initialize lists
        client.setCollection(FXCollections.observableArrayList());
        // Initialize Hand with 5 empty cards (ID -1)
        ObservableList<Carte> main = FXCollections.observableArrayList();
        for(int i=0; i<5; i++) {
            // Warning: This constructor must support a null client or handle it internally
            // If it crashes here too, use the long constructor.
            main.add(new Carte(50, true)); 
        }
        client.setMainJoueur(main);
    }

    /**
     * Helper method to create a valid card with all necessary fields.
     * Avoids NPE on image path and ensures correct ID.
     * @param id The ID to assign to the mock card.
     * @return A valid Carte object initialized for testing.
     */
    private Carte createMockCard(int id) {
        return new Carte(
            "Test Card",    // Title
            10,             // HP
            10,             // ATK
            "test.png",     // Image Path (Non-null to avoid NPE)
            Rarete.COMMUNE, // Rarity
            "Description",  // Description
            50,             // Size
            false,          // isFaceDown
            false,          // isInHand
            id,             // CORRECT ID
            this.client     // <--- CORRECTION HERE: Passing the real client, not null!
        );
    }

    /**
     * Tests basic getters and setters for client properties.
     * Verifies that values set via setters are correctly retrieved via getters.
     */
    @Test
    public void testGettersSetters() {
        client.setId(10);
        client.setNomUtilisateur("TestUser");
        client.setEstBot(true);

        assertEquals(10, client.getId(), "ID should be 10");
        assertEquals("TestUser", client.getNomUtilisateur(), "Username should be TestUser");
        assertTrue(client.getEstBot(), "Bot status should be true");
    }

    /**
     * Tests adding a new card to the collection.
     * Verifies that the card is added to the collection list and updated in the hand 
     * if there is an empty slot (Rarete.AUCUNE).
     */
    @Test
    public void testObtientUneCarte() {
        // Create a valid test card with ID 5
        Carte newCard = createMockCard(5);
        
        // Pre-fill collection with empty cards up to index 9 (ID 10)
        // so that index 4 (ID 5) exists.
        for(int i=0; i<10; i++) {
             // Use createMockCard with dummy ID (e.g., 50) to act as empty slot if needed
             // or simply use the short constructor if it creates empty slots safely
             client.getCollection().add(new Carte(50, false));
        }

        // Execute
        client.obtientUneCarte(newCard);

        // Verify Collection Update
        // ID 5 corresponds to index 4 (5-1)
        assertEquals(5, client.getCollection().get(4).getId(), "Card at index 4 (ID 5) should be updated");

        // Verify Hand Update (Should replace the first empty slot)
        assertEquals(5, client.getMainJoueur().get(2).getId(), "First slot (Index 2 in tabOrdre) should be updated to ID 5");
        
        // Verify Server Call
        assertTrue(stubServeur.addMainCalled, "Serveur.ajouterMain should have been called");
        assertEquals("5", stubServeur.lastCardId, "Serveur should receive the correct card ID");
    }

    /**
     * Tests removing a card from the collection.
     * Verifies that the card is removed from the hand and server is notified.
     */
    @Test
    public void testSuppressionCarteCollection() {
        // Setup: Add a card to collection and hand
        Carte cardToRemove = createMockCard(5);
        
        // Pre-fill collection
        for(int i=0; i<10; i++) {
             client.getCollection().add(new Carte(50, false));
        }
        client.getCollection().set(4, cardToRemove);
        
        // Put it in hand at index 2 (first visual slot)
        client.getMainJoueur().set(2, cardToRemove);

        // Execute
        client.suppressionCarteCollection(5);

        // Verify Collection
        // Should be replaced by empty card (ID -1)
        assertEquals(-1, client.getCollection().get(4).getId(), "Card should be replaced by empty card in collection");

        // Verify Hand
        // Should be replaced by empty card (ID -1)
        assertEquals(-1, client.getMainJoueur().get(2).getId(), "Card should be removed from hand");

        // Verify Server Call
        assertTrue(stubServeur.removeMainCalled, "Serveur.retirerMain should have been called");
    }

    /**
     * Tests adding a card that is not yet in the collection structure.
     * Ensures the card is added to the list and the server is notified.
     */
    @Test
    public void testObtientUneCarteHorsCollection() {
        // Create valid card with ID 99
        Carte newCard = createMockCard(99);

        // Execute
        client.obtientUneCarteHorsCollection(newCard);

        // Verify Collection
        assertTrue(client.getCollection().contains(newCard), "Collection should contain the new card");

        // Verify Hand
        assertEquals(99, client.getMainJoueur().get(2).getId(), "Hand should be updated with new card");

        // Verify Server
        assertTrue(stubServeur.addMainCalled, "Serveur.ajouterMain should be called");
    }

    // =========================================================================
    // STUB CLASS
    // =========================================================================

    /**
     * A Stub implementation of Serveur to capture calls from Client.
     */
    class StubServeur extends Serveur {
        public boolean addMainCalled = false;
        public boolean removeMainCalled = false;
        public String lastCardId = "";

        /**
         * Constructor for the StubServeur.
         * Calls the super constructor with null values to avoid real network initialization.
         */
        public StubServeur() {
            super(null, null, null);
        }

        /**
         * Overrides the disconnection method to prevent application exit during tests.
         */
        @Override
        public void seDeconnecter() {
            // We do NOTHING.
            // Especially no System.exit(0) because that would kill the JUnit test.
            System.out.println("StubServeur: seDeconnecter appelé (ignoré pour le test)");
        }

        /**
         * Mocks the adding of a card to the hand.
         * Records the call for verification.
         * @param idCarte The ID of the card being added.
         */
        @Override
        public void ajouterMain(String idCarte) {
            this.addMainCalled = true;
            this.lastCardId = idCarte;
        }

        /**
         * Mocks the removal of a card from the hand.
         * Records the call for verification.
         * @param idCarte The ID of the card being removed.
         */
        @Override
        public void retirerMain(String idCarte) {
            this.removeMainCalled = true;
            this.lastCardId = idCarte;
        }
        
        /**
         * Mocks the retrieval of a client object.
         * Returns a basic client object with the requested ID.
         * @param id The client ID to retrieve.
         * @return A new Client object with the specified ID.
         */
        @Override
        public Client getClient(String id) {
            // Return a dummy client for combat/exchange lists
            Client c = new Client();
            c.setId(Integer.parseInt(id));
            return c;
        }
    }
}