package combat;

import java.util.ArrayList;
import javafx.animation.RotateTransition;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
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
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import javafx.util.Duration;
import logic.Client;
import view.Carte;
import classesPrincipales.EcranAccueil;
import classesPrincipales.Historique;
import classesPrincipales.Rarete;
import javafx.application.Platform;
import logic.Serveur;

public class Combat {
	private Scene combat;
	private Stage primaryStage;
	private BorderPane contener;
	
	private Client clientPrincipal;
	private Client clientSecondaire;
	
	private ObservableList<Carte> mainJoueur1 = FXCollections.observableArrayList();
	private ObservableList<Carte> mainJoueur2 = FXCollections.observableArrayList();
	
	private ArrayList<Carte> attaqueClient1VersClient2;
	private ArrayList<Carte> attaqueClient2VersClient1;

	private int quiCommence;
	
	private HBox topCartes;
	private HBox bottomCartes;
	
	private boolean combatEnCours;
	private int quelJoueurAttaque;
	
	final String STYLE ="-fx-background-color: #FFD87A; -fx-background-radius: 10; -fx-padding: 10 10; "
            + "-fx-font-size: 16px; -fx-text-fill: #37966F;";
	
	ObservableList<Boolean> mainJoueur1Selectionne = FXCollections.observableArrayList(false, false, false, false, false);
	ObservableList<Boolean> mainJoueur2Selectionne = FXCollections.observableArrayList(false, false, false, false, false);
	
	private ArrayList<javafx.beans.InvalidationListener> listenersClient1 = new ArrayList<>();
	private ArrayList<javafx.beans.InvalidationListener> listenersClient2 = new ArrayList<>();
	
	private Animation animation;

