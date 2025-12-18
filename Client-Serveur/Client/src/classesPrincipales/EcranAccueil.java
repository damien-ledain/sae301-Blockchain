package classesPrincipales;


import java.util.ArrayList;
import java.io.File;

import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;
import logic.Client;
import logic.RequetesBaseDeDonnees;
import view.BottomNavBarre;
import view.ViewCarte;
import java.util.Random;
import logic.Serveur;
import view.Carte;

public class EcranAccueil {
	private Scene ecranAccueil;
    private StackPane carteContener; // Pour stocker le conteneur de la carte
    private Client clientPrincipal;
	private Stage primaryStage;
    
    final String BUTTON_STYLE = "-fx-border-radius: 20; -fx-border-width: 3; -fx-border-color: #37966F; "
            + "-fx-background-color: #D4F7E6; -fx-background-radius: 20; -fx-padding: 10 25; "
            + "-fx-font-size: 16px; -fx-text-fill: #37966F;";
    final String HOVER_STYLE = "-fx-background-color: #A0D8FF; -fx-border-color: #37966F;";


	
	public EcranAccueil(Stage pm,Client cp)
	{ 
		this.clientPrincipal = cp;
		this.primaryStage = pm;
		primaryStage.setTitle("K-CARTES - Ecran d'accueil");

		BorderPane contener = new BorderPane();
		
		ecranAccueil = new Scene(contener,primaryStage.getScene().getWidth(),primaryStage.getScene().getHeight());
		
		int taille = (int) primaryStage.getScene().getWidth();

        Carte carteAleatoire = creerCarte(primaryStage, (taille*95)/640);
        this.carteContener = carteAleatoire.getSPCarte();
        
        
		contener.setStyle("""
			    -fx-background-color: linear-gradient(to right, #D4F7E6 0%, #FFFFFF 10%, #FFFFFF 90%, #D4F7E6 100%);
			""");
		

	    Button changerLaMain = new Button("Changer Votre Main");
	    changerLaMain.setStyle(BUTTON_STYLE);

	    // Bind largeur/hauteur proportionnelles à la fenêtre
	    changerLaMain.prefWidthProperty().bind(
	        ecranAccueil.widthProperty().multiply(300.0 / 1200.0)
	    );
	    changerLaMain.prefHeightProperty().bind(
	        ecranAccueil.heightProperty().multiply(40.0 / 900.0)
	    );


	    changerLaMain.hoverProperty().addListener((obs, oldVal, newVal) -> {
	        if (newVal)
	        	changerLaMain.setStyle(BUTTON_STYLE + HOVER_STYLE);
	        else
	        	changerLaMain.setStyle(BUTTON_STYLE);
	    });

	    changerLaMain.setOnAction(e -> {
	         JoueurChangeSaMain changementMain = new JoueurChangeSaMain(primaryStage,clientPrincipal);
	         primaryStage.setScene(changementMain.getScene());
	    });
		
		BottomNavBarre bottom = new BottomNavBarre(ecranAccueil, primaryStage, clientPrincipal,1);
		
		VBox boutonChangerMainPlusNavBarre = new VBox(20,changerLaMain,bottom.getBottomNavBarre());
		boutonChangerMainPlusNavBarre.setAlignment(Pos.CENTER);
		
		
		
		contener.setBottom(boutonChangerMainPlusNavBarre);

		HBox carte = elementsTop(this.carteContener);
		
		VBox profil = creerPanneauProfil(primaryStage);
		
		
		
		Image logoPrincipal = new Image(getClass().getResourceAsStream("logos/bleu.png"));
		ArrayList<Image> couleurLogo = new ArrayList<Image>();
		couleurLogo.add(new Image(getClass().getResourceAsStream("logos/bleu.png")));
		couleurLogo.add(new Image(getClass().getResourceAsStream("logos/rouge.png")));
		couleurLogo.add(new Image(getClass().getResourceAsStream("logos/jaune.png")));
		couleurLogo.add(new Image(getClass().getResourceAsStream("logos/orange.png")));
		couleurLogo.add(new Image(getClass().getResourceAsStream("logos/vert.png")));
		couleurLogo.add(new Image(getClass().getResourceAsStream("logos/violet.png")));
		
		ImageView logoPrincipalView = new ImageView(logoPrincipal);
    	
		logoPrincipalView.fitWidthProperty().bind(ecranAccueil.widthProperty().multiply(100.0).divide(900));
	    logoPrincipalView.fitHeightProperty().bind(logoPrincipalView.fitWidthProperty());
	    
	    int[] index = {0};
	    logoPrincipalView.setOnMouseClicked(e -> {
	    		
	        index[0] = (index[0] + 1) % couleurLogo.size();
	        logoPrincipalView.setImage(couleurLogo.get(index[0]));
	        ScaleTransition zoomIn = new ScaleTransition(Duration.seconds(0.1), logoPrincipalView);
	        zoomIn.setToX(1.2);
	        zoomIn.setToY(1.2);
	        ScaleTransition zoomOut = new ScaleTransition(Duration.seconds(0.1), logoPrincipalView);
	        zoomOut.setToX(1.0);
	        zoomOut.setToY(1.0);
	        zoomIn.setOnFinished(ev -> zoomOut.play());
	        zoomIn.play();
	    });
	    
	    
	    HBox top = new HBox();
	   
	    BorderPane ombreFixe = new BorderPane();
        ombreFixe.setStyle("-fx-background-color:#D4F7E6;-fx-effect: dropshadow(gaussian, #D4F7E6, 40, 0.8, 0, 0);");
  
        ombreFixe.maxHeightProperty().bind(carteAleatoire.getTailleCarteProperty().add(50));
        ombreFixe.maxWidthProperty().bind(carteAleatoire.getTailleCarteProperty().add(50));
        
        ombreFixe.setTranslateY(10); 
        
        
	    StackPane ombreEtCarte = new StackPane();
	    ombreEtCarte.getChildren().addAll(ombreFixe,carte);
	    
	    Label labelCarteDuJour = new Label("Voici votre Carte du jour "+clientPrincipal.getNomUtilisateur()+" !");
	    labelCarteDuJour.styleProperty().bind(
            ecranAccueil.widthProperty()
                     .multiply(20.0).divide(900)
                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );
		
		VBox laNouvelleCarte = new VBox(10);
		laNouvelleCarte.getChildren().addAll(labelCarteDuJour,ombreEtCarte);
	    
	    
		HBox.setMargin(laNouvelleCarte, new Insets(20,0,0,0));
        
	    top.getChildren().addAll(profil,laNouvelleCarte,logoPrincipalView);
	    
	    top.spacingProperty().bind(ecranAccueil.widthProperty().multiply(120).divide(900));	
	    top.minWidthProperty().bind(ecranAccueil.widthProperty().multiply(900).divide(900));
	    top.minHeightProperty().bind(ecranAccueil.heightProperty().multiply(100).divide(640));
	    top.setAlignment(Pos.CENTER);
	    
	    contener.setTop(top);
	    
	    
	    slideur(primaryStage,contener);
	    
		 
	}
	
	
	
	
	
