package classesPrincipales;


import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.stage.Popup;
import javafx.stage.Stage;
import logic.Client;
import logic.RequetesBaseDeDonnees;
import view.BottomNavBarre;
import view.ViewCarte;
import logic.Serveur;
import view.Carte;

import java.io.File;
import java.util.Random;

import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ObservableValue;

public class CreationCarte {
	private Scene creationCarte;
	private Client clientPrincipal;
	private Stage primaryStage;
	final String BUTTON_STYLE = "-fx-border-radius: 10; -fx-border-width: 3; -fx-border-color: #37966F; "
	            + "-fx-background-color: #D4F7E6; -fx-background-radius: 10; -fx-padding: 10 25; "
	            + "-fx-font-size: 16px;";
	final String HOVER_STYLE = "-fx-background-color: #A0D8FF; -fx-border-color: #37966F;";

    private Carte carte;
	
    private String nom;
    private String description;
    private int attaque;
    private int pv;
    private Rarete rarete;
    private String cheminImage;
    
    private BooleanProperty peutRecreerCarte = new SimpleBooleanProperty(false);
	private Color[] selectedColor;
	
	private BooleanProperty carteValideProperty = new SimpleBooleanProperty(true);
	
	/**
	 * Constructor for the CreationCarte class.
	 * Initializes the scene, sets up the layout, and handles the logic for validating and saving a new card.
	 * * @param pm The primary stage of the application.
	 * @param cp The main client connected to the application.
	 */
	public CreationCarte(Stage pm,Client cp)
	{
		primaryStage = pm;
		primaryStage.setTitle("K-CARTES - Création d'une carte");
		BorderPane contener = new BorderPane();
		creationCarte = new Scene(contener,primaryStage.getScene().getWidth(),primaryStage.getScene().getHeight());
		clientPrincipal = cp;
		
		nom = "";
	    description = "";
	    attaque = 1;
	    pv = 1 ;
	    rarete = Rarete.COMMUNE;
	    selectedColor = new Color[] {Color.web("#A8E27B")};
	    cheminImage = recupererCheminImageAleatoire();

		
		contener.setStyle("""
			    -fx-background-color: linear-gradient(to right, #D4F7E6 0%, #FFFFFF 10%, #FFFFFF 90%, #D4F7E6 100%);
			""");
		
		Label titreCreerCarte = new Label("Création d'une carte !");
		titreCreerCarte.styleProperty().bind(
            creationCarte.widthProperty()
                     .multiply(40.0).divide(900)
                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );
		
        HBox top = new HBox(50);
        top.setAlignment(Pos.CENTER_LEFT);
        
        HBox revenirFleche = new HBox();
	    
	    Image fleche = new Image(getClass().getResourceAsStream("logos/revenirFleche.png"));
	    	ImageView flecheView = new ImageView(fleche);
	    	flecheView.setPickOnBounds(true);
	    	
	    	flecheView.fitWidthProperty().bind(creationCarte.widthProperty().multiply(40.0).divide(900));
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
		
		
		BottomNavBarre navBarre = new BottomNavBarre(creationCarte, primaryStage, this.clientPrincipal,0);
		
		VBox bottom = new VBox(20);
		Button validerCarte = new Button("Valider la carte");
		validerCarte.setStyle(BUTTON_STYLE);
	    
		validerCarte.prefWidthProperty().bind(
	    		creationCarte.widthProperty().multiply(300.0 / 1200.0)
		    );
		validerCarte.maxHeightProperty().bind(
		    		creationCarte.heightProperty().multiply(40.0 / 900.0)
		    );
		    
		validerCarte.hoverProperty().addListener((obs, oldVal, newVal) -> {
		        if (newVal)
		        	validerCarte.setStyle(BUTTON_STYLE + HOVER_STYLE);
		        else
		        	validerCarte.setStyle(BUTTON_STYLE);
		    });
		
		validerCarte.disableProperty().bind(carteValideProperty.not());
		
		validerCarte.setOnAction(e -> {
			try {
				int newId = clientPrincipal.getServeur().getFreeIdCarte();
				carte.setId(newId);

				String extension = ".png"; // adapt if needed

				int idImage = 0;

				// --- Checks if the chosen image is a collection card ---
				boolean estCarteCollection = false;
				String cheminOriginal = carte.getCheminImage();
				try {
					// retrieves the file name without the path
					String nomFichier = new File(cheminOriginal).getName();
					// removes the .png extension
					String numero = nomFichier.replace(".png", "");
					int numCarte = Integer.parseInt(numero);

					if (numCarte >= 1 && numCarte <= 50) {
						estCarteCollection = true;
						idImage = numCarte; // <-- retrieves the card number
					}
				} catch (NumberFormatException ignored) {
					// if it is not a valid number, it is a custom card
				}

				if (!estCarteCollection) {
					idImage = newId; // for custom cards, idImage = newId

					File dossierDestination = new File("images_personnalisees");
					if (!dossierDestination.exists()) dossierDestination.mkdirs();

					File fichierDest = new File(dossierDestination, newId + extension);

					java.nio.file.Files.copy(
						new File(cheminOriginal).toPath(),
						fichierDest.toPath(),
						java.nio.file.StandardCopyOption.REPLACE_EXISTING
					);

					// update path in Carte object
					carte.setCheminImage("images_personnalisees/" + newId + extension);
				} else {
					// collection card: path remains in images_cartes
					carte.setCheminImage(cheminOriginal);
				}

				if(idImage<50)
				{
					// --- DB call ---
					clientPrincipal.getServeur().creerCarte(
						("" + newId),
						carte.getTitre(),
						("" + carte.getPv()),
						("" + carte.getAtk()),
						(""+idImage),
						"none",
						carte.getRarete().toString(),
						carte.getDescription()
					);
				}else
				{
					// --- DB call ---
					clientPrincipal.getServeur().creerCarte(
						("" + newId),
						carte.getTitre(),
						("" + carte.getPv()),
						("" + carte.getAtk()),
						(""+idImage),
						("images_personnalisees/"+idImage+".png"),
						carte.getRarete().toString(),
						carte.getDescription()
					);
				}
				

				// --- gives the card to the player ---
				clientPrincipal.obtientUneCarteHorsCollection(carte);

				// --- return to home screen ---
				EcranAccueil accueil = new EcranAccueil(primaryStage, clientPrincipal);
				primaryStage.setScene(accueil.getSceneEcranAccueil());

			} catch (Exception ex) {
				ex.printStackTrace();
			}
		});

		
		bottom.getChildren().addAll(validerCarte,navBarre.getBottomNavBarre());
		bottom.setAlignment(Pos.CENTER);
		
		contener.setBottom(bottom);
		
		
		HBox center = new HBox(50);
		center.setAlignment(Pos.CENTER);
		
		center.getChildren().addAll(cartePlusBoutonAleatoire(),caracteristiquesCarteBoutons());
		
		peutRecreerCarte.addListener((ObservableValue<? extends Boolean> obs, Boolean oldValue, Boolean newValue) -> {
		    if (!oldValue && newValue) {
		    	
		        center.getChildren().set(0, cartePlusBoutonAleatoire());
		    }
		});
		
		
		contener.setCenter(center);
		
		
		
	}
	
	
	/**
	 * Generates the VBox containing the card preview and the buttons for random generation or image selection.
	 * * @return A VBox containing the card visual and the image control buttons.
	 */
	public VBox cartePlusBoutonAleatoire()
	{
		VBox cartePlusCarteAleatoire = new VBox(15);
		cartePlusCarteAleatoire.setAlignment(Pos.CENTER_LEFT);
		
		
		HBox cartePlusAleatoireLogo = new HBox(10);
		cartePlusAleatoireLogo.setAlignment(Pos.CENTER);
		

		if(nom.isEmpty())
		{
			carte = new Carte("Ma nouvelle carte", 1, 1, cheminImage, Rarete.COMMUNE, 
					"Une magnifique carte que je viens tout juste de créer !", 200, false,false,-1,clientPrincipal);
		}else
		{
			carte = new Carte(nom, pv, attaque, cheminImage, rarete, description, 200, false,false,-1,clientPrincipal);
		}
		EcranAccueil.addHoverScale(carte.getSPCarte(), 1.05, 200); 
		carte.getSPCarte().setOnMouseClicked(event -> {
		    ViewCarte regarderCarte = new ViewCarte(
		        creationCarte,
		        new Carte(
		            carte.getTitre(),
		            carte.getPv(),
		            carte.getAtk(),
		            carte.getCheminImage(),
		            carte.getRarete(),
		            carte.getDescription(),
		            carte.getTailleCarte(),
		            false,
		            false,
		            carte.getId(),
		            clientPrincipal 
		        )
		    );
		    primaryStage.setScene(regarderCarte.getSceneViewCarte());
		});
		

	    carte.tailleCarteProperty().bind(
	            creationCarte.widthProperty().multiply(130 / 640.0)
	        );
	    
	    Image logoAleatoirePourImage = new Image(getClass().getResourceAsStream("logos/aleatoire.png"));
    	ImageView logoAleatoirePourImageView = new ImageView(logoAleatoirePourImage);

    	StackPane logoContainer = new StackPane(logoAleatoirePourImageView);
    	logoContainer.setStyle("""
    		    -fx-border-color: #37966F;
    		    -fx-border-width: 2;
    		    -fx-background-color: D4F7E6;
    		""");

    	logoContainer.maxHeightProperty().bind(logoAleatoirePourImageView.fitHeightProperty());
    
    	logoAleatoirePourImageView.fitWidthProperty().bind(creationCarte.widthProperty().multiply(30.0).divide(900));
    	logoAleatoirePourImageView.fitHeightProperty().bind(logoAleatoirePourImageView.fitWidthProperty());
    	logoAleatoirePourImageView.setPickOnBounds(true);
    	logoContainer.hoverProperty().addListener((obs, oldVal, newVal) -> {
	        if (newVal)
	        	logoContainer.setStyle("-fx-border-color: blue; -fx-border-width: 2;-fx-background-color: #D4F7E6;");
	        else
	        	logoContainer.setStyle("""
	        		    -fx-border-color: #37966F;
	        		    -fx-border-width: 2;
	        		    -fx-background-color: #D4F7E6;
	        		""");
	    });
    	
	    logoAleatoirePourImageView.setOnMouseClicked(event -> {
    		cheminImage = recupererCheminImageAleatoire();
    		peutRecreerCarte.set(true);
        });
	    
	    Image logoDir = new Image(getClass().getResourceAsStream("logos/directory.png"));
    	ImageView logoDirView = new ImageView(logoDir);

    	StackPane logoContainer2 = new StackPane(logoDirView);
    	logoContainer2.setStyle("""
    		    -fx-border-color: #37966F;
    		    -fx-border-width: 2;
    		    -fx-background-color: D4F7E6;
    		""");

    	logoContainer2.maxHeightProperty().bind(logoDirView.fitHeightProperty());                    
    	
    	logoDirView.fitWidthProperty().bind(creationCarte.widthProperty().multiply(30.0).divide(900));
    	logoDirView.fitHeightProperty().bind(logoDirView.fitWidthProperty());

    	logoDirView.setPickOnBounds(true);
    	
    	logoContainer2.hoverProperty().addListener((obs, oldVal, newVal) -> {
	        if (newVal)
	        	logoContainer2.setStyle("-fx-border-color: blue; -fx-border-width: 2;-fx-background-color: #D4F7E6;");
	        else
	        	logoContainer2.setStyle("""
	        		    -fx-border-color: #37966F;
	        		    -fx-border-width: 2;
	        		    -fx-background-color: #D4F7E6;
	        		""");
	    });
    	
    	logoDirView.setOnMouseClicked(event -> {
    	    javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
    	    fileChooser.setTitle("Choisir une image pour la carte");

    	    // Filter: allow only images
    	    FileChooser.ExtensionFilter imageFilter =
    	            new FileChooser.ExtensionFilter("Images (.png, .jpg, .jpeg)", "*.png", "*.jpg", "*.jpeg");
    	    fileChooser.getExtensionFilters().add(imageFilter);

    	    // Opens the dialog box
    	    File fichierSelectionne = fileChooser.showOpenDialog(((Node) event.getSource()).getScene().getWindow());

			if (fichierSelectionne != null) {
				cheminImage = fichierSelectionne.getAbsolutePath(); 
				peutRecreerCarte.set(true);
			}

    	});
    	
    	VBox optionsPhoto = new VBox(15,logoContainer,logoContainer2);
    	optionsPhoto.setAlignment(Pos.CENTER);
	    
	    cartePlusAleatoireLogo.getChildren().addAll(carte.getSPCarte(),optionsPhoto);
		
		Button carteAleatoirement = new Button("Générer une carte aléatoirement");
		carteAleatoirement.setStyle(BUTTON_STYLE);
	    
		carteAleatoirement.prefWidthProperty().bind(
	    		creationCarte.widthProperty().multiply(285.0 / 1200.0)
		    );
		carteAleatoirement.maxHeightProperty().bind(
		    		creationCarte.heightProperty().multiply(40.0 / 900.0)
		    );
		    
		carteAleatoirement.hoverProperty().addListener((obs, oldVal, newVal) -> {
		        if (newVal)
		        	carteAleatoirement.setStyle(BUTTON_STYLE + HOVER_STYLE);
		        else
		        	carteAleatoirement.setStyle(BUTTON_STYLE);
		    });
		

		carteAleatoirement.setOnAction(e -> {
			nom = "Ma carte aléatoire";
	    	description = "Cette carte aléatoire que je viens tout juste de créer est magnifique ";
	    	Random random = new Random();
	    	attaque = random.nextInt(200) + 1;
	    	pv = random.nextInt(400) + 1;

		    Rarete tabRarete[] = {Rarete.COMMUNE,Rarete.RARE,Rarete.EPIQUE,Rarete.MYTHIQUE,Rarete.CREATEUR,Rarete.LEGENDAIRE};
		    int nbrAlePourRareteAle = random.nextInt(6);
		    rarete = tabRarete[nbrAlePourRareteAle];
		    cheminImage = recupererCheminImageAleatoire();
		    
		    peutRecreerCarte.set(true);
		    carteValideProperty.set(true);
	        
		});
		
		
		cartePlusCarteAleatoire.getChildren().addAll(cartePlusAleatoireLogo,carteAleatoirement);
		
		peutRecreerCarte.set(false);
		return cartePlusCarteAleatoire;
	}

