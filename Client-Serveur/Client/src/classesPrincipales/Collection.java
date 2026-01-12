package classesPrincipales;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import echange.ProposerEchange;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Popup;
import javafx.stage.Stage;
import logic.Client;
import view.BottomNavBarre;
import view.ViewCarte;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import logic.RequetesBaseDeDonnees;
import view.Carte;

public class Collection {
	private Scene collection;
	private Stage primaryStage;
	private Client clientPrincipal;
	
	/**
	 * Constructor for the Collection class.
	 * Initializes the user interface, sets up the layout, navigation bar, and event listeners.
	 * * @param pm The primary stage of the application.
	 * @param cp The main client (user) associated with this collection.
	 */
	public Collection (Stage pm, Client cp)
	{
		primaryStage = pm;
		primaryStage.setTitle("K-CARTES - Collection");
		clientPrincipal = cp;
		BorderPane contener = new BorderPane();
		collection = new Scene(contener,primaryStage.getScene().getWidth(),primaryStage.getScene().getHeight());
		
		contener.setStyle("""
			    -fx-background-color: linear-gradient(to right, #D4F7E6 0%, #FFFFFF 10%, #FFFFFF 90%, #D4F7E6 100%);
			""");
		
		BottomNavBarre navBarre = new BottomNavBarre(collection, primaryStage, this.clientPrincipal,0);
		VBox collectionPlusNavBarre = new VBox(8,genererCollection("collection",
				collection,
				primaryStage,
				clientPrincipal,
				new JoueurChangeSaMain(),
				contener,new ProposerEchange(),
				new Client()),
				navBarre.getBottomNavBarre());
		
		collectionPlusNavBarre.setAlignment(Pos.CENTER);
		contener.setBottom(collectionPlusNavBarre);
		
		HBox top = new HBox(50);
        top.setAlignment(Pos.CENTER_LEFT);
		
		Label titreCreerCarte = new Label("Votre magnifique Collection "+ clientPrincipal.getNomUtilisateur()+" !");
		titreCreerCarte.styleProperty().bind(
            collection.widthProperty()
                     .multiply(35.0).divide(900)
                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );
		
		HBox revenirFleche = new HBox();
		    
	    Image fleche = new Image(getClass().getResourceAsStream("logos/revenirFleche.png"));
	    	ImageView flecheView = new ImageView(fleche);
	    	flecheView.setPickOnBounds(true);
	    	
	    	flecheView.fitWidthProperty().bind(collection.widthProperty().multiply(40.0).divide(900));
	    	flecheView.fitHeightProperty().bind(flecheView.fitWidthProperty());
	    	EcranAccueil.addHoverScale(flecheView, 1.15, 200);
	
	    	revenirFleche.getChildren().add(flecheView);
	    	
	    	HBox.setMargin(revenirFleche, new Insets(20,0,0,20));
	    	HBox.setMargin(titreCreerCarte, new Insets(20,0,0,0));
	    	
	    	revenirFleche.setOnMouseClicked(event -> {
	    		EcranAccueil ecranAccueil = new EcranAccueil(primaryStage, clientPrincipal);
		        primaryStage.setScene(ecranAccueil.getSceneEcranAccueil());
	        });
	    	
	    	top.getChildren().addAll(revenirFleche,titreCreerCarte);
		
		contener.setTop(top);
    	
	}
	
