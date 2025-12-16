package Echanges;

import logic.Client;

public class MessageEchange {

    private Client clientDemandeur;
    private int idCarteClientDemandeur;
    private int carteQueDemandeClient;

    // --- Constructeur ---
    public MessageEchange(Client clientDemandeur, int carteQueDemandeClient, int idCarteClientDemandeur) {
        this.clientDemandeur = clientDemandeur;
        this.idCarteClientDemandeur = idCarteClientDemandeur;
        this.carteQueDemandeClient = carteQueDemandeClient;
    }

    // --- Getters ---
    public Client getClientDemandeur() {
        return clientDemandeur;
    }

    public int getIdCarteClientDemandeur() {
        return idCarteClientDemandeur;
    }

    public int getCarteQueDemandeClient() {
        return carteQueDemandeClient;
    }

    // --- Setters ---
    public void setClientDemandeur(Client clientDemandeur) {
        this.clientDemandeur = clientDemandeur;
    }

    public void setIdCarteClientDemandeur(int idCarteClientDemandeur) {
        this.idCarteClientDemandeur = idCarteClientDemandeur;
    }

    public void setCarteQueDemandeClient(int carteQueDemandeClient) {
        this.carteQueDemandeClient = carteQueDemandeClient;
    }
}