	/**
	 * Creates the form allowing the user to modify the card's characteristics.
	 * Includes inputs for name, color/rarity, description, attack, and HP.
	 * * @return A VBox containing the input fields and the validate button.
	 */
	public VBox caracteristiquesCarteBoutons() {
	    final String styleGen = "-fx-border-radius: 10; -fx-border-width: 3; -fx-border-color: #37966F; "
	            + "-fx-background-color: #D4F7E6; -fx-background-radius: 10; -fx-padding: 10 10; "
	            + "-fx-font-size: 16px;";

	    VBox formulaire = new VBox(15);
	    formulaire.setAlignment(Pos.CENTER);
	    formulaire.setPadding(new Insets(20));

	    // --- Card name
	    Label lblNom = new Label("Nom de la carte :");
	    TextField tfNom = new TextField();
	    tfNom.setPromptText("Entrez le nom de la carte");
	    tfNom.setText(nom);
	    tfNom.setStyle(styleGen);
	    tfNom.setMaxWidth(Double.MAX_VALUE); // Expands in parent VBox
	    tfNom.setTextFormatter(new TextFormatter<String>(change ->
	    change.getControlNewText().length() <= 20 ? change : null));
	    tfNom.textProperty().addListener((obs, oldVal, newVal) -> {
	        if (!newVal.equals(oldVal)) carteValideProperty.set(false);
	    });

	    VBox vNom = new VBox(5, lblNom, tfNom);
	    vNom.setMaxWidth(Double.MAX_VALUE);

	    // --- Color
	    Label lblCouleur = new Label("Couleur principale :");
	    Button btnCouleur = new Button("Choisir une rareté");
	    Rectangle rectCouleur = new Rectangle(20, 20, selectedColor[0]);
	    rectCouleur.setStroke(Color.BLACK);  
	    rectCouleur.setStrokeWidth(2); 
	    btnCouleur.setGraphic(rectCouleur);
	    btnCouleur.setStyle(styleGen);
	    btnCouleur.setMaxWidth(Double.MAX_VALUE); 
	    btnCouleur.hoverProperty().addListener((obs, oldVal, newVal) -> {
	        if (newVal)
	        	btnCouleur.setStyle(styleGen + HOVER_STYLE);
	        else
	        	btnCouleur.setStyle(styleGen);
	    });


	    VBox vCouleur = new VBox(5, lblCouleur, btnCouleur);
	    vCouleur.setMaxWidth(Double.MAX_VALUE);


	    GridPane titrePlusCouleurs = new GridPane();
	    titrePlusCouleurs.setHgap(15); 
	    titrePlusCouleurs.setAlignment(Pos.CENTER);
	    titrePlusCouleurs.setMaxWidth(Double.MAX_VALUE);
	    
	    ColumnConstraints cc = new ColumnConstraints();
	    cc.setHgrow(Priority.ALWAYS);
	    cc.setPercentWidth(50); 
	    titrePlusCouleurs.getColumnConstraints().addAll(cc, cc);

	    // Ajout des VBox au GridPane
	    titrePlusCouleurs.add(vNom, 0, 0); // Column 0, Row 0
	    titrePlusCouleurs.add(vCouleur, 1, 0); // Column 1, Row 0
	    
	    
	    // Color selection popup (unchanged)
	    Popup popupCouleurs = new Popup();
	    HBox palette = new HBox(8);
	    palette.setPadding(new Insets(8));
	    palette.setStyle("-fx-background-color: white; -fx-border-color: #666; -fx-border-radius: 6; -fx-background-radius: 6;");

	    Color[] couleurs = new Color[]{
	            Color.web("#A8E27B"), // green "0xa8e27bff"
	            Color.web("#98E8FF"), // blue "0x98e8ffff"
	            Color.web("#FF99FF"), // violet "0xff99ffff"
	            Color.web("#FF8686"), // red "0xff8686ff"
	            Color.web("#FF9933"), // orange "0xff9933ff"
	            Color.web("#FFFF66")  // yellow "0xffff66ff"
	    };


	    for (Color c : couleurs) {
	        Rectangle r = new Rectangle(36, 24, c);
	        r.setStroke(Color.WHITE);
	        r.setStrokeWidth(2);

	        // --- Hover effect: blue border when mouse is over
	        r.setOnMouseEntered(e -> {
	            r.setStroke(Color.BLUE);
	            r.setStrokeWidth(2);
	        });

	        r.setOnMouseExited(e -> {
	            r.setStroke(Color.WHITE);
	            r.setStrokeWidth(2);
	        });

	        // --- Click: selects the color
	        r.setOnMouseClicked(e -> {
	            selectedColor[0] = c;
	            rectCouleur.setFill(c);
	            popupCouleurs.hide();
	            carteValideProperty.set(false);
	        });

	        palette.getChildren().add(r);
	    }
	    
	    

	    popupCouleurs.getContent().add(palette);
	    popupCouleurs.setAutoHide(true);

	    btnCouleur.setOnAction(e -> {
	        if (!popupCouleurs.isShowing()) {
	            popupCouleurs.show(
	                    btnCouleur,
	                    btnCouleur.getScene().getWindow().getX() + btnCouleur.localToScene(0, 0).getX() + btnCouleur.getScene().getX(),
	                    btnCouleur.getScene().getWindow().getY() + btnCouleur.localToScene(0, 0).getY() + btnCouleur.getScene().getY() + btnCouleur.getHeight()
	            );
	        } else {
	            popupCouleurs.hide();
	        }
	    });

	    // --- Description (unchanged)
	    Label lblDescription = new Label("Description :");
	    TextArea taDescription = new TextArea();
	    taDescription.setPromptText("Décrivez la carte (100 caractères max)");
	    taDescription.setText(description);
	    taDescription.setWrapText(true);
	    taDescription.setPrefRowCount(3);
	    taDescription.setStyle(styleGen);
	    taDescription.setMaxWidth(Double.MAX_VALUE); 
	    taDescription.textProperty().addListener((obs, oldVal, newVal) -> {
	        if (newVal.length() > 76) {
	            taDescription.setText(oldVal); // character limit
	        } else if (newVal.contains("\n")) {
	            taDescription.setText(newVal.replace("\n", "")); // removes line breaks
	        }
	        if (!newVal.equals(oldVal)) carteValideProperty.set(false);
	    });

	    VBox vDesc = new VBox(5, lblDescription, taDescription);
	    vDesc.setMaxWidth(Double.MAX_VALUE);


	   
	    Label lblAttaque = new Label("Attaque (1 - 200) :");
	    Spinner<Integer> spAttaque = getSpinnerAtk(styleGen);
	    spAttaque.setMaxWidth(Double.MAX_VALUE);
	    HBox.setHgrow(spAttaque, Priority.ALWAYS);

	    Label lblPV = new Label("PV (1 - 400) :");
	    Spinner<Integer> spPV = getSpinnerPv(styleGen);
	    spPV.setMaxWidth(Double.MAX_VALUE);
	    HBox.setHgrow(spPV, Priority.ALWAYS); 
	 

	    VBox vAttaque = new VBox(5, lblAttaque, spAttaque);
	    VBox vPV = new VBox(5, lblPV, spPV);

	    HBox spinners = new HBox(15, vPV, vAttaque);
	    spinners.setAlignment(Pos.CENTER);
	    spinners.setMaxWidth(Double.MAX_VALUE);
	    HBox.setHgrow(vAttaque, Priority.ALWAYS);
	    HBox.setHgrow(vPV, Priority.ALWAYS);

	    // --- Validate button (unchanged)
	    Button btnValider = new Button("Valider les changements");
	    btnValider.setStyle(styleGen);
	    btnValider.setMaxWidth(300); 
	    btnValider.setAlignment(Pos.CENTER);
	    VBox.setMargin(btnValider, new Insets(10,0,0,0));
	    
	    btnValider.hoverProperty().addListener((obs, oldVal, newVal) -> {
	        if (newVal)
	        	btnValider.setStyle(styleGen + HOVER_STYLE);
	        else
	        	btnValider.setStyle(styleGen);
	    });

	    
	    Label champsInvalides = new Label("Veuillez remplir tout les champs");
	    champsInvalides.setStyle("-fx-text-fill: red;");
	    champsInvalides.setVisible(false); 

	    btnValider.setOnAction(e -> {
	    	nom = tfNom.getText();
	    	description = taDescription.getText();
	    	attaque= spAttaque.getValue();
	        pv = spPV.getValue();
	        
	        if(nom.isEmpty() || description.isEmpty())
	        {
	        	champsInvalides.setVisible(true);
	        }else
	        {
	        	champsInvalides.setVisible(false);
		        rarete = newRareteWithColor(selectedColor[0].toString());
		        peutRecreerCarte.set(true);
		        carteValideProperty.set(true);
	        }
	    });
	    
	    

	    formulaire.getChildren().addAll(titrePlusCouleurs, spinners, vDesc, btnValider, champsInvalides);
	    return formulaire;
	}
	