	/**
	 * Generates a VBox containing the visual representation of the collection.
	 * This method handles different contexts such as viewing, exchanging, or modifying the player's hand.
	 * * @param quelleScene The identifier for the current scene context (e.g., "echange1", "collection").
	 * @param scene The current scene.
	 * @param pm The primary stage.
	 * @param cp The main client.
	 * @param luiMeme The object handling the player changing their hand.
	 * @param contenerAChanger The parent container that might need updates.
	 * @param pe The exchange proposal object.
	 * @param client2 The second client involved in an exchange (if applicable).
	 * @return A VBox containing the generated collection UI.
	 */
	public static VBox genererCollection(String quelleScene, Scene scene, Stage pm,Client cp, JoueurChangeSaMain luiMeme, BorderPane contenerAChanger,ProposerEchange pe,Client client2) {
	    VBox collectionVBox = new VBox();
	    collectionVBox.setStyle("-fx-border-radius: 10; -fx-border-width: 3; -fx-border-color: #37966F; "
	            + "-fx-background-color: #D4F7E6; -fx-background-radius: 10; -fx-padding: 10 10; "
	            + "-fx-font-size: 16px;");
	     
	    collectionVBox.minWidthProperty().bind(scene.widthProperty().multiply(600).divide(1200));
	    collectionVBox.maxWidthProperty().bind(scene.widthProperty().multiply(600).divide(1200));
	    collectionVBox.maxHeightProperty().bind(scene.heightProperty().multiply(600).divide(900));
	    collectionVBox.setSpacing(10);
	    collectionVBox.setAlignment(Pos.CENTER);
	    collectionVBox.setPadding(new Insets(10));
	    
	    String titreString = "Collection";
	    if(quelleScene.equals("echange1"))
	    {
	    		titreString = "Votre collection";
	    }else if(quelleScene.equals("echange2"))
	    {
	    		titreString = "La collection de " + client2.getNomUtilisateur();
	    }
	    
	    Label titre = new Label(titreString);
	    titre.styleProperty().bind(
	    		scene.widthProperty()
	                .multiply(20.0).divide(900)
	                .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
	    );

	    Separator separator = new Separator();
	    separator.setStyle("-fx-background-color: #37966F; -fx-border-color: #37966F;");

	    GridPane grille = new GridPane();
	    grille.setAlignment(Pos.CENTER);

	    int nbColonnes = 3;
	    
	    ObservableList<Carte> collectionJoueur;
	    
	    if(quelleScene.equals("echange2"))
	    {
	    	RequetesBaseDeDonnees re = new RequetesBaseDeDonnees();

			collectionJoueur = re.reconstituerCollectionJoueur(cp,client2.getId());
	    }else
	    {
	    	collectionJoueur = cp.getCollection();
	    }
	    
	    int nbCartes = collectionJoueur.size();

	    double spacingBase = 15;
	    grille.setHgap(spacingBase);
	    grille.setVgap(spacingBase);

	    for (int i = 0; i < nbCartes; i++) {
	        Carte currentCarte = collectionJoueur.get(i);
	        Carte c;

	        if (currentCarte.getRarete() == Rarete.AUCUNE) {
	            c = new Carte(100, false);
	        } else {
	            c = EcranAccueil.copieCarte(currentCarte,cp);
	        }
	        c.setTailleCarte(100);
	        
	        String couleurEstDansMain = "blue";
	        if (c.getEstDansMain()== false) couleurEstDansMain = "transparent";
	        
	        StackPane carte;
	        if(c.getRarete()!=Rarete.AUCUNE && c.getEstDansMain()==true)
	        {
				carte = new StackPane(c.getSPCarte());
				carte.maxHeightProperty().bind(c.getTailleCarteProperty());
				carte.setStyle("-fx-background-color: blue ;" +
								"-fx-border-radius: 17;" +
								"-fx-background-radius: 17;" +
								"-fx-border-color: "+couleurEstDansMain+";" +
								"-fx-border-width: 5;");
	        }else
	        {
	        	carte = new StackPane(c.getSPCarte());
	        	carte.maxHeightProperty().bind(c.getTailleCarteProperty());
				carte.setStyle("-fx-background-color: transparent ;" +
		                       "-fx-border-radius: 17;" +
		                       "-fx-background-radius: 17;" +
		                       "-fx-border-color: transparent;" +
		                       "-fx-border-width: 5;");
	        }
	        
	        c.tailleCarteProperty().bind(
	                collectionVBox.widthProperty().subtract((nbColonnes + 3) * spacingBase)
	                        .divide(nbColonnes*1.5)
	        );
	        

	        switch(quelleScene)
	        {
	        case "utilisateur" :
		        	if(c.getRarete() != Rarete.AUCUNE)
		 	        {
				        EcranAccueil.addHoverScale(carte, 1.15, 200);
				       
				        carte.setOnMouseClicked(event -> {
							cp.getServeur().modifierCartePref(""+c.getId());
				        	 Utilisateur uti = new Utilisateur(pm,cp,c.getId());
				        	 pm.setScene(uti.getSceneUtilisateur());
				        });
		 	        }
		        	break;
	        case "echange1" :
		        	if(c.getRarete() != Rarete.AUCUNE)
		 	        {
				        EcranAccueil.addHoverScale(carte, 1.15, 200);
				       
				        carte.setOnMouseClicked(event -> {
				        		pe.setCarteAEchangerClient1(EcranAccueil.copieCarte(c,cp));
				        });
		 	        }
		        	break;
	        case "echange2" :
		        	if(c.getRarete() != Rarete.AUCUNE)
		 	        {
				        EcranAccueil.addHoverScale(carte, 1.15, 200);
				       
				        carte.setOnMouseClicked(event -> {
				        		pe.setCarteAEchangerClient2(EcranAccueil.copieCarte(c,cp));
				        });
		 	        }
		        	break;
	        case "collection" : 
		        	if(c.getRarete() != Rarete.AUCUNE)
		 	        {
				        EcranAccueil.addHoverScale(carte, 1.15, 200);
				       
				        carte.setOnMouseClicked(event -> {
				        	 
				        		 ViewCarte viewCarte = new ViewCarte(scene, EcranAccueil.copieCarte(c,cp));
				 	        	pm.setScene(viewCarte.getSceneViewCarte());
				        });
				        if (c.getId() > 50) {
				            creerPopUpCarteHorsCollection(carte, c,cp,grille,i);
				        }
				        
		 	        }
		        	break;
	        case "joueurChangement" :
		        	if(c.getRarete() != Rarete.AUCUNE)
		 	        {
				        EcranAccueil.addHoverScale(carte, 1.15, 200);
				       
				        if(c.getEstDansMain()==false)
				        {
							carte.setOnMouseClicked(event -> {
								if(luiMeme.getCartePourEchanger().contains(true))
								{
									int tabOrdre[]= {2,3,1,4,0};
									int index = luiMeme.getCartePourEchanger().indexOf(true);	

									int carteId = cp.getMainJoueur().get(tabOrdre[index]).getId();
									for (Carte carteTmpp : cp.getCollection()) {
										if (carteTmpp.getId() == carteId) {
											carteTmpp.setEstDansMain(false);
											break;
										}
									}					 
						
									int nouvelleCarteId = c.getId();
									for (Carte carteTmpp : cp.getCollection()) {
										if (carteTmpp.getId() == nouvelleCarteId) {
											carteTmpp.setEstDansMain(true);
											break;
										}
									}
									cp.getMainJoueur().set(tabOrdre[index],EcranAccueil.copieCarte(c,cp));

									cp.getServeur().retirerMain(""+carteId);
									cp.getServeur().ajouterMain(""+nouvelleCarteId);
									
									JoueurChangeSaMain joueurChangeSaMain = new JoueurChangeSaMain(pm, cp);
									joueurChangeSaMain.refresh(pm, cp, contenerAChanger);
								}
					        });
				        }
				        
		 	        }
		        	break;
	        }
	        
	        int ligne = i / nbColonnes;
	        int colonne = i % nbColonnes;
	        grille.add(carte, colonne, ligne);
	    }

	    ScrollPane scrollPane = new ScrollPane(grille);
	    scrollPane.setFitToWidth(true);
	    scrollPane.setPannable(true);
	    scrollPane.setStyle("-fx-background: D4F7E6; -fx-background-color: D4F7E6;");

	    collectionVBox.getChildren().addAll(titre, separator, scrollPane);

	    return collectionVBox;
	}
	