	/**
	 * Constructor for the Combat class.
	 * Initializes the combat scene, sets up the UI components, and starts the combat logic based on who begins.
	 * * @param pm The primary stage of the application.
	 * @param cp The main client (the user).
	 * @param c2 The secondary client (the opponent).
	 * @param quiCommence An integer indicating who starts the turn (1 for main client, otherwise secondary).
	 */
	public Combat(Stage pm,Client cp, Client c2, int quiCommence)
	{
		primaryStage = pm;
		clientPrincipal = cp;

		clientPrincipal.changerMusique("bin/music/combat.wav");
		clientPrincipal.setInMenuCombat(false);

		Platform.runLater(() -> {
			primaryStage.setTitle("K-CARTES - Combat !");
		});
		clientSecondaire = c2;
		clientPrincipal.setEnCombat(true);
		animation = new Animation(this);
		clientPrincipal.setCombat(this);

		bottomCartes = new HBox(30);
		topCartes = new HBox(30);

		bottomCartes.setAlignment(Pos.BOTTOM_CENTER);
		topCartes.setAlignment(Pos.TOP_CENTER);

		contener = new BorderPane();
		contener.setStyle("-fx-background-color: linear-gradient(to top, #A6FCD4 0%, #FFFFFF 50%, #FFFFFF 60%, #FFB2B7 100%);");
		
		combat = new Scene(contener,primaryStage.getScene().getWidth(),primaryStage.getScene().getHeight());

		attaqueClient1VersClient2 = new ArrayList<Carte>();
		attaqueClient2VersClient1 = new ArrayList<Carte>();
		
		combatEnCours = true;
		
		misEnPlaceScene();
		
		Label labelTop = new Label("Main de "+clientSecondaire.getNomUtilisateur());
		labelTop.styleProperty().bind(
				combat.widthProperty()
                     .multiply(25.0).divide(900)
                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );
		Label labelBottom = new Label("Votre main");
		labelBottom.styleProperty().bind(
				combat.widthProperty()
                     .multiply(25.0).divide(900)
                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );
		
		VBox topPlusLabel = new VBox(5,labelTop,topCartes);
		VBox bottomPlusLabel = new VBox(5,bottomCartes,labelBottom);
		bottomPlusLabel.setAlignment(Pos.CENTER);
		topPlusLabel.setAlignment(Pos.CENTER);
		
		
		contener.setBottom(bottomPlusLabel);
		contener.setTop(topPlusLabel);
		
		BorderPane.setMargin(bottomCartes, new Insets(20));
		BorderPane.setMargin(topCartes, new Insets(20));
		
		
		
		Image quitterCombatI = new Image(getClass().getResourceAsStream("logos/close.png"));
	    	ImageView quitterCombatV = new ImageView(quitterCombatI);
	    	quitterCombatV.fitWidthProperty().bind(combat.widthProperty().multiply(20).divide(900)); 
	    	quitterCombatV.fitHeightProperty().bind(quitterCombatV.fitWidthProperty());
	
	    	// Square around the cross
	    	StackPane carreCroix = new StackPane(quitterCombatV);
	    	carreCroix.setPadding(new Insets(10));
	    	carreCroix.setStyle(
	    	    "-fx-border-color: #444;" +
	    	    "-fx-border-width: 2;" +
	    	    "-fx-border-radius: 8;" +
	    	    "-fx-background-radius: 8;" +
	    	    "-fx-background-color: rgba(255,255,255,0.8);"
	    	);
	    	
	    	carreCroix.setOnMouseClicked(event -> {
	    		Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
	        alert.setTitle("Arrêter le combat");
	        alert.setHeaderText("Êtes-vous sur de vouloir arrêter le combat ?"
	        		+ "\nArrêter le combat vous fera automatiquement perdre");
	
	        ButtonType boutonConfirmer = new ButtonType("Arrêter le combat");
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

					String idClientDemandeur;
					String idClientAccepteur;
					String demandeurAGagnee;
					if(quiCommence == 1)
					{
						idClientDemandeur = ""+clientSecondaire.getId();
						idClientAccepteur = ""+clientPrincipal.getId();
						demandeurAGagnee = "true";

					}else
					{
						idClientDemandeur = ""+clientPrincipal.getId();
						idClientAccepteur = ""+clientSecondaire.getId();
						demandeurAGagnee = "false";
					}

	            	int cartePerdue = quelleCartePerdu(false,true);
					clientPrincipal.getServeur().envoyerResultatCombattreCarte(idClientDemandeur,idClientAccepteur,demandeurAGagnee,""+cartePerdue);

					ResultatCombat rc = new ResultatCombat(primaryStage,clientPrincipal,cartePerdue,false,false);
					primaryStage.setScene(rc.getSceneResCombat());

	            }
	        });
        });
	
	    	// Center vertically to the left
	    	VBox boiteCroix = new VBox(carreCroix);
	    	boiteCroix.setAlignment(Pos.CENTER);
	    	boiteCroix.setPadding(new Insets(20));
	    	
	    	boiteCroix.setManaged(false);
	    	boiteCroix.setTranslateX(30);
	    	boiteCroix.setTranslateY(30);
	    	
	
	    	contener.setLeft(boiteCroix);
	    	
	    	
			this.quiCommence = quiCommence;
	    	
	    	if(quiCommence == 1)
	    	{
	    		phaseDeChoixClient1();
	    	}else
	    	{
				phaseDeChoixClient2();
				if(clientSecondaire.getEstBot())
				{
					quelJoueurAttaque = 2;
					relancerAttaque();
				}
	    	}
	}
	
	/**
	 * Sets up the visual elements of the scene.
	 * Loads the cards for both players and configures their display properties and event listeners.
	 */
	public void misEnPlaceScene()
	{
		for(Carte c : clientPrincipal.getMainJoueur())
		{
			if(c.getRarete()!= Rarete.AUCUNE)
				mainJoueur1.add(EcranAccueil.copieCarte(c, clientPrincipal));
			else
				mainJoueur1.add(new Carte(50,false));
		}
		
		ArrayList<Integer> mainInt = clientPrincipal.getServeur().recupererMain(""+clientSecondaire.getId());

		ArrayList<Carte> mainJoueur2Temp = new ArrayList<Carte>(); // New name !

		for(Integer i : mainInt)
		{
			mainJoueur2Temp.add(clientPrincipal.getServeur().getCarte(""+i,50,false,false,clientPrincipal));
		}

		while(mainJoueur2Temp.size() < 5) {
			mainJoueur2Temp.add(new Carte(50,false));
		}

		ArrayList<Carte> tmpListe = new ArrayList<Carte>();
		for(int k=0;k<5;k++)
		{
			tmpListe.add(new Carte(50,true));
		}
		
		int tabOrdre[]= {2,3,1,4,0};
		int acc = 0;
		
		for(int k=0;k<5;k++)
		{
			if(mainJoueur2Temp.get(k).getRarete()!=Rarete.AUCUNE)
			{
				tmpListe.set(tabOrdre[acc], mainJoueur2Temp.get(k));
				acc++;
			}
		}
		
		mainJoueur2.clear();
		mainJoueur2.addAll(tmpListe);

		Client.reorganiserLaMainDuJoueur(mainJoueur1);

		for (int k = 0; k < mainJoueur1.size(); k++) 
		{
			if(mainJoueur1.get(k).getRarete()!= Rarete.AUCUNE)
			{
				final int index = k;
			    Carte c = mainJoueur1.get(k);
	
			    c.tailleCarteProperty().bind(
			        combat.widthProperty().multiply(70.0 / 640.0)
			    );
	
			    StackPane bordure = new StackPane(c.getSPCarte());
			    bordure.setStyle("-fx-border-radius: 17;" +
			                     "-fx-border-width: 5;" +
			                     "-fx-border-color: blue;");
	
			    VBox tmp = new VBox(50, bordure);
			    tmp.setAlignment(Pos.BOTTOM_CENTER);
			    bottomCartes.getChildren().add(tmp);
			    EcranAccueil.addHoverScale(bordure, 1.05, 200);
	
			    bordure.styleProperty().bind(
		    	    Bindings.createStringBinding(() -> {
		    	        boolean estSelectionnee = mainJoueur1Selectionne.get(index);
		    	        boolean estActive = !bordure.isMouseTransparent(); // true if the card is activated
		    	        String couleur;

		    	        if (!estActive) {
		    	            couleur = "transparent"; // disabled -> transparent border
		    	        } else {
		    	            couleur = estSelectionnee ? "red" : "blue"; // otherwise normal color
		    	        }

		    	        return "-fx-background-color: " + couleur + ";" +
		    	               "-fx-border-color: " + couleur + ";" +
		    	               "-fx-border-width: 5;" +
		    	               "-fx-border-radius: 17;" +
		    	               "-fx-background-radius: 17;";
		    	    }, mainJoueur1Selectionne, bordure.mouseTransparentProperty())
		    	);
			    bordure.setOnMouseClicked(event -> {
			    	resetArraySelectionMainJoueur1();      // all set to false
			        mainJoueur1Selectionne.set(index, true); // current selection
			    });
			}else
			{
				Carte c = mainJoueur1.get(k);
				
			    c.tailleCarteProperty().bind(
			        combat.widthProperty().multiply(70.0 / 640.0)
			    );
				StackPane bordure = new StackPane(c.getSPCarte());
				bordure.setStyle("-fx-border-radius: 17;" +
				                     "-fx-border-width: 5;" +
				                     "-fx-border-color: transparent;");
			    VBox tmp = new VBox(50, bordure);
			    tmp.setAlignment(Pos.BOTTOM_CENTER);
			    bottomCartes.getChildren().add(tmp);
			}
		}
		for (int k = 0; k < mainJoueur2.size(); k++)
		{
			if(mainJoueur2.get(k).getRarete()!= Rarete.AUCUNE)
			{
			    final int index = k;
			    Carte c = mainJoueur2.get(k);
	
			    c.tailleCarteProperty().bind(
			        combat.widthProperty().multiply(70.0 / 640.0)
			    );
	
			    StackPane bordure = new StackPane(c.getSPCarte());
			    bordure.setStyle(
			        "-fx-border-radius: 17;" +
			        "-fx-border-width: 5;" +
			        "-fx-border-color: blue;"
			    );
	
			    VBox tmp = new VBox(50, bordure);
			    tmp.setAlignment(Pos.TOP_CENTER);
			    topCartes.getChildren().add(tmp);
	
			    EcranAccueil.addHoverScale(bordure, 1.05, 200);
	
			    bordure.styleProperty().bind(
		    	    Bindings.createStringBinding(() -> {
		    	        boolean estSelectionnee = mainJoueur2Selectionne.get(index);
		    	        boolean estActive = !bordure.isMouseTransparent(); // true if the card is activated
		    	        String couleur;

		    	        if (!estActive) {
		    	            couleur = "transparent"; // disabled -> transparent border
		    	        } else {
		    	            couleur = estSelectionnee ? "red" : "blue"; // otherwise normal color
		    	        }

		    	        return "-fx-background-color: " + couleur + ";" +
		    	               "-fx-border-color: " + couleur + ";" +
		    	               "-fx-border-width: 5;" +
		    	               "-fx-border-radius: 17;" +
		    	               "-fx-background-radius: 17;";
		    	    }, mainJoueur2Selectionne, bordure.mouseTransparentProperty())
		    	);
			    bordure.setOnMouseClicked(event -> {
			    	resetArraySelectionMainJoueur2();      // all set to false
			        mainJoueur2Selectionne.set(index, true); // current selection
			    });
			}else
			{
				Carte c = mainJoueur2.get(k);
				
			    c.tailleCarteProperty().bind(
			        combat.widthProperty().multiply(70.0 / 640.0)
			    );
			    StackPane bordure = new StackPane(c.getSPCarte());
			    bordure.setStyle(
			        "-fx-border-radius: 17;" +
			        "-fx-border-width: 5;" +
			        "-fx-border-color: transparent;"
			    );
	
			    VBox tmp = new VBox(50, bordure);
			    tmp.setAlignment(Pos.TOP_CENTER);
			    topCartes.getChildren().add(tmp);
			    
			}
		}
		
	}
	
	/**
	 * Handles the phase where Client 1 (the user) chooses their action.
	 * Enables card interaction and displays the attack interface.
	 */
	void phaseDeChoixClient1()
	{
		reactiverToutesLesCartes();
		activerListenersChoixClient1();
		VBox zoneDeTexte = new VBox(20);
		zoneDeTexte.setAlignment(Pos.CENTER);
		zoneDeTexte.setMinWidth(320);

		zoneDeTexte.maxHeightProperty().bind(combat.heightProperty().multiply(200).divide(900));
		zoneDeTexte.minHeightProperty().bind(combat.heightProperty().multiply(200).divide(900));

		zoneDeTexte.maxWidthProperty().bind(combat.widthProperty().multiply(300).divide(900));
		zoneDeTexte.minWidthProperty().bind(combat.widthProperty().multiply(300).divide(900));

		zoneDeTexte.setEffect(Historique.creerOmbre()); 
		zoneDeTexte.setStyle(STYLE + "-fx-border-width: 2");

		Carte selectionneMainJoueur1 = getCarteSelectionneeJoueur1();
		Carte selectionneMainJoueur2 = getCarteSelectionneeJoueur2();

		Button lancerAttaque = new Button("   Lancer l'attaque !   ");
        String style = "-fx-background-color: #FFB552;" +
	            "-fx-text-fill: #36454F;" +
	            "-fx-font-weight: bold;" +
	            "-fx-background-radius: 8;";
        lancerAttaque.setStyle(style);
        lancerAttaque.hoverProperty().addListener((obs, oldVal, newVal) -> {
	        if (newVal)
	        	lancerAttaque.setStyle(style +"-fx-background-color: #D79846;");
    	        else
    	        lancerAttaque.setStyle(style);
    	    });
        lancerAttaque.setEffect(Historique.creerOmbre());
        
        lancerAttaque.setOnAction(e -> {
        		attaqueClient1VersClient2.clear();
        		attaqueClient1VersClient2.add(selectionneMainJoueur1);
        		attaqueClient1VersClient2.add(selectionneMainJoueur2);
        	
	        	enleverListenersChoixClient1();
	        	phaseClient1Attaque();
        });

		Label consignes;
		

		if(selectionneMainJoueur1==null || selectionneMainJoueur2==null)
		{
			consignes = new Label("C'est a votre tour !"
								 +"\nSéléctionnez une de vos cartes et une carte"
								 +"\nde l'adversaire pour lancer l'attaque");
			consignes.setTextAlignment(TextAlignment.CENTER);
			lancerAttaque.setDisable(true);
		}else
		{
			consignes = new Label("\nVoulez-vous lancer cette attaque ?"
					+"\n"+selectionneMainJoueur1.getTitre()+" -->  "+selectionneMainJoueur2.getTitre());
			consignes.setTextAlignment(TextAlignment.CENTER);
			
		}

		consignes.styleProperty().bind(
		    combat.widthProperty()
		        .multiply(12.0).divide(900)
		        .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold;"
		                + "-fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
		);

        
        Image epees = new Image(getClass().getResourceAsStream("logos/combat.png"));
	    	ImageView epeesV = new ImageView(epees);
	    	epeesV.fitWidthProperty().bind(combat.widthProperty().multiply(25).divide(900)); 
	    	epeesV.fitHeightProperty().bind(epeesV.fitWidthProperty());
	    	
	    	ImageView epeesV2 = new ImageView(epees);
	    	epeesV2.fitWidthProperty().bind(combat.widthProperty().multiply(25).divide(900)); 
	    	epeesV2.fitHeightProperty().bind(epeesV2.fitWidthProperty());
        
        HBox lancerAttaqueHbox = new HBox(5,epeesV,lancerAttaque,epeesV2);
        lancerAttaqueHbox.setAlignment(Pos.CENTER);

		zoneDeTexte.getChildren().addAll(consignes,lancerAttaqueHbox);

		contener.setCenter(zoneDeTexte);

		
	}
	
	/**
	 * Handles the phase where Client 2 (the opponent) is choosing their action.
	 * Displays a waiting message and animation for the main user.
	 */
	void phaseDeChoixClient2()
	{
		resetArraySelectionMainJoueur1();
		resetArraySelectionMainJoueur2();
		desactiverToutesLesCartes();

		VBox zoneDeTexte = new VBox(20);
		zoneDeTexte.setAlignment(Pos.CENTER);

		// Dimensions
		zoneDeTexte.setMinWidth(320);
		zoneDeTexte.maxHeightProperty().bind(combat.heightProperty().multiply(200).divide(900));
		zoneDeTexte.minHeightProperty().bind(combat.heightProperty().multiply(200).divide(900));
		zoneDeTexte.maxWidthProperty().bind(combat.widthProperty().multiply(300).divide(900));
		zoneDeTexte.minWidthProperty().bind(combat.widthProperty().multiply(300).divide(900));

		// Style
		zoneDeTexte.setEffect(Historique.creerOmbre());
		zoneDeTexte.setStyle(STYLE + "-fx-border-width: 2");

		// Text 1
		Label enAttente1 = new Label("En Attente de : " + clientSecondaire.getNomUtilisateur());
		enAttente1.styleProperty().bind(
		    combat.widthProperty()
		        .multiply(12.0).divide(900)
		        .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold;" +
		                  "-fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
		);

		// Text 2
		Label enAttente2 = new Label(
		    "L'adversaire est en train de décider\n" +
		    "             quelle carte attaquer        "
		);
		enAttente2.styleProperty().bind(
		    combat.widthProperty()
		        .multiply(12.0).divide(900)
		        .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold;" +
		                  "-fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
		);

		// Animated logo
		ImageView logo = new ImageView(
		    new Image(getClass().getResourceAsStream("logos/telechargement.png"))
		);
		logo.setFitWidth(40);
		logo.setFitHeight(40);

		RotateTransition rotate = new RotateTransition(Duration.seconds(2), logo);
		rotate.setByAngle(360);
		rotate.setCycleCount(RotateTransition.INDEFINITE);
		rotate.play();	
		

		// Adding elements
		zoneDeTexte.getChildren().addAll(enAttente1, enAttente2, logo);

		// Injection into the BorderPane
		contener.setCenter(zoneDeTexte);

	}
	
	/**
	 * Executes the attack logic for Client 1.
	 * Triggers the laser animation and updates the UI to reflect damage.
	 */
	void phaseClient1Attaque() {
		quelJoueurAttaque = 1;
		
	    desactiverToutesLesCartes();
	    HBox vide = new HBox();
	    contener.setCenter(vide);

	    int indexAtk = getIndiceCarteSelectionneeJoueur1();
	    int indexDef = getIndiceCarteSelectionneeJoueur2();

	    VBox vboxDef = (VBox) topCartes.getChildren().get(indexDef);
	    VBox vboxAtk = (VBox) bottomCartes.getChildren().get(indexAtk);

	    StackPane origineLaser = (StackPane) vboxAtk.getChildren().get(0);  // the copy placed in front of the opponent
	    StackPane cibleLaser   = (StackPane) vboxDef.getChildren().get(0); // the real opponent card
	    
	    Carte carteAtk = attaqueClient1VersClient2.get(0);
	    Carte carteDef = attaqueClient1VersClient2.get(1);
	    
	    Label degatsInfliges = new Label("Degats infliges : " + carteAtk.getAtk());
	    degatsInfliges.styleProperty().bind(
	    	    combat.widthProperty()
	    	        .multiply(12.0).divide(900)
	    	        .asString(
	    	            "-fx-font-size: %.2fpx; " +
	    	            "-fx-font-family: 'Arial'; " +
	    	            "-fx-font-weight: bold; " +
	    	            "-fx-text-fill: red; " + 
	    	            "-fx-effect: dropshadow(three-pass-box, rgba(255,0,0,0.6), 6, 0.0, 1, 1);"
	    	        )
	    	);
	    degatsInfliges.setTranslateY(-60);
	    int pr = carteDef.getPv()-carteAtk.getAtk();
	    if(pr<0)pr=0;
	    Label pvRestants = new Label("PVs restants : " + (pr));
	    pvRestants.styleProperty().bind(
	    	    combat.widthProperty()
	    	        .multiply(12.0).divide(900)
	    	        .asString(
	    	            "-fx-font-size: %.2fpx; " +
	    	            "-fx-font-family: 'Arial'; " +
	    	            "-fx-font-weight: bold; " +
	    	            "-fx-text-fill: red; " + 
	    	            "-fx-effect: dropshadow(three-pass-box, rgba(255,0,0,0.6), 6, 0.0, 1, 1);"
	    	        )
	    	);
	    pvRestants.setTranslateY(-140);
	    
	    vboxDef.getChildren().addAll(degatsInfliges,pvRestants);
	    degatsInfliges.setVisible(false);
	    pvRestants.setVisible(false);

	    if(!clientSecondaire.getEstBot())
		{
			clientPrincipal.getServeur().envoyerAttaqueCombattreCarte(""+clientSecondaire.getId(),""+carteAtk.getId(),""+carteDef.getId(),"0");
		}
		

	    animation.tirerLaserStylé(origineLaser, cibleLaser, mainJoueur1.get(indexAtk).getRarete().toString(),vboxDef);
	}

	
	
	/**
	 * Executes the attack logic for Client 2.
	 * Updates selections based on parameters and triggers the laser animation.
	 * * @param idCarteQuiAttaqueClient2 ID of the card used by client 2 to attack.
	 * @param idCarteQuiDefendClient1 ID of the card of client 1 being attacked.
	 * @param degats Damage value (unused in current logic, implied by card stats).
	 */
	public void phaseClient2Attaque(int idCarteQuiAttaqueClient2,int idCarteQuiDefendClient1,int degats)
	{
		Platform.runLater(() -> {
			quelJoueurAttaque = 2;
			attaqueClient2VersClient1.clear();
			for(int kk =0;kk<5;kk++)
			{
				if(mainJoueur2.get(kk).getId()==idCarteQuiAttaqueClient2)
				{
					mainJoueur2Selectionne.set(kk, true);
					attaqueClient2VersClient1.add(mainJoueur2.get(kk));
				}
			}
			for(int kk =0;kk<5;kk++)
			{
				if(mainJoueur1.get(kk).getId()==idCarteQuiDefendClient1)
				{
					mainJoueur1Selectionne.set(kk, true);
					attaqueClient2VersClient1.add(mainJoueur1.get(kk));
				}
			}
			
			HBox vide = new HBox();
			contener.setCenter(vide);
			

			int indexDef = getIndiceCarteSelectionneeJoueur1();
			int indexAtk = getIndiceCarteSelectionneeJoueur2();

			VBox vboxAtk = (VBox) topCartes.getChildren().get(indexAtk);
			VBox vboxDef = (VBox) bottomCartes.getChildren().get(indexDef);

			StackPane origineLaser = (StackPane) vboxAtk.getChildren().get(0);  // the copy placed in front of the opponent
			StackPane cibleLaser   = (StackPane) vboxDef.getChildren().get(0); // the real opponent card
			
			Carte carteAtk = attaqueClient2VersClient1.get(0);
			Carte carteDef = attaqueClient2VersClient1.get(1);
			
			Label degatsInfliges = new Label("Degats infliges : " + carteAtk.getAtk());
			degatsInfliges.styleProperty().bind(
					combat.widthProperty()
						.multiply(12.0).divide(900)
						.asString(
							"-fx-font-size: %.2fpx; " +
							"-fx-font-family: 'Arial'; " +
							"-fx-font-weight: bold; " +
							"-fx-text-fill: red; " + 
							"-fx-effect: dropshadow(three-pass-box, rgba(255,0,0,0.6), 6, 0.0, 1, 1);"
						)
				);
			degatsInfliges.setTranslateY(120);
			int pr = carteDef.getPv()-carteAtk.getAtk();
			if(pr<0)pr=0;
			Label pvRestants = new Label("PVs restants : " + pr);
			pvRestants.styleProperty().bind(
					combat.widthProperty()
						.multiply(12.0).divide(900)
						.asString(
							"-fx-font-size: %.2fpx; " +
							"-fx-font-family: 'Arial'; " +
							"-fx-font-weight: bold; " +
							"-fx-text-fill: red; " + 
							"-fx-effect: dropshadow(three-pass-box, rgba(255,0,0,0.6), 6, 0.0, 1, 1);"
						)
				);
			pvRestants.setTranslateY(70);
			
			StackPane cTmp = (StackPane) vboxDef.getChildren().remove(0);
			
			vboxDef.getChildren().addAll(degatsInfliges,pvRestants,cTmp);
			degatsInfliges.setVisible(false);
			pvRestants.setVisible(false);
			

			animation.tirerLaserStylé(origineLaser, cibleLaser, mainJoueur2.get(indexAtk).getRarete().toString(),vboxDef);

	    });
		
		
	}
	
	
	
	/**
	 * Resets all selection flags for Player 1's hand to false.
	 */
	private void resetArraySelectionMainJoueur1() {
	    for (int i = 0; i < mainJoueur1Selectionne.size(); i++) {
	    	mainJoueur1Selectionne.set(i, false);
	    }	
	}
	
	/**
	 * Resets all selection flags for Player 2's hand to false.
	 */
	private void resetArraySelectionMainJoueur2() {
	    for (int i = 0; i < mainJoueur2Selectionne.size(); i++) {
	    	mainJoueur2Selectionne.set(i, false);
	    }
	}
	
	/**
	 * Disables mouse interaction for all cards on the board.
	 */
	public void desactiverToutesLesCartes() {
	    // Disable player 1 cards (bottomCartes)
	    for (Node n : bottomCartes.getChildren()) {
	        if (n instanceof VBox vb && !vb.getChildren().isEmpty()) {
	            vb.getChildren().get(0).setMouseTransparent(true);	       
	        }
	    }

	    // Disable player 2 cards (topCartes)
	    for (Node n : topCartes.getChildren()) {
	        if (n instanceof VBox vb && !vb.getChildren().isEmpty()) {
	            vb.getChildren().get(0).setMouseTransparent(true);
	        }
	    }
	}
	
	
	/**
	 * Re-enables mouse interaction for all cards on the board.
	 */
	public void reactiverToutesLesCartes() {
	    // Re-enable player 1 cards
	    for (Node n : bottomCartes.getChildren()) {
	        if (n instanceof VBox vb && !vb.getChildren().isEmpty()) {
	            vb.getChildren().get(0).setMouseTransparent(false);
	        }
	    }

	    // Re-enable player 2 cards
	    for (Node n : topCartes.getChildren()) {
	        if (n instanceof VBox vb && !vb.getChildren().isEmpty()) {
	            vb.getChildren().get(0).setMouseTransparent(false);
	        }
	    }
	}
	
	/**
	 * Retrieves the card currently selected by Player 1.
	 * * @return The selected Card object, or null if none is selected.
	 */
	public Carte getCarteSelectionneeJoueur1() {
	    for (int i = 0; i < mainJoueur1Selectionne.size(); i++) {
	        if (mainJoueur1Selectionne.get(i)) {
	            return mainJoueur1.get(i);
	        }
	    }
	    return null; 
	}
	
	/**
	 * Retrieves the card currently selected by Player 2.
	 * * @return The selected Card object, or null if none is selected.
	 */
	public Carte getCarteSelectionneeJoueur2() {
	    for (int i = 0; i < mainJoueur2Selectionne.size(); i++) {
	        if (mainJoueur2Selectionne.get(i)) {
	            return mainJoueur2.get(i);
	        }
	    }
	    return null; 
	}
	
	/**
	 * Retrieves the index of the card currently selected by Player 1.
	 * * @return The index of the selected card, or -1 if none is selected.
	 */
	public int getIndiceCarteSelectionneeJoueur1() {
	    for (int i = 0; i < mainJoueur1Selectionne.size(); i++) {
	        if (mainJoueur1Selectionne.get(i)) {
	            return i;
	        }
	    }
	    return -1; 
	}

	/**
	 * Retrieves the index of the card currently selected by Player 2.
	 * * @return The index of the selected card, or -1 if none is selected.
	 */
	public int getIndiceCarteSelectionneeJoueur2() {
	    for (int i = 0; i < mainJoueur2Selectionne.size(); i++) {
	        if (mainJoueur2Selectionne.get(i)) {
	            return i;
	        }
	    }
	    return -1; 
	}
	
	
	/**
	 * Activates the listeners for the card selection phase of Client 1.
	 * Updates the UI whenever a selection changes.
	 */
	private void activerListenersChoixClient1() {
	    enleverListenersChoixClient1(); // safety to avoid duplicates

	    // Listener player 1
	    javafx.beans.InvalidationListener l1 = obs -> {
	        phaseDeChoixClient1();
	    };
	    mainJoueur1Selectionne.addListener(l1);
	    listenersClient1.add(l1);

	    // Listener player 2
	    javafx.beans.InvalidationListener l2 = obs -> {
	        phaseDeChoixClient1();
	    };
	    mainJoueur2Selectionne.addListener(l2);
	    listenersClient2.add(l2);
	}
	
	/**
	 * Removes the listeners for the card selection phase to prevent unwanted updates.
	 */
	private void enleverListenersChoixClient1() {
	    for (var l : listenersClient1) {
	        mainJoueur1Selectionne.removeListener(l);
	    }
	    listenersClient1.clear();

	    for (var l : listenersClient2) {
	        mainJoueur2Selectionne.removeListener(l);
	    }
	    listenersClient2.clear();
	}
	

	
	/**
	 * Updates the visual representation of Player 2's card after taking damage.
	 */
	public void mettreAJourCarteJoueur2()
	{
		int degats = attaqueClient1VersClient2.get(0).getAtk();
		int pv = attaqueClient1VersClient2.get(1).getPv();
		
		int degatsRes = pv-degats;
		if(degatsRes<0)degatsRes=0;
		
		attaqueClient1VersClient2.get(1).setPv(degatsRes);
		
		Carte copie = EcranAccueil.copieCarte(attaqueClient1VersClient2.get(1), clientPrincipal);
		
		for(int k=0;k<mainJoueur2.size();k++)
		{
			if (mainJoueur2.get(k).getId()== copie.getId())
			{
				VBox tmp = (VBox) topCartes.getChildren().get(k);
				StackPane tmp2 = (StackPane) tmp.getChildren().get(0);
				tmp2.getChildren().set(0,copie.getSPCarte());
				
			}
		}
	}
	
	/**
	 * Updates the visual representation of Player 1's card after taking damage.
	 */
	public void mettreAJourCarteJoueur1()
	{
		int degats = attaqueClient2VersClient1.get(0).getAtk();
		int pv = attaqueClient2VersClient1.get(1).getPv();
		
		int degatsRes = pv-degats;
		if(degatsRes<0)degatsRes=0;
		
		attaqueClient2VersClient1.get(1).setPv(degatsRes);
		
		Carte copie = EcranAccueil.copieCarte(attaqueClient2VersClient1.get(1), clientPrincipal);
		
		for(int k=0;k<mainJoueur1.size();k++)
		{
			if (mainJoueur1.get(k).getId() == copie.getId())
			{
				VBox tmp = (VBox) bottomCartes.getChildren().get(k);
				if(tmp.getChildren().size()==3)
				{
					StackPane tmp2 = (StackPane) tmp.getChildren().get(2);
					tmp2.getChildren().set(0,copie.getSPCarte());
				}else
				{
					StackPane tmp2 = (StackPane) tmp.getChildren().get(0);
					tmp2.getChildren().set(0,copie.getSPCarte());
				}
			}
		}
	}
	
	/**
	 * Checks if the attacked card is dead (HP <= 0).
	 * If dead, triggers the death animation and replaces the card visually. Otherwise, relaunches the attack phase.
	 * * @param bordure The StackPane container of the card being checked.
	 */
	public void verifierCarteMorteClient(StackPane bordure)
	{
	    Carte attaquee;
	    ObservableList<Carte> currentArray;
	    HBox currentHBox;

	    if (quelJoueurAttaque == 1) {
	        attaquee = attaqueClient1VersClient2.get(1);
	        currentArray = mainJoueur2;
	        currentHBox = topCartes;
	    } else {
	        attaquee = attaqueClient2VersClient1.get(1);
	        currentArray = mainJoueur1;
	        currentHBox = bottomCartes;
	    }


	    // --- DEAD CARD ---
	    if (attaquee.getPv() == 0) {
			if(clientPrincipal.getEnCombat())
			{
				bordure.setVisible(false);
				
				animation.explosionMort(bordure);
				

				// Replace the dead card
				for (int k = 0; k < 5; k++) {
					if (currentArray.get(k).getId() == attaquee.getId()) {

						VBox tmp = (VBox) currentHBox.getChildren().get(k);

						Carte c = new Carte(50, false);
						c.tailleCarteProperty().bind(combat.widthProperty().multiply(70.0 / 640.0));

						StackPane newBordure = new StackPane(c.getSPCarte());
						newBordure.setStyle("-fx-border-radius: 17; -fx-border-width: 4; -fx-border-color: transparent;");

						tmp.getChildren().set(0, newBordure);
					}
				}
			}else{
				return;
			}
	    }else
	    {
			relancerAttaque();
	    }
	}
	
	/**
	 * Relaunches the appropriate turn phase if the combat is not yet finished.
	 * Switches turns between players.
	 */
	public void relancerAttaque()
	{
		if (!verifierCombatTermine()) {
	        if (quelJoueurAttaque == 1) {
	            if (!clientSecondaire.getEstBot()) {
	                resetArraySelectionMainJoueur1();
	                resetArraySelectionMainJoueur2();
	                phaseDeChoixClient2();
	            } else {
	                recupererAttaqueBotAleatoirement();
	            }
	        } else {
	            resetArraySelectionMainJoueur1();
	            resetArraySelectionMainJoueur2();
	            phaseDeChoixClient1();
	        }
	    }else
	    {
	    	return;
	    }
	}
	
	/**
	 * Logic for the Bot to select a random attack.
	 * Chooses a random card from the bot's hand and a random target from the player's hand.
	 */
	public void recupererAttaqueBotAleatoirement()
	{
		int nbrCartesRestantesBot = 0;
		int nbrCartesRestantesCP = 0;
		
		for(Carte c : mainJoueur2)
		{
			if(c.getPv()>0) nbrCartesRestantesBot++;
		}
		
		for(Carte c : mainJoueur1)
		{
			if(c.getPv()>0) nbrCartesRestantesCP++;
		}

		int carteIndiceBot = (int) (Math.random() * nbrCartesRestantesBot);
		int carteIndiceCP  = (int) (Math.random() * nbrCartesRestantesCP);

		int idCarteBot = 0;
		int idCarteCP = 0;
		
		int accBot = 0;
		int accCP = 0;
		
		for(Carte c : mainJoueur2)
		{
			if(c.getPv()>0)
			{
				if(accBot == carteIndiceBot)
				{
					idCarteBot = c.getId();
					break;
				}
				accBot +=1;
			}
		}
		for(Carte c : mainJoueur1)
		{
			if(c.getPv()>0)
			{
				if(accCP == carteIndiceCP)
				{
					idCarteCP = c.getId();
					break;
				}
				accCP +=1;
			}
		}
		
		resetArraySelectionMainJoueur1();
		resetArraySelectionMainJoueur2();
		
		for(int k=0;k<5;k++)
		{
			if(mainJoueur2.get(k).getId()==idCarteBot)
			{
				mainJoueur2Selectionne.set(k, true);
			}
			if(mainJoueur1.get(k).getId()==idCarteCP)
			{
				mainJoueur1Selectionne.set(k, true);
			}
		}
		
		phaseClient2Attaque(idCarteBot, idCarteCP,0);
		
	}
	
	/**
	 * Checks if the combat has ended (i.e., if one player has lost all their cards).
	 * Handles the end-of-game logic, including UI updates and server communication.
	 * * @return true if the combat is finished, false otherwise.
	 */
	public boolean verifierCombatTermine()
	{
	
		ObservableList<Carte> currentArray;
		if(quelJoueurAttaque==1)
		{
			currentArray = mainJoueur2;
		}else
		{
			currentArray = mainJoueur1;
		}
		
		for(Carte c :currentArray)
		{
			if(c.getPv()>0)
			{
				return false;
			}
		}
		
		if(quelJoueurAttaque==1)
		{
			if(!clientSecondaire.getEstBot())
			{
				VBox zoneDeTexte = new VBox(20);
				zoneDeTexte.setAlignment(Pos.CENTER);
				zoneDeTexte.setMinWidth(320);
		
				zoneDeTexte.maxHeightProperty().bind(combat.heightProperty().multiply(200).divide(900));
				zoneDeTexte.minHeightProperty().bind(combat.heightProperty().multiply(200).divide(900));
		
				zoneDeTexte.maxWidthProperty().bind(combat.widthProperty().multiply(300).divide(900));
				zoneDeTexte.minWidthProperty().bind(combat.widthProperty().multiply(300).divide(900));
		
				zoneDeTexte.setEffect(Historique.creerOmbre()); 
				zoneDeTexte.setStyle(STYLE + "-fx-border-width: 2");
				
				// Text 1
				Label enAttente = new Label("  Le combat est terminé,  "
										+"\nen attente d'une réponse.");
				enAttente.styleProperty().bind(
					combat.widthProperty()
						.multiply(12.0).divide(900)
						.asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold;" +
								"-fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
				);
				
				// Animated logo
				ImageView logo = new ImageView(
					new Image(getClass().getResourceAsStream("logos/telechargement.png"))
				);
				logo.setFitWidth(40);
				logo.setFitHeight(40);
		
				RotateTransition rotate = new RotateTransition(Duration.seconds(2), logo);
				rotate.setByAngle(360);
				rotate.setCycleCount(RotateTransition.INDEFINITE);
				rotate.play();
				
				zoneDeTexte.getChildren().addAll(enAttente,logo);
				contener.setCenter(zoneDeTexte);
			}else
			{
				int carteGagnee = quelleCartePerdu(false,false);
				clientPrincipal.resultatCombatGagne(carteGagnee,false);
				clientPrincipal.getServeur().envoyerResultatCombattreCarte(""+clientPrincipal.getId(),""+clientSecondaire.getId(),"true",""+carteGagnee);
			}
		} else
		{
			if(!clientSecondaire.getEstBot())
			{
				String idClientDemandeur;
				String idClientAccepteur;
				String demandeurAGagnee;
				int cartePerdue = quelleCartePerdu(false,false);
				if(quiCommence == 1)
				{
					idClientDemandeur = ""+clientSecondaire.getId();
					idClientAccepteur = ""+clientPrincipal.getId();
					demandeurAGagnee = "true";

				}else
				{
					idClientDemandeur = ""+clientPrincipal.getId();
					idClientAccepteur = ""+clientSecondaire.getId();
					demandeurAGagnee = "false";
				}

				clientPrincipal.getServeur().envoyerResultatCombattreCarte(idClientDemandeur,idClientAccepteur,demandeurAGagnee,""+cartePerdue);

				ResultatCombat rc = new ResultatCombat(primaryStage,clientPrincipal,cartePerdue,false,false);
				primaryStage.setScene(rc.getSceneResCombat());
				clientPrincipal.setEnCombat(false);
			}else
			{
				int cartePerdue = quelleCartePerdu(false,false);
				ResultatCombat rc = new ResultatCombat(primaryStage,clientPrincipal,cartePerdue,false,false);
				primaryStage.setScene(rc.getSceneResCombat());
				clientPrincipal.setEnCombat(false);
				clientPrincipal.getServeur().envoyerResultatCombattreCarte(""+clientPrincipal.getId(),""+clientSecondaire.getId(),"false",""+cartePerdue);
			}
			
		}
		return true;
	}
	
	/**
	 * Determines which card is lost (or won) based on the game state.
	 * Randomly selects a card ID from the losing side.
	 * * @param deconnecteDuCombat Boolean indicating if the opponent disconnected.
	 * @param jeRageQuit Boolean indicating if the main player quit the match.
	 * @return The ID of the card selected to be lost or won.
	 */
	public int quelleCartePerdu(boolean deconnecteDuCombat,boolean jeRageQuit)
	{
		ObservableList<Carte> currentArray;
		int nbrCartes = 0;
		
		if(deconnecteDuCombat)
		{
			currentArray = mainJoueur2;
		}else if(jeRageQuit)
		{
			currentArray = mainJoueur1;
		}
		else {
			if(quelJoueurAttaque==1)
			{
				currentArray = mainJoueur2;
			}else
			{
				currentArray = mainJoueur1;
			}
		}
		
		
		for(Carte c : currentArray)
		{
			if(c.getRarete() != Rarete.AUCUNE) nbrCartes ++;
		}
		
		int carteIndiceAle = (int) (Math.random() * nbrCartes);
		
		int idCarteAle = 0;
		int accAle = 0;
		
		for(Carte c : currentArray)
		{
			if(c.getRarete() !=Rarete.AUCUNE)
			{
				if(accAle == carteIndiceAle)
				{
					idCarteAle = c.getId();
					break;
				}
				accAle +=1;
			}
		}
				
		return idCarteAle;
	}
	
	
	/**
	 * Gets the player who is currently attacking.
	 * * @return Integer representing the attacking player (1 or 2).
	 */
	public int getQuelJoueurAttaque()
	{
		return quelJoueurAttaque;
	}
	
	/**
	 * Gets the current combat scene.
	 * * @return The JavaFX Scene object for the combat.
	 */
	public Scene getSceneCombat()
	{
		return this.combat;
	}
	
	/**
	 * Gets the primary stage.
	 * * @return The main Stage object.
	 */
	public Stage getPrimaryStage()
	{
		return primaryStage;
	}
	
	/**
	 * Gets the main container of the scene.
	 * * @return The BorderPane acting as the root layout.
	 */
	public BorderPane getcontener() {
		return contener;
	}

	/**
	 * Gets the player who started the combat.
	 * * @return Integer representing the starting player.
	 */
	public int getQuiCommence()
	{
		return quiCommence;
	}

	/**
	 * Gets the secondary client (opponent).
	 * * @return The Client object for the opponent.
	 */
	public Client getClientSecondaire()
	{
		return clientSecondaire;
	}
	
}