	/**
	 * Creates and configures the Spinner for the Attack attribute.
	 * Adds listeners to prevent invalid input.
	 * * @param styleGen The CSS style string to apply to the spinner.
	 * @return A configured Spinner for integer values.
	 */
	public Spinner<Integer> getSpinnerAtk(String styleGen)
	{
	    Spinner<Integer> spAttaque = new Spinner<>();
	    SpinnerValueFactory<Integer> attaqueFactory =
	            new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 200, attaque);
	    spAttaque.setValueFactory(attaqueFactory);
	    spAttaque.setEditable(true);
	    spAttaque.setStyle(styleGen);

	    TextField edAttaque = spAttaque.getEditor();

	    // --- Prevents entry of any non-numeric character (like "-")
	    edAttaque.textProperty().addListener((obs, oldVal, newVal) -> {
	        if (newVal != null && !newVal.matches("\\d*")) {
	            edAttaque.setText(newVal.replaceAll("[^\\d]", ""));
	            return; // avoid continuing the rest while cleaning
	        }

	        if (newVal == null || newVal.isEmpty()) {
	            attaqueFactory.setValue(1);
	            Platform.runLater(() -> {
	                if (edAttaque.getText().isEmpty()) {
	                    edAttaque.setText("1");
	                    edAttaque.positionCaret(edAttaque.getText().length());
	                }
	            });
	            return;
	        }

	        try {
	            int value = Integer.parseInt(newVal);
	            if (value < 1) {
	                attaqueFactory.setValue(1);
	                Platform.runLater(() -> edAttaque.setText("1"));
	            } else if (value > 200) {
	                attaqueFactory.setValue(200);
	                Platform.runLater(() -> edAttaque.setText("200"));
	            } else {
	                attaqueFactory.setValue(value);
	            }
	        } catch (NumberFormatException e) {
	            Platform.runLater(() -> edAttaque.setText(oldVal));
	        }
	    });

