package logic;

import java.io.File;
import java.util.ArrayList;
import block.Block;
import block.BlockCombat;
import block.BlockCreationCarte;
import block.BlockDebloquageCarte;
import block.BlockEchange;
import block.BlockSuppressionCarte;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.image.Image;
import view.Carte;
import classesPrincipales.Rarete;

public class RequetesBaseDeDonnees {
	
	
	/**
	 * Retrieves a card by its ID from the server.
	 * * @param i The unique identifier of the card.
	 * @param taille The size dimension for the card display.
	 * @param estDansMain True if the card is currently in the player's hand.
	 * @param estRetournee True if the card is face down.
	 * @param clientPrincipal The main client instance handling the server connection.
	 * @return The Carte object retrieved from the server.
	 */
	public static Carte getCarteWithId(int i, int taille,boolean estDansMain,boolean estRetournee,Client clientPrincipal)
	{
	    Carte carteRecupServeur = clientPrincipal.getServeur().getCarte(""+i,taille,estRetournee,estDansMain,clientPrincipal);
		return carteRecupServeur;
	}
	
	/**
	 * Reconstructs the player's full card collection.
	 * Fetches the list of card IDs from the server and populates an ObservableList.
	 * * @param clientPrincipal The main client instance.
	 * @param id The ID of the player whose collection is being retrieved.
	 * @return An ObservableList containing the player's cards (or placeholders for empty slots).
	 */
	public ObservableList<Carte> reconstituerCollectionJoueur(Client clientPrincipal,int id)
	{

		ArrayList<Integer> recupColl = clientPrincipal.getServeur().recupererCollectionClient(""+id);

		ObservableList<Carte> collection = FXCollections.observableArrayList();

		for(int k=0;k<recupColl.size();k++)
		{
			if(recupColl.get(k)!=0)
			{
				collection.add(getCarteWithId(recupColl.get(k),50,false,false,clientPrincipal));
			}
			else{
				collection.add(new Carte(50,false));
			}
		}

		return collection;
	}
	
	/**
	 * Reconstructs the player's hand (deck) based on server data.
	 * Updates the collection status and organizes the cards into specific slots for the UI.
	 * * @param collection The existing collection of cards to update (marking cards as "in hand").
	 * @param clientPrincipal The main client instance.
	 * @return An ObservableList containing the cards currently in the player's hand.
	 */
	public ObservableList<Carte> reconstituerMainJoueur(ObservableList<Carte> collection,Client clientPrincipal)
	{
		ArrayList<Integer> recupMain = clientPrincipal.getServeur().recupererMain(""+clientPrincipal.getId());
		
		ObservableList<Carte> main = FXCollections.observableArrayList();

		for(int k=0;k<recupMain.size();k++)
		{
			main.add(getCarteWithId(recupMain.get(k),50,false,false,clientPrincipal));
		}
		
		for (Carte c : collection)
		{
			if(recupMain.contains(c.getId()))
			{
				c.setEstDansMain(true);
			}
		} 
		
		int tabOrdre[]= {2,3,1,4,0};
		Carte tabMain[] = {null,null,null,null,null};
		
		if(main.size()==5)
		{
			clientPrincipal.reorganiserLaMainDuJoueur(main);
			return main;
		}else
		{
			for(int k=0;k<main.size();k++)
			{
				tabMain[tabOrdre[k]]= main.get(k);
			}
			for(int k=main.size();k<5;k++)
			{
				tabMain[tabOrdre[k]]= new Carte(50,true);
			}
			
			ObservableList<Carte> mainFinale = FXCollections.observableArrayList();
			for(int k=0;k<5;k++)
			{
				mainFinale.add(tabMain[k]);
			}
			return mainFinale;
		}
		
	}

}