	/**
	 * Creates a popup menu for cards that are outside the collection.
	 * Allows deleting the card with a confirmation dialog.
	 * * @param carte The visual StackPane representation of the card.
	 * @param c The card object itself.
	 * @param cp The main client.
	 * @param collection The GridPane containing the collection of cards.
	 * @param i The index of the card.
	 */
	private static void creerPopUpCarteHorsCollection(StackPane carte, Carte c, Client cp, GridPane collection,int i) {

		Popup popup = new Popup();

		VBox popupContent = new VBox(12);
		popupContent.setAlignment(Pos.CENTER);
		popupContent.setStyle("""
				-fx-background-color: white;
				-fx-border-color: black;
				-fx-border-width: 1;
				-fx-background-radius: 10;
				-fx-border-radius: 10;
				-fx-padding: 10 15;
				""");

		Button btnSupprimer = new Button("Supprimer la carte");
		btnSupprimer.setStyle("""
				-fx-background-color: #82F3A0;
				-fx-text-fill: #37966F;
				-fx-font-weight: bold;
				-fx-font-size: 14px;
				-fx-background-radius: 10;
				-fx-border-radius: 10;
				-fx-padding: 8 16;
				""");

		DropShadow shadow = new DropShadow();
		shadow.setRadius(6);
		shadow.setOffsetX(3);
		shadow.setOffsetY(3);
		shadow.setColor(Color.rgb(0,0,0,0.35));
		popupContent.setEffect(shadow);

		// --- Deletion management with confirmation ---
		btnSupprimer.setOnAction(ev -> {
			Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
			alert.setTitle("Confirmation de suppression");
			alert.setHeaderText("Êtes-vous vraiment sûr de vouloir supprimer cette carte ?");

			ButtonType boutonConfirmer = new ButtonType("Supprimer");
			ButtonType boutonAnnuler = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);
			alert.getButtonTypes().setAll(boutonConfirmer, boutonAnnuler);

			DialogPane dialogPane = alert.getDialogPane();
			dialogPane.applyCss();
			ButtonBar buttonBar = (ButtonBar) dialogPane.lookup(".button-bar");
			if (buttonBar != null) {
				buttonBar.setButtonOrder(ButtonBar.BUTTON_ORDER_NONE); 
				buttonBar.setStyle("-fx-alignment: center;"); 
			}

			alert.showAndWait().ifPresent(reponse -> {
				if (reponse == boutonConfirmer) {
					cp.getServeur().supprimerCarte(""+c.getId());
					cp.suppresionCarteHorsCollection(c);
					decalerGrille(collection, carte, 3);
					popup.hide();
				}
				popup.hide();
			});
		});