	    spAttaque.valueProperty().addListener((obs, oldV, newV) -> {
	        if (newV == null) {
	            attaqueFactory.setValue(1);
	            Platform.runLater(() -> edAttaque.setText("0"));
	        }
	        if (!newV.equals(oldV)) carteValideProperty.set(false);
	    });
	    return spAttaque;
	}

	/**
	 * Creates and configures the Spinner for the PV (Health Points) attribute.
	 * Adds listeners to prevent invalid input.
	 * * @param styleGen The CSS style string to apply to the spinner.
	 * @return A configured Spinner for integer values.
	 */
	public Spinner<Integer> getSpinnerPv(String styleGen)
	{
	    Spinner<Integer> spPV = new Spinner<>();
	    SpinnerValueFactory<Integer> pvFactory =
	            new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 400, pv);
	    spPV.setValueFactory(pvFactory);
	    spPV.setEditable(true);
	    spPV.setStyle(styleGen);

	    TextField edPV = spPV.getEditor();

	    // --- Prevents entry of any non-numeric character (like "-")
	    edPV.textProperty().addListener((obs, oldVal, newVal) -> {
	        if (newVal != null && !newVal.matches("\\d*")) {
	            edPV.setText(newVal.replaceAll("[^\\d]", ""));
	            return;
	        }

	        if (newVal == null || newVal.isEmpty()) {
	            pvFactory.setValue(1);
	            Platform.runLater(() -> {
	                if (edPV.getText().isEmpty()) {
	                    edPV.setText("1");
	                    edPV.positionCaret(edPV.getText().length());
	                }
	            });
	            return;
	        }

	        try {
	            int value = Integer.parseInt(newVal);
	            if (value < 1) {
	                pvFactory.setValue(1);
	                Platform.runLater(() -> edPV.setText("1"));
	            } else if (value > 400) {
	                pvFactory.setValue(400);
	                Platform.runLater(() -> edPV.setText("400"));
	            } else {
	                pvFactory.setValue(value);
	            }
	        } catch (NumberFormatException e) {
	            Platform.runLater(() -> edPV.setText(oldVal));
	        }
	    });

	    spPV.valueProperty().addListener((obs, oldV, newV) -> {
	        if (newV == null) {
	            pvFactory.setValue(1);
	            Platform.runLater(() -> edPV.setText("1"));
	        }
	        if (!newV.equals(oldV)) carteValideProperty.set(false);
	    });

	    return spPV;
	}
	
	/**
	 * Determines the rarity of a card based on the selected color code.
	 * * @param x The hex string representing the color.
	 * @return The corresponding Rarete enum value.
	 */
	public Rarete newRareteWithColor(String x)
	{
		switch (x) {
        case "0xa8e27bff":
            return Rarete.COMMUNE;
            
        case "0x98e8ffff": 
            return Rarete.RARE;
            
        case "0xff99ffff": 
            return Rarete.EPIQUE;
            
        case "0xff8686ff": 
            return Rarete.MYTHIQUE;
            
        case "0xff9933ff": 
            return Rarete.CREATEUR;
            
        case "0xffff66ff": 
            return Rarete.LEGENDAIRE;
		}
		return rarete; // Normally it should never arrive here...
	}
	
	
	 /**
	  * Retrieves the filename of a random image from the "images_cartes" directory.
	  * * @return The name of a randomly selected file, or null if no files are found.
	  */
	 public static String recupererCheminImageAleatoire() 
	 {
	        File dossier = new File("images_cartes");
	        File[] fichiers = dossier.listFiles(File::isFile);
	        
	        if (fichiers == null || fichiers.length == 0) {
	            //System.err.println("Aucun fichier trouvé dans le dossier : " + "img_carre/");
	            return null;
	        }

	        Random random = new Random();
	        File fichierChoisi = fichiers[random.nextInt(fichiers.length)];

	        return fichierChoisi.getName();
	   }
	
	
	
	/**
	 * Gets the Scene object for the card creation screen.
	 * * @return The Scene object.
	 */
	public Scene getSceneCreationCarte()
	{
		return this.creationCarte;
	}

}