	public VBox creerPanneauProfil(Stage primaryStage) {

		// === Photo de profil ===
		StackPane photoContener = new StackPane();
		photoContener.setPrefSize(80, 80);
		photoContener.setMaxSize(80, 80);

		int newImageJoueur = clientPrincipal.getPdp();

		Image image;
		if(newImageJoueur == -1)
		{
			image = new Image(getClass().getResourceAsStream("logos/pdp.png"));
		}else
		{
			if (clientPrincipal.getListeImages().containsKey(newImageJoueur+".png")) 
			{
				image = clientPrincipal.getListeImages().get(newImageJoueur+".png");
			} else 
			{
				File imgChoisi = new File("images_cartes/" + newImageJoueur+".png");
				image = new Image(imgChoisi.toURI().toString());
				clientPrincipal.getListeImages().put(newImageJoueur+".png", image);
			}
			
		}

		ImageView profileImageView = new ImageView(image);
		profileImageView.setPreserveRatio(true);

		// Bind taille de l’image
		profileImageView.fitWidthProperty().bind(
		    ecranAccueil.widthProperty().multiply(80.0 / 1200.0)
		);
		profileImageView.fitHeightProperty().bind(profileImageView.fitWidthProperty());

		// Bind conteneur
		photoContener.prefWidthProperty().bind(profileImageView.fitWidthProperty());
		photoContener.prefHeightProperty().bind(profileImageView.fitHeightProperty());

		// Clip circulaire
		Circle clip = new Circle();
		clip.radiusProperty().bind(profileImageView.fitWidthProperty().divide(2));
		clip.centerXProperty().bind(profileImageView.fitWidthProperty().divide(2));
		clip.centerYProperty().bind(profileImageView.fitHeightProperty().divide(2));
		profileImageView.setClip(clip);

		// === Bordure circulaire ===
		Circle borderCircle = new Circle();
		borderCircle.radiusProperty().bind(profileImageView.fitWidthProperty().divide(2));
		borderCircle.setFill(Color.TRANSPARENT);

		// Bordure transparente au départ
		borderCircle.setStroke(Color.TRANSPARENT);
		borderCircle.setStrokeWidth(3);

		photoContener.getChildren().addAll(profileImageView, borderCircle);

		// === Hover : effet bleu ===
		photoContener.setOnMouseEntered(e -> {
		    borderCircle.setStroke(Color.web("#3796FF")); // bleu
		});

		photoContener.setOnMouseExited(e -> {
		    borderCircle.setStroke(Color.TRANSPARENT); // retour transparent
		});

		// Click = ouverture scène utilisateur
		photoContener.setOnMouseClicked(event -> {
		    Utilisateur uti = new Utilisateur(primaryStage, clientPrincipal,clientPrincipal.getCartePrefere());
		    primaryStage.setScene(uti.getSceneUtilisateur());
		});

		photoContener.setEffect(Historique.creerOmbre());

	    // === Bouton Collection ===
		Label labelColl = new Label("Collection");
		labelColl.styleProperty().bind(
            ecranAccueil.widthProperty()
                     .multiply(17.0).divide(900)
                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );
	    Button collectionButton = new Button();
		collectionButton.setGraphic(labelColl);
	    collectionButton.setStyle(BUTTON_STYLE);

	    // Bind largeur/hauteur proportionnelles à la fenêtre
	    collectionButton.prefWidthProperty().bind(
	        ecranAccueil.widthProperty().multiply(200.0 / 1200.0)
	    );
	    collectionButton.prefHeightProperty().bind(
	        ecranAccueil.heightProperty().multiply(40.0 / 900.0)
	    );


	    collectionButton.hoverProperty().addListener((obs, oldVal, newVal) -> {
	        if (newVal)
	            collectionButton.setStyle(BUTTON_STYLE + HOVER_STYLE);
	        else
	            collectionButton.setStyle(BUTTON_STYLE);
	    });

	 
	    collectionButton.setOnAction(e -> {
	        Collection collection = new Collection(primaryStage,clientPrincipal);
	        primaryStage.setScene(collection.getSceneCollection());
	    });
	    

	    // === Bouton Créer une carte ===
		Label labelCreer = new Label("Créer Carte");
		labelCreer.styleProperty().bind(
            ecranAccueil.widthProperty()
                     .multiply(17.0).divide(900)
                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );
		Label labelCreerDisable = new Label("50 cartes atteintes");
		labelCreerDisable.styleProperty().bind(
            ecranAccueil.widthProperty()
                     .multiply(10.0).divide(900)
                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );
	    Button creerCarteButton = new Button();
		creerCarteButton.setGraphic(labelCreer);
	    creerCarteButton.setStyle(BUTTON_STYLE);

	    creerCarteButton.prefWidthProperty().bind(
	        ecranAccueil.widthProperty().multiply(200.0 / 1200.0)
	    );
	    creerCarteButton.maxHeightProperty().bind(
	        ecranAccueil.heightProperty().multiply(40.0 / 900.0)
	    );


	    creerCarteButton.hoverProperty().addListener((obs, oldVal, newVal) -> {
	        if (newVal)
	            creerCarteButton.setStyle(BUTTON_STYLE + HOVER_STYLE);
	        else
	            creerCarteButton.setStyle(BUTTON_STYLE);
	    });

	    creerCarteButton.setOnAction(e -> {
	        CreationCarte creationCarte = new CreationCarte(primaryStage,clientPrincipal);
	        primaryStage.setScene(creationCarte.getSceneCreationCarte());
	    });

		if(clientPrincipal.getCollection().size()>99)
		{
			creerCarteButton.setDisable(true);
			creerCarteButton.setGraphic(labelCreerDisable);
			clientPrincipal.getCurrentNavBarre().desactiverBoutonCombat();
			clientPrincipal.getCurrentNavBarre().desactiverBoutonEchange();
		}

	    // === VBox principale ===
	    VBox profilVBox = new VBox();
	    profilVBox.setAlignment(Pos.TOP_CENTER);

	    // Bind de l’espacement et des marges
	    profilVBox.spacingProperty().bind(ecranAccueil.heightProperty().multiply(20.0 / 900.0));
	    profilVBox.paddingProperty().bind(Bindings.createObjectBinding(() ->
	        new Insets(
	            ecranAccueil.heightProperty().get() * 30 / 900.0, // top
	            0,
	            0,
	            -ecranAccueil.widthProperty().get() * 50 / 1200.0 // left
	        ),
	        ecranAccueil.widthProperty(), ecranAccueil.heightProperty()
	    ));

	    profilVBox.getChildren().addAll(photoContener, collectionButton, creerCarteButton);

	    return profilVBox;
	}
	
	
	
	
	
	public void slideur(Stage primaryStage,BorderPane contener)
	{
		ArrayList<Carte> arrayListCopy = new ArrayList<Carte>(clientPrincipal.getMainJoueur());

		HBox ligneCartesCentre = ligneCartes(primaryStage,ecranAccueil,"ecranAccueil",arrayListCopy,clientPrincipal);
	    
	    HBox sliderBox = new HBox(20);
		sliderBox.setAlignment(Pos.CENTER);

		// Boutons de test
		
		String BUTTON_STYLE = "-fx-border-radius: 20; -fx-border-width: 3; -fx-border-color: #37966F; "
	            + "-fx-background-color: #D4F7E6; -fx-background-radius: 20;  -fx-padding: 10 20;"
	            + "-fx-font-size: 16px; -fx-text-fill: #37966F;";
	    String HOVER_STYLE = "-fx-background-color: #A0D8FF; -fx-border-color: #37966F;";
		
		Button gauche = new Button("◀");
		gauche.setStyle(BUTTON_STYLE);
	    gauche.hoverProperty().addListener((obs, oldVal, newVal) -> {
	        if (newVal)
	        	gauche.setStyle(BUTTON_STYLE + HOVER_STYLE);
	        else
	        	gauche.setStyle(BUTTON_STYLE);
	    });
		
		Button droite = new Button("▶");
		droite.setStyle(BUTTON_STYLE);
	    droite.hoverProperty().addListener((obs, oldVal, newVal) -> {
	        if (newVal)
	        	droite.setStyle(BUTTON_STYLE + HOVER_STYLE);
	        else
	        	droite.setStyle(BUTTON_STYLE);
	    });

		sliderBox.getChildren().addAll(gauche, ligneCartesCentre, droite);
		
		contener.setCenter(sliderBox);

		gauche.setOnAction(e -> {
			ObservableList<Carte> aModifier  = clientPrincipal.getMainJoueur();

		    ObservableList<Carte> cartes = FXCollections.observableArrayList();
		    for (Carte c : aModifier) {
		        if (c.getRarete() != Rarete.AUCUNE) cartes.add(c);
		    }
		    int n = cartes.size();
		    if (n == 0) return; 
		    int start = (6 - n) / 2; 
		    
		    Carte[] slots = new Carte[5];
		    for (int i = 0; i < 5; i++)
		    {
		        slots[i] = new Carte(50, true); 
		    }

		    for (int i = 0; i < n; i++) {
		        slots[start + i] = cartes.get(i);
		    }

		    Carte[] newSlots = new Carte[5];
		    for (int i = 0; i < 5; i++) newSlots[i] = slots[i];

		    for (int i = 0; i < n; i++) {
		        int debut = start + i;
		        int arrivee = start + ((i - 1 + n) % n);
		        newSlots[arrivee] = slots[debut];
		    }

		    ObservableList<Carte> nouvelleListePourSlider = FXCollections.observableArrayList();
		    for (int i = 0; i < 5; i++) 
		    {
		    		nouvelleListePourSlider.add(newSlots[i]);
		    }
		    ObservableList<Carte> main = clientPrincipal.getMainJoueur();
		    main.setAll(nouvelleListePourSlider);

			ArrayList<Carte> arrayListCopie = new ArrayList<Carte>(clientPrincipal.getMainJoueur());

		    HBox nouvelleLigneCartesCentre = ligneCartes(primaryStage,ecranAccueil,"ecranAccueil",arrayListCopie,clientPrincipal);
		    sliderBox.getChildren().clear();
		    sliderBox.getChildren().addAll(gauche, nouvelleLigneCartesCentre, droite);
		    
		});
		droite.setOnAction(e -> {
			ObservableList<Carte> aModifier  = clientPrincipal.getMainJoueur();

		    ObservableList<Carte> cartes = FXCollections.observableArrayList();
		    for (Carte c : aModifier) {
		        if (c.getRarete() != Rarete.AUCUNE) cartes.add(c);
		    }
		    int n = cartes.size();
		    if (n == 0) return; 
		    int start = (6 - n) / 2; 
		    
		    Carte[] slots = new Carte[5];
		    for (int i = 0; i < 5; i++)
		    {
		        slots[i] = new Carte(50, true); 
		    }

		    for (int i = 0; i < n; i++) {
		        slots[start + i] = cartes.get(i);
		    }

		    Carte[] newSlots = new Carte[5];
		    for (int i = 0; i < 5; i++) newSlots[i] = slots[i];

		    for (int i = 0; i < n; i++) {
		        int debut = start + i;
		        int arrivee = start + ((i + 1) % n);
		        newSlots[arrivee] = slots[debut];
		    }

		    ObservableList<Carte> nouvelleListePourSlider = FXCollections.observableArrayList();
		    for (int i = 0; i < 5; i++) 
		    {
		    	nouvelleListePourSlider.add(newSlots[i]);
		    }
		    ObservableList<Carte> main = clientPrincipal.getMainJoueur();
		    main.setAll(nouvelleListePourSlider);

			ArrayList<Carte> arrayListCopyMain = new ArrayList<Carte>(clientPrincipal.getMainJoueur());

		    HBox nouvelleLigneCartesCentre = ligneCartes(primaryStage,ecranAccueil,"ecranAccueil",arrayListCopyMain,clientPrincipal);
		    sliderBox.getChildren().clear();
		    sliderBox.getChildren().addAll(gauche, nouvelleLigneCartesCentre, droite);
		});
		
		clientPrincipal.getMainJoueur().addListener((ListChangeListener<Carte>) change -> {
		    while (change.next()) {
		        if (change.wasAdded() || change.wasRemoved()) {

					ArrayList<Carte> arrayListC = new ArrayList<Carte>(clientPrincipal.getMainJoueur());

		            HBox nouvelleLigneCartesCentre = ligneCartes(primaryStage,ecranAccueil,"ecranAccueil",arrayListC,clientPrincipal);
		            sliderBox.getChildren().setAll(gauche, nouvelleLigneCartesCentre, droite);
		        }
		    }
		});
	}
	
	
	
	
	public static HBox ligneCartes(Stage primaryStage,Scene scene,String quelleScene,ArrayList<Carte> cartes,Client cp)
	{
		HBox ligneCartes = new HBox(15);
		ligneCartes.setAlignment(Pos.CENTER);
		
		
		int tabTailles[];

		if (quelleScene.equals("ecranAccueil")) {
		    tabTailles = new int[]{55, 67, 80, 67, 55};
		} else {
		    tabTailles = new int[]{75, 93, 110, 93, 75};
		}   
		
		int tabOrder[] = {2,1,0,1,2};
		int tabTranslate[] = {80,40,0,-40,-80};
		
		for (int k = 0;k<5; k++)
		{
			final int index = k;
			cartes.get(k).tailleCarteProperty().bind(
					scene.widthProperty().multiply(tabTailles[k] / 640.0)
			        );
			cartes.get(k).getSPCarte().setViewOrder(tabOrder[k]);
			
			ligneCartes.getChildren().add(cartes.get(k).getSPCarte());
			cartes.get(k).getSPCarte().setTranslateX(tabTranslate[k]);
			if(cartes.get(k).getRarete()!=Rarete.AUCUNE)
			{
				addHoverScale(cartes.get(k).getSPCarte(), 1.15, 150);
				cartes.get(k).getSPCarte().setOnMouseClicked(event -> {
					
					ViewCarte regarderCarte = new ViewCarte(scene, copieCarte(cartes.get(index),cp));
					primaryStage.setScene(regarderCarte.getSceneViewCarte());
					cartes.get(index).retournerCarte();
	            });
				
			}
		}
		return ligneCartes;
	}
	

    
    
    private Carte creerCarte(Stage primaryStage, int taille) {
    	
    	Carte carte;
    	if(clientPrincipal.getCarteDuJourRecu()==0)
    	{
    		int nombreAleatoireEntre0Et49 = getRandomCard();
    		
    		RequetesBaseDeDonnees infosCarte = new RequetesBaseDeDonnees();
    		
    		
    		carte = infosCarte.getCarteWithId(nombreAleatoireEntre0Et49, taille, false,true,clientPrincipal);
    		
    		carte.getSPCarte().setOnMouseClicked(event -> {
    			if(clientPrincipal.getCarteDuJourRecu()!=2)
    			{
    				carte.getSPCarte().setMouseTransparent(true);
    				carte.retournerCarte();
    				PauseTransition attente = new PauseTransition(Duration.millis(600));
    		        attente.setOnFinished(e -> carte.getSPCarte().setMouseTransparent(false));
    		        attente.play();
        			clientPrincipal.obtientUneCarte(copieCarte(carte,clientPrincipal));
        			clientPrincipal.setCarteDuJourRecu(2);
					clientPrincipal.getServeur().debloquerCarte(""+carte.getId());
    			}
    			else if(clientPrincipal.getCarteDuJourRecu()==2)
    	    	{
   	    		 ViewCarte regarderCarte = new ViewCarte(ecranAccueil, copieCarte(carte,clientPrincipal));
   	    		 primaryStage.setScene(regarderCarte.getSceneViewCarte());
    	    	}
            });
    		
    	    carte.tailleCarteProperty().bind(
    	            ecranAccueil.widthProperty().multiply(95.0 / 640.0)
    	        );
    		
    	    addHoverScale((carte).getSPCarte(), 1.10, 150);
    	    clientPrincipal.setCarteDuJour(carte); 
    	    clientPrincipal.setCarteDuJourRecu(1);
    	   
    		
            return carte;
    	}else
    	{
    		carte = clientPrincipal.getCarteDuJour();
    		
    		carte.getSPCarte().setOnMouseClicked(event -> {
    			if(clientPrincipal.getCarteDuJourRecu()!=2)
    			{
    				carte.retournerCarte();
        			clientPrincipal.obtientUneCarte(carte);
					clientPrincipal.getServeur().debloquerCarte(""+carte.getId());
        			clientPrincipal.setCarteDuJourRecu(2);
    			}
    			else if(clientPrincipal.getCarteDuJourRecu()==2)
    	    	{
   	    		 ViewCarte regarderCarte = new ViewCarte(ecranAccueil, copieCarte(carte,clientPrincipal));
   	    		 primaryStage.setScene(regarderCarte.getSceneViewCarte());
    	    	}
            });
    		
    		carte.tailleCarteProperty().bind(
    	            ecranAccueil.widthProperty().multiply(95.0 / 640.0)
    	        );
    		
    		return carte;
    	} 	
    }

	public HBox elementsTop(StackPane carte)
	{
		HBox elementsTop = new HBox();
		elementsTop.setAlignment(Pos.CENTER);
		
        HBox.setMargin(carte, new Insets(20,0,0,0));
		
        elementsTop.getChildren().addAll(carte);
		return elementsTop;
	}

	public static int getRandomCard() {
		Random random = new Random();

        int roll = random.nextInt(100) + 1; // 1 à 100

        if (roll <= 55) {
            // Commune (1 - 13)
            return 1 + random.nextInt(13);
        } else if (roll <= 55 + 25) {
            // Rare (14 - 24)
            return 14 + random.nextInt(11);
        } else if (roll <= 55 + 25 + 12) {
            // Épique (25 - 33)
            return 25 + random.nextInt(9);
        } else if (roll <= 55 + 25 + 12 + 5) {
            // Mythique (34 - 41)
            return 34 + random.nextInt(8);
        } else if (roll <= 55 + 25 + 12 + 5 + 2) {
            // Créateur (42 - 48)
            return 42 + random.nextInt(7);
        } else {
            // Légendaire (49 - 50)
            return 49 + random.nextInt(2);
        }
    }
	
	
	public static void addHoverScale(Node node, double scaleFactor, double durationMillis) {
        // Animation d’agrandissement
        ScaleTransition grow = new ScaleTransition(Duration.millis(durationMillis), node);
        grow.setToX(scaleFactor);
        grow.setToY(scaleFactor);

        // Animation de retour
        ScaleTransition shrink = new ScaleTransition(Duration.millis(durationMillis), node);
        shrink.setToX(1.0);
        shrink.setToY(1.0);

        node.setOnMouseEntered(e -> {
            shrink.stop();
            grow.playFromStart();
        });

        node.setOnMouseExited(e -> {
            grow.stop();
            shrink.playFromStart();
        });
    }
	
	public static void playScaleTransition(Node node, double scale, int durationMs) {
	    ScaleTransition st = new ScaleTransition(Duration.millis(durationMs), node);
	    st.setToX(scale);
	    st.setToY(scale);
	    st.play();
	}
	
	public static Carte copieCarte(Carte carte,Client clientPrincipal)
	{
		Carte c = new Carte(
					carte.getTitre(),
					carte.getPv(),
					carte.getAtk(),
					carte.getCheminImage(),
					carte.getRarete(),
					carte.getDescription(),
					carte.getTailleCarte(),
			        false,
			        carte.getEstDansMain(),
			        carte.getId(),
			        clientPrincipal);
		
		return c;
	}
	
	
	public Scene getSceneEcranAccueil()
	{
		return this.ecranAccueil;
	}

}