		popupContent.getChildren().add(btnSupprimer);
		popup.getContent().add(popupContent);

		// --- Appearance/disappearance management with delay ---
		PauseTransition hideDelay = new PauseTransition(Duration.millis(100));
		hideDelay.setOnFinished(ev -> {
			if (!carte.isHover() && !popupContent.isHover()) {
				popup.hide();
			}
		});

		carte.setOnMouseEntered(ev -> {
			if (!popup.isShowing()) {
				double carteX = carte.localToScreen(carte.getBoundsInLocal()).getMinX()-15;
				double carteY = carte.localToScreen(carte.getBoundsInLocal()).getMaxY();
				popup.show(carte, carteX, carteY);
			}
		});

		carte.setOnMouseExited(ev -> hideDelay.playFromStart());
		popupContent.setOnMouseExited(ev -> hideDelay.playFromStart());
	}

	/**
	 * Rearranges the grid elements after a node is removed.
	 * Sorts the remaining nodes by visual order and recalculates their positions.
	 * * @param grille The GridPane to be rearranged.
	 * @param supprime The node that is being removed.
	 * @param nbColonnes The number of columns in the grid.
	 */
	private static void decalerGrille(GridPane grille, Node supprime, int nbColonnes) {

	    // 1) Remove the card
	    grille.getChildren().remove(supprime);

	    // 2) Retrieve a list sorted by visual order
	    List<Node> cartes = new ArrayList<>(grille.getChildren());
	    cartes.sort(Comparator.comparingInt(n ->
	        GridPane.getRowIndex(n) * nbColonnes +
	        GridPane.getColumnIndex(n)
	    ));

	    // 3) Recalculate positions
	    for (int i = 0; i < cartes.size(); i++) {
	        Node n = cartes.get(i);

	        int newRow = i / nbColonnes;
	        int newCol = i % nbColonnes;

	        GridPane.setRowIndex(n, newRow);
	        GridPane.setColumnIndex(n, newCol);
	    }
	}

	
	/**
	 * Retrieves the main scene of the collection.
	 * * @return The Scene object representing the collection view.
	 */
	public Scene getSceneCollection()
	{
		return this.collection;
	}
}