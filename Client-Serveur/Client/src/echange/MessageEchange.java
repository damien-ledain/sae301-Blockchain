package echange;

import logic.Client;

public class MessageEchange {

    private Client clientDemandeur;
    private int idCarteClientDemandeur;
    private int carteQueDemandeClient;

    // --- Constructor ---
    /**
     * Constructor for the MessageEchange class.
     * Initializes the exchange message with the requester, the requested card, and the offered card.
     * @param clientDemandeur The client who initiates the exchange.
     * @param carteQueDemandeClient The ID of the card that the client wants to receive.
     * @param idCarteClientDemandeur The ID of the card that the client is offering.
     */
    public MessageEchange(Client clientDemandeur, int carteQueDemandeClient, int idCarteClientDemandeur) {
        this.clientDemandeur = clientDemandeur;
        this.idCarteClientDemandeur = idCarteClientDemandeur;
        this.carteQueDemandeClient = carteQueDemandeClient;
    }

    // --- Getters ---
    /**
     * Retrieves the client who initiated the exchange request.
     * @return The client object representing the requester.
     */
    public Client getClientDemandeur() {
        return clientDemandeur;
    }

    /**
     * Retrieves the ID of the card offered by the requesting client.
     * @return The integer ID of the offered card.
     */
    public int getIdCarteClientDemandeur() {
        return idCarteClientDemandeur;
    }

    /**
     * Retrieves the ID of the card that the client wants to obtain.
     * @return The integer ID of the requested card.
     */
    public int getCarteQueDemandeClient() {
        return carteQueDemandeClient;
    }

    // --- Setters ---
    /**
     * Sets the client who initiates the exchange request.
     * @param clientDemandeur The new client object to set as the requester.
     */
    public void setClientDemandeur(Client clientDemandeur) {
        this.clientDemandeur = clientDemandeur;
    }

    /**
     * Sets the ID of the card offered by the requesting client.
     * @param idCarteClientDemandeur The new card ID to be offered.
     */
    public void setIdCarteClientDemandeur(int idCarteClientDemandeur) {
        this.idCarteClientDemandeur = idCarteClientDemandeur;
    }

    /**
     * Sets the ID of the card that the client wants to obtain.
     * @param carteQueDemandeClient The new card ID to be requested.
     */
    public void setCarteQueDemandeClient(int carteQueDemandeClient) {
        this.carteQueDemandeClient = carteQueDemandeClient;
    }
}