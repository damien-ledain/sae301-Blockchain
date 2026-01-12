import logic.RequetesBaseDeDonnees;
import logic.Client;
import logic.Serveur;
import logic.RetourServeur;
import view.Carte;
import classesPrincipales.Rarete;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import static org.junit.jupiter.api.Assertions.*;

import javafx.application.Platform;
import javafx.collections.ObservableList;
import java.util.ArrayList;
import java.util.concurrent.CountDownLatch;

/**
 * Unit tests for the RequetesBaseDeDonnees class.
 * Tests data retrieval and collection reconstruction logic without network calls.
 */
public class RequetesBaseDeDonneesTest {

    private RequetesBaseDeDonnees requetes = new RequetesBaseDeDonnees();

    /**
     * Initializes the JavaFX Toolkit before all tests.
     * Required because RequetesBaseDeDonnees creates Carte objects (JavaFX Nodes)
     * and uses ObservableList.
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
     * Tests the retrieval of a single card by its ID.
     * Verifies that the method correctly calls the server and returns the card object.
     */
    @Test
    public void testGetCarteWithId() {
        // Setup Mocks
        StubServeur mockServeur = new StubServeur();
        StubClient mockClient = new StubClient(mockServeur);

        // Execute
        Carte result = RequetesBaseDeDonnees.getCarteWithId(10, 50, false, false, mockClient);

        // Verify
        assertNotNull(result, "The returned card should not be null");
        assertEquals(10, result.getId(), "The card ID should match the requested ID");
    }

    /**
     * Tests the reconstruction of a player's collection.
     * Verifies that the list is correctly populated based on server data.
     * Note: Empty slots created via new Carte(50, false) typically return ID -1.
     */
    @Test
    public void testReconstituerCollectionJoueur() {
        // Setup Mocks
        StubServeur mockServeur = new StubServeur();
        // Simulate a collection: [1, 0, 2] (Card 1, Empty, Card 2)
        mockServeur.setMockCollectionData(new ArrayList<>() {{
            add(1);
            add(0);
            add(2);
        }});
        StubClient mockClient = new StubClient(mockServeur);

        // Execute
        ObservableList<Carte> collection = requetes.reconstituerCollectionJoueur(mockClient, 123);

        // Verify
        assertNotNull(collection, "Collection should not be null");
        assertEquals(3, collection.size(), "Collection size should match server data");
        
        // Check content
        assertEquals(1, collection.get(0).getId(), "First item should be card ID 1");
        
        // The code creates 'new Carte(50, false)' for empty slots.
        // The ID of this object defaults to -1.
        assertEquals(-1, collection.get(1).getId(), "Second item should be an empty slot (ID -1)");
        
        assertEquals(2, collection.get(2).getId(), "Third item should be card ID 2");
    }

    /**
     * Tests the reconstruction of a player's hand.
     * Verifies that the hand is filled to 5 cards, padding with empty cards if necessary.
     */
    @Test
    public void testReconstituerMainJoueurIncompleteHand() {
        // Setup Mocks
        StubServeur mockServeur = new StubServeur();
        // Simulate a hand with only 2 cards: [5, 6]
        mockServeur.setMockMainData(new ArrayList<>() {{
            add(5);
            add(6);
        }});
        StubClient mockClient = new StubClient(mockServeur);
        
        ObservableList<Carte> emptyCollection = javafx.collections.FXCollections.observableArrayList();

        // Execute
        ObservableList<Carte> main = requetes.reconstituerMainJoueur(emptyCollection, mockClient);

        // Verify logic: The code fills the hand to 5 cards using specific indices
        assertNotNull(main, "Hand should not be null");
        assertEquals(5, main.size(), "Hand should always contain 5 cards");
        
        // Check known cards (Logic: tabOrdre[] = {2,3,1,4,0})
        // Index 2 should receive the first card (ID 5)
        // Index 3 should receive the second card (ID 6)
        assertEquals(5, main.get(2).getId(), "Card 5 should be at index 2");
        assertEquals(6, main.get(3).getId(), "Card 6 should be at index 3");
        
        // Check padding
        // Empty slots (new Carte(50, true)) default to ID -1
        assertEquals(-1, main.get(0).getId(), "Index 0 should be empty (ID -1)");
        assertEquals(-1, main.get(1).getId(), "Index 1 should be empty (ID -1)");
        assertEquals(-1, main.get(4).getId(), "Index 4 should be empty (ID -1)");
    }

    // =========================================================================
    // STUB CLASSES (Mocking dependencies)
    // =========================================================================

    /**
     * A Stub implementation of Client to isolate tests.
     */
    class StubClient extends Client {
        private Serveur serveur;

        /**
         * Constructor for StubClient.
         * Initializes a client with a mocked server connection.
         * @param s The mocked server instance.
         */
        public StubClient(Serveur s) {
            super(); 
            this.serveur = s;
        }

        /**
         * Returns the associated mocked server.
         * @return The Serveur instance.
         */
        @Override
        public Serveur getServeur() {
            return this.serveur;
        }

        /**
         * Returns a fixed dummy ID for testing purposes.
         * @return The integer 999.
         */
        @Override
        public int getId() {
            return 999;
        }
    }

    /**
     * A Stub implementation of Serveur to simulate network responses.
     */
    class StubServeur extends Serveur {
        private ArrayList<Integer> mockCollectionData = new ArrayList<>();
        private ArrayList<Integer> mockMainData = new ArrayList<>();

        /**
         * Constructor for StubServeur.
         * Initializes with null dependencies as they are not needed for stubbed methods.
         */
        public StubServeur() {
            super(null, null, null); 
        }

        /**
         * Overrides the disconnection method to prevent application termination during tests.
         */
        @Override
        public void seDeconnecter() {
            // Block System.exit(0)
        }

        /**
         * Sets the mocked data to be returned by collection retrieval methods.
         * @param data An ArrayList of integers representing card IDs in the collection.
         */
        public void setMockCollectionData(ArrayList<Integer> data) {
            this.mockCollectionData = data;
        }

        /**
         * Sets the mocked data to be returned by hand retrieval methods.
         * @param data An ArrayList of integers representing card IDs in the hand.
         */
        public void setMockMainData(ArrayList<Integer> data) {
            this.mockMainData = data;
        }

        /**
         * Simulates retrieving a card from the server.
         * Returns a properly initialized Carte object with the specified ID.
         * @param idCarte The ID of the card as a string.
         * @param taille The size of the card.
         * @param estRetournee True if the card is face down.
         * @param estDansMain True if the card is in the hand.
         * @param cp The associated client.
         * @return A valid Carte object or a default placeholder on error.
         */
        @Override
        public Carte getCarte(String idCarte, int taille, boolean estRetournee, boolean estDansMain, Client cp) {
            try {
                int id = Integer.parseInt(idCarte);
                
                // Use the full constructor to ensure the ID is set correctly
                return new Carte(
                    "Titre Test",   
                    10,             
                    10,             
                    "1.png",        
                    Rarete.COMMUNE, 
                    "Description",  
                    taille, 
                    estRetournee, 
                    estDansMain, 
                    id,             
                    cp
                );
                
            } catch (Exception e) {
                return new Carte(50, false);
            }
        }

        /**
         * Simulates retrieving the client's card collection.
         * @param idClient The client ID.
         * @return The pre-configured mock collection data.
         */
        @Override
        public ArrayList<Integer> recupererCollectionClient(String idClient) {
            return mockCollectionData;
        }

        /**
         * Simulates retrieving the client's hand (deck).
         * @param idClient The client ID.
         * @return The pre-configured mock hand data.
         */
        @Override
        public ArrayList<Integer> recupererMain(String idClient) {
            return mockMainData;
        }
    }
}