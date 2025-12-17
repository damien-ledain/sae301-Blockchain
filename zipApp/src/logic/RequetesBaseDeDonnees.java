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
