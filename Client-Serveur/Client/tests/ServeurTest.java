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
    // INTERNAL CLASS "TestableServeur"
    // It serves only to prevent the System.exit(0) of the real Serveur
    // =========================================================
    class TestableServeur extends Serveur {
        
        /**
         * Constructor for the TestableServeur class.
         * Initializes the server wrapper without modifying the superclass logic.
         * @param r The RetourServeur instance for handling messages.
         * @param s The JavaFX Stage (can be null for testing).
         * @param c The Client instance (can be null for testing).
         */
        public TestableServeur(RetourServeur r, javafx.stage.Stage s, Client c) {
            super(r, s, c);
        }

        /**
         * Overrides the disconnection method to prevent application termination.
         * This ensures the JUnit test runner does not exit when disconnection logic is triggered.
         */
        @Override
        public void seDeconnecter() {
            // We override this method to DO NOTHING.
            // This prevents System.exit(0) from launching when the test cuts the connection.
            System.out.println("TestableServeur : Disconnection intercepted (No crash).");
            this.connectedToServeur = false;
        }
    }
    // =========================================================

    /**
     * Sets up the test environment before each test.
     * Starts a dummy server on a RANDOM free port to ensure isolation between tests.
     * @throws InterruptedException If the thread waiting for the server start is interrupted.
     * @throws IOException If an I/O error occurs when creating the socket.
     */
    @BeforeEach
    public void setUp() throws InterruptedException, IOException {
        // CORRECTION HERE: We use TestableServeur instead of new Serveur(...)
        serveur = new TestableServeur(new RetourServeur(), null, null);

        // 1. Creation of the socket on port 0 (the system chooses a free port)
        serverSocket = new ServerSocket(0);
        
        // 2. We retrieve the port that was chosen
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
     * Closes the socket to free the port immediately and stops the dummy server thread.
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
     * Verifies that the server is not connected and fields are initialized correctly.
     */
    @Test
    public void testInitialState() {
        assertFalse(serveur.connectedToServeur, "Should not be connected initially");
        assertEquals(0, serveur.Id, "Initial ID should be 0");
        assertEquals("none", serveur.nom, "Initial name should be 'none'");
    }

    /**
     * Tests the connection capability of the Serveur class.
     * Uses the dynamic port retrieved in setUp() to verify a successful connection.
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
     * Ensures that providing an out-of-range port returns false and does not connect.
     */
    @Test
    public void testSeConnecterInvalidPort() {
        boolean result = serveur.seConnecter("127.0.0.1", -1, false);
        assertFalse(result, "Connection should fail with negative port");
        assertFalse(serveur.connectedToServeur, "Should not be connected");
    }
}