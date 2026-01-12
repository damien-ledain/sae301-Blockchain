import logic.Serveur;
import logic.RetourServeur;
import logic.Client;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;

/**
 * Unit tests for the Serveur class.
 * Uses a dynamic port (0) to avoid "Address already in use" errors.
 */
public class ServeurTest {

    private Serveur serveur;
    private Thread dummyServerThread;
    private boolean serverRunning = true;
    
    private int dynamicPort; 
    private ServerSocket serverSocket;

    // =========================================================
    // CLASSE INTERNE "TestableServeur"
    // Elle sert juste à empêcher le System.exit(0) du vrai Serveur
    // =========================================================
    class TestableServeur extends Serveur {
        public TestableServeur(RetourServeur r, javafx.stage.Stage s, Client c) {
            super(r, s, c);
        }

        @Override
        public void seDeconnecter() {
            // On surcharge cette méthode pour NE RIEN FAIRE.
            // Cela empêche le System.exit(0) de se lancer quand le test coupe la connexion.
            System.out.println("TestableServeur : Déconnexion interceptée (Pas de crash).");
            this.connectedToServeur = false;
        }
    }
    // =========================================================

    /**
     * Sets up the test environment before each test.
     * Starts a dummy server on a RANDOM free port.
     */
    @BeforeEach
    public void setUp() throws InterruptedException, IOException {
        // CORRECTION ICI : On utilise TestableServeur au lieu de new Serveur(...)
        serveur = new TestableServeur(new RetourServeur(), null, null);

        // 1. Création du socket sur le port 0 (le système choisit un port libre)
        serverSocket = new ServerSocket(0);
        
        // 2. On récupère le port qui a été choisi
        dynamicPort = serverSocket.getLocalPort();

        // Latch to ensure server is ready to accept
        CountDownLatch serverReadyLatch = new CountDownLatch(1);
        serverRunning = true;

        dummyServerThread = new Thread(() -> {
            // Signal that the thread has started using the existing socket
            serverReadyLatch.countDown();

            while (serverRunning && !serverSocket.isClosed()) {
                try {
                    // Accept connections on the ALREADY created socket
                    Socket clientSocket = serverSocket.accept();
                    
                    if(clientSocket != null && !clientSocket.isClosed()){
                        clientSocket.getOutputStream().write("RETURN ID\n0\n".getBytes());
                        clientSocket.getOutputStream().flush();
                    }
                } catch (IOException e) {
                    // Silent catch (socket closed during test end)
                }
            }
        });
        dummyServerThread.start();

        // Wait for the thread to be actually running
        serverReadyLatch.await(); 
    }

    /**
     * Cleans up after each test.
     * Closes the socket to free the port immediately.
     */
    @AfterEach
    public void tearDown() {
        serverRunning = false;
        
        // 1. Close the ServerSocket explicitly
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // 2. Stop the thread
        if(dummyServerThread != null) {
            dummyServerThread.interrupt();
        }
    }

    /**
     * Tests the default values of the Serveur instance upon creation.
     */
    @Test
    public void testInitialState() {
        assertFalse(serveur.connectedToServeur, "Should not be connected initially");
        assertEquals(0, serveur.Id, "Initial ID should be 0");
        assertEquals("none", serveur.nom, "Initial name should be 'none'");
    }

    /**
     * Tests the connection capability of the Serveur class.
     * Uses the dynamic port retrieved in setUp().
     */
    @Test
    public void testSeConnecterSuccess() {
        // Connect to the dynamic port
        boolean result = serveur.seConnecter("127.0.0.1", dynamicPort, false);
        
        if (!result) {
            System.out.println("DEBUG: Connection failed to port " + dynamicPort);
        }

        assertTrue(result, "Connection should return true on success");
        assertTrue(serveur.connectedToServeur, "connectedToServeur flag should be true");
        assertEquals("127.0.0.1", serveur.host, "Host should be updated");
        assertEquals(dynamicPort, serveur.port, "Port should be updated");
    }

    /**
     * Tests the connection failure when the port is invalid.
     */
    @Test
    public void testSeConnecterInvalidPort() {
        boolean result = serveur.seConnecter("127.0.0.1", -1, false);
        assertFalse(result, "Connection should fail with negative port");
        assertFalse(serveur.connectedToServeur, "Should not be connected");
    }
}