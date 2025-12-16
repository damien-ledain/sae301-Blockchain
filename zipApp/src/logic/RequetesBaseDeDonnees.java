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
import sae301_Groupe_k.Carte;
import sae301_Groupe_k.Rarete;

public class RequetesBaseDeDonnees {
	
	
	public static Carte getCarteWithId(int i, int taille,boolean estDansMain,boolean estRetournee,Client clientPrincipal)
	{
	    Carte carteRecupServeur = clientPrincipal.getServeur().getCarte(""+i,taille,estRetournee,estDansMain,clientPrincipal);
		return carteRecupServeur;
	}
	
	public ObservableList<Carte> reconstituerCollectionJoueur(int id,Client clientPrincipal,boolean client1)
	{

		ArrayList<Integer> recupColl = clientPrincipal.getServeur().recupererCollectionClient(""+clientPrincipal.getId());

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
	
	public int prochaineValeurIdCarte(int nouvelId)
	{
		//TODO rechercher la plus haute valeur d'id de carte dans la BDD et rajouter +1 pour avoir le nouvel ID
		return nouvelId;
	}
	
	public boolean verifierSiJoueurExisteDansBddAvecIdEtMdp(String saisieId, String saisieMdp)
	{
		String identifiant = "nathanlass06"; // Ou regarder s'il existe dans la BDD
		String Mdp = "damien";// Ou regarder s'il correspond à 1stKatana dans la BDD
		//TODO verifier dans la base de données si l'utilisateur existe
		
		if(saisieId.equals(identifiant)&& saisieMdp.equals(Mdp))
		{
			return true;
		}
		return true;
	}
	
	public Client reconstituerJoueurAvecIdEtMdp(String saisieId, String saisieMdp)
	{
		//TODO prendre les informations du client dans la base de données et créer le client avec
		Client nathan = new Client(1,"nathalass06","damien", "1stKatana",false,50,2,true,null);
		
		return nathan;
	}
	
	public static ObservableList<Client> recupererClientsConnectes()
	{
		//TODO : récuperer la liste de client connécté au lieu de la créer moi-même
		ObservableList<Client> collection = FXCollections.observableArrayList();
	
		
		collection.add(new Client(1, "nathanlass6", "1stKatana", "Nathan",false,-1,-1,false,null));
		/*
		collection.add(new Client(2, "pierredev", "StrongPass123", "Pierre", false,false));
		collection.add(new Client(3, "juliePower", "Rainbow22", "Julie", false,false));
		collection.add(new Client(4, "th3o", "SwordArt09", "Théo", false,false));
		collection.add(new Client(5, "emmaCraft", "PixelDream", "Emma", false,false));
		collection.add(new Client(6, "lucasBoss", "GalaxyRun", "Lucas", false,false));
		//collection.add(new Client(7, "claraCool", "OceanBlue", "Clara", false,false));
		//collection.add(new Client(8, "adamx", "DarkBlade", "Adam", false,false));s
		//collection.add(new Client(9, "lenaxx", "StarLight", "Léna", false,false));
		//collection.add(new Client(10, "zoeGame", "MoonFire", "Zoé", false,false));
		 */
		return collection;
	}
	
	public static ObservableList<Client> recupererBotsConnectes()
	{
		//TODO : récuperer la liste de client connécté au lieu de la créer moi-même
		ObservableList<Client> collection = FXCollections.observableArrayList();
	
		
		collection.add(new Client(1, "nathanlass6", "1stKatana", "NathanBot",true,-1,-1,false,null));
		/*
		collection.add(new Client(2, "pierredev", "StrongPass123", "Pierre", false,false));
		collection.add(new Client(3, "juliePower", "Rainbow22", "Julie", false,false));
		collection.add(new Client(4, "th3o", "SwordArt09", "Théo", false,false));
		collection.add(new Client(5, "emmaCraft", "PixelDream", "Emma", false,false));
		collection.add(new Client(6, "lucasBoss", "GalaxyRun", "Lucas", false,false));
		//collection.add(new Client(7, "claraCool", "OceanBlue", "Clara", false,false));
		//collection.add(new Client(8, "adamx", "DarkBlade", "Adam", false,false));
		//collection.add(new Client(9, "lenaxx", "StarLight", "Léna", false,false));
		//collection.add(new Client(10, "zoeGame", "MoonFire", "Zoé", false,false));
		 */
		return collection;
	}
	
	
	public static ObservableList<Block> recupererBlockChainHistoriqueJoueur() {
	    ObservableList<Block> collection = FXCollections.observableArrayList();

	    // Création de 100 blocks
	    for (int i = 0; i < 20; i++) {
	        collection.add(new BlockCombat("3162937" + i, true, 12, "Damien" + i, 52 + i, "Alexandre" + i));
	        collection.add(new BlockCombat("1762937" + i, false, 12, "Damien" + i, 52 + i, "Alexandre" + i));
	        collection.add(new BlockEchange("1762937" + i, 52 + i, "Carte" + i, 36 + i, "Alexandre" + i, 98 + i, "Alexandre98" + i));
	        collection.add(new BlockCreationCarte("1762937" + i, "Alexandre La Menace " + i, 14 + i));
	        collection.add(new BlockDebloquageCarte("1762937" + i, "Alexandre La Menace " + i, 45 + i));
	        collection.add(new BlockSuppressionCarte("1762937" + i, "Alexandre La Menace " + i, 45 + i));
	    }

	    return collection;
	}
	

}
