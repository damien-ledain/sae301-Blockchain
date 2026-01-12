package classesPrincipales;

import java.io.File;

import echange.ProposerEchange;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;
import logic.Client;
import logic.RequetesBaseDeDonnees;
import view.BottomNavBarre;
import view.ViewCarte;
import logic.Serveur;
import view.Carte;

public class Utilisateur {
	private Scene utilisateur;
	private Client clientPrincipal;
	private Stage primaryStage;
	
	private BorderPane contener1;
	private BorderPane contener2;
	private VBox contenerContener2;
	private boolean contener1Active = true;
	
	private String BUTTON_STYLE = "-fx-background-color: #D4F7E6; -fx-background-radius: 20;-fx-text-fill: #37966F;";
    private String HOVER_STYLE = "-fx-background-color: #A0D8FF;";
    
    private  String EDIT_HOVER_STYLE = "-fx-opacity: 0.7; -fx-scale-x: 1.1; -fx-scale-y: 1.1;";
    private  String EDIT_DEFAULT_STYLE = "-fx-opacity: 1.0; -fx-scale-x: 1.0; -fx-scale-y: 1.0;";
	
	/**
	 * Constructor of the Utilisateur class.
	 * Initializes the user profile interface with two main containers for different views (profile overview and image selection).
	 * Sets up the layout, buttons (including disconnect), and navigation.
	 * * @param pm The primary stage of the application.
	 * @param cp The main client object containing user data.
	 * @param newCartePref The ID of the user's preferred card to display (or -1 if none).
	 */
	public Utilisateur(Stage pm,Client cp, int newCartePref)
	{
		clientPrincipal = cp;
		primaryStage = pm;

		primaryStage.setTitle("K-CARTES - Utilisateur");
		
		clientPrincipal.setCartePrefere(newCartePref);
		
		contener1 = new BorderPane();
		contener2 = new BorderPane();
		
		utilisateur = new Scene(contener1,primaryStage.getScene().getWidth(),primaryStage.getScene().getHeight());
		
		contener1.setStyle("""
			    -fx-background-color: linear-gradient(to right, #D4F7E6 0%, #FFFFFF 10%, #FFFFFF 90%, #D4F7E6 100%);
			""");
		
		BottomNavBarre bottomNav = new BottomNavBarre(utilisateur, primaryStage, clientPrincipal,0);
		
	    Button seDeconnecter = new Button("");
	    seDeconnecter.setStyle(BUTTON_STYLE);
	    seDeconnecter.setEffect(Historique.creerOmbre());

	    // Bind width/height proportional to the window
	    seDeconnecter.prefWidthProperty().bind(
	        utilisateur.widthProperty().multiply(400.0 / 1200.0)
	    );
	    seDeconnecter.minHeightProperty().bind(
		        utilisateur.heightProperty().multiply(50.0 / 900.0)
		    );
	    seDeconnecter.maxHeightProperty().bind(
	        utilisateur.heightProperty().multiply(50.0 / 900.0)
	    );
	    Label nomBtn =new Label("Se deconnecter");
	    nomBtn.fontProperty().bind(
    		    Bindings.createObjectBinding(
    		        () -> Font.font("Arial", FontWeight.BOLD, utilisateur.getWidth() * 11 / 700),
    		        utilisateur.widthProperty()
    		    )
    		);
	    seDeconnecter.setGraphic(nomBtn);


	    seDeconnecter.hoverProperty().addListener((obs, oldVal, newVal) -> {
	        if (newVal)
	        	seDeconnecter.setStyle(BUTTON_STYLE + HOVER_STYLE);
	        else
	        	seDeconnecter.setStyle(BUTTON_STYLE);
	    });

	 
	    seDeconnecter.setOnAction(e -> {
	    	Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
	        alert.setTitle("Confirmation de déconnexion");
	        alert.setHeaderText("Êtes-vous vraiment sûr de vouloir vous déconnecter ?");

	        ButtonType boutonConfirmer = new ButtonType("Se déconnecter");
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
					clientPrincipal.getServeur().deconnexionClient();
					clientPrincipal.getMediaPlayer().stop();
	            	Connexion connexion = new Connexion(primaryStage,new Client(),clientPrincipal.getServeur());
	                Scene scene = connexion.getSceneConnexion();
	                
	                primaryStage.setScene(scene);
	            }
	        });
	    });
	    
	    seDeconnecter.setTranslateX(-50); 
		
		VBox bottom = new VBox(15,seDeconnecter,bottomNav.getBottomNavBarre());
		bottom.setAlignment(Pos.CENTER_RIGHT);
		
		
		Label titreCreerCarte1 = new Label("Ici vous pouvez configurer votre magnifique profil ! ");
		titreCreerCarte1.styleProperty().bind(
            utilisateur.widthProperty()
                     .multiply(25.0).divide(900)
                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );
		
        HBox top1 = new HBox(50);
        top1.setAlignment(Pos.CENTER_LEFT);
        
        HBox revenirFleche1 = new HBox();
	    
	    Image fleche1 = new Image(getClass().getResourceAsStream("logos/revenirFleche.png"));
	    	ImageView flecheView1 = new ImageView(fleche1);
	    	flecheView1.setPickOnBounds(true);
	    	
	    	flecheView1.fitWidthProperty().bind(utilisateur.widthProperty().multiply(40.0).divide(900));
	    	flecheView1.fitHeightProperty().bind(flecheView1.fitWidthProperty());
	    	EcranAccueil.addHoverScale(flecheView1, 1.15, 200);
	
	    	revenirFleche1.getChildren().add(flecheView1);
	    	
	    	HBox.setMargin(revenirFleche1, new Insets(20,0,0,20));
	    	HBox.setMargin(titreCreerCarte1, new Insets(20,0,0,0));
	    	
	    	revenirFleche1.setOnMouseClicked(event -> {
	    		EcranAccueil ecranAccueil = new EcranAccueil(primaryStage, clientPrincipal);
		        primaryStage.setScene(ecranAccueil.getSceneEcranAccueil());
	        });
	    	
	    	top1.getChildren().addAll(revenirFleche1,titreCreerCarte1);
	    	
	    	contener1.setTop(top1);
	    	refreshBorderPane1();
		contener1.setBottom(bottom);
		
		
		
		Label newPdp = new Label("Choisissez une nouvelle photo de profil ! ");
		newPdp.styleProperty().bind(
            utilisateur.widthProperty()
                     .multiply(25.0).divide(900)
                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );
		
        HBox top = new HBox(50);
        top.setAlignment(Pos.CENTER_LEFT);
        
        HBox revenirFleche = new HBox();
	    
	    Image fleche = new Image(getClass().getResourceAsStream("logos/revenirFleche.png"));
	    	ImageView flecheView = new ImageView(fleche);
	    	flecheView.setPickOnBounds(true);
	    	
	    	flecheView.fitWidthProperty().bind(utilisateur.widthProperty().multiply(40.0).divide(900));
	    	flecheView.fitHeightProperty().bind(flecheView.fitWidthProperty());
	    	EcranAccueil.addHoverScale(flecheView, 1.15, 200);
	
	    	revenirFleche.getChildren().add(flecheView);
	    	
	    	HBox.setMargin(revenirFleche, new Insets(20,0,0,20));
	    	HBox.setMargin(newPdp, new Insets(20,0,0,0));
	    	
	    	revenirFleche.setOnMouseClicked(event -> {
	    		switcherBorderpane();
	        });
	    	
	    	top.getChildren().addAll(revenirFleche,newPdp);
		
		contener2.setTop(top);
		
		
		VBox tmp = new VBox();
		VBox tmp1 = new VBox();
		
		contenerContener2 = new VBox(30,tmp,tmp1);
		contenerContener2.setAlignment(Pos.TOP_CENTER);
		refreshBorderPane2ImagePrincipale();
		initialiserBorderPane2Images();
		
		contener2.setCenter(contenerContener2);
		
		contener2.setStyle("""
			    -fx-background-color: linear-gradient(to right, #D4F7E6 0%, #FFFFFF 10%, #FFFFFF 90%, #D4F7E6 100%);
			""");
		
		
		
		BottomNavBarre bottomNav2 = new BottomNavBarre(utilisateur, primaryStage, clientPrincipal,0);
		
		contener2.setBottom(bottomNav2.getBottomNavBarre());
		
		
	}
	
	/**
	 * Switches between the two main border panes (profile view vs. profile picture selection).
	 * Updates the root of the scene accordingly.
	 */
	public void switcherBorderpane()
	{
		if(contener1Active)
		{
			utilisateur.setRoot(contener2);
			contener1Active = false;
		}else
		{
			utilisateur.setRoot(contener1);
			contener1Active = true;
		}
	}
	
	/**
	 * Refreshes the content of the first border pane (main profile view).
	 * Re-generates the profile information, including the profile picture, username edit controls, 
	 * and the preferred card display with visual effects.
	 */
	public void refreshBorderPane1()
	{
	    VBox pdpPlusEdit = recupHBoxphotoDeProfil(1);

	    Carte cartePrefere;
	    if(clientPrincipal.getCartePrefere()==-1)
	    {
	        cartePrefere = new Carte(200,false);
			cartePrefere.tailleCarteProperty().bind(utilisateur.widthProperty().multiply(140).divide(1200));
	        
	    }else
	    {
	        RequetesBaseDeDonnees bdd = new RequetesBaseDeDonnees();
	        cartePrefere = bdd.getCarteWithId(clientPrincipal.getCartePrefere(), 140, false, false, clientPrincipal);
	        cartePrefere.getSPCarte().setOnMouseClicked(event -> {
	            ViewCarte viewCarte = new ViewCarte(utilisateur, EcranAccueil.copieCarte(cartePrefere,clientPrincipal));
	            primaryStage.setScene(viewCarte.getSceneViewCarte());
	        });
	        cartePrefere.tailleCarteProperty().bind(utilisateur.widthProperty().multiply(140).divide(1200));
	        
	        DropShadow glow = new DropShadow();
	        glow.setColor(Color.web("#FFA500"));
	        glow.setRadius(5);      // Larger radius
	        glow.setSpread(0.1);     // Very intense glow
	        glow.setOffsetX(0);
	        glow.setOffsetY(0);

	        // === Animation : permanent pulsation ===
	        Timeline pulse = new Timeline(
	            new KeyFrame(Duration.ZERO,
	                new KeyValue(glow.radiusProperty(), 10),
	                new KeyValue(glow.spreadProperty(), 0.4)
	            ),
	            new KeyFrame(Duration.seconds(1.2),
	                new KeyValue(glow.radiusProperty(), 30),
	                new KeyValue(glow.spreadProperty(), 0.75)
	            )
	        );
	        pulse.setCycleCount(Animation.INDEFINITE);
	        pulse.setAutoReverse(true);

	        // apply permanent effect
	        cartePrefere.getSPCarte().setEffect(glow);

	        // === Bonus : intensification on hover ===
	        cartePrefere.getSPCarte().setOnMouseEntered(e -> {
	            glow.setRadius(70);  // even larger
	            glow.setSpread(0.9); // shine boost
	        });

	        cartePrefere.getSPCarte().setOnMouseExited(e -> {
	            glow.setRadius(40);  
	            glow.setSpread(0.6);
	        });

	        // start animation
	        pulse.play();
	    }

	    Image edit = new Image(getClass().getResourceAsStream("logos/Edit.png"));

	    ImageView editLeft = newEditView(edit);
	    editLeft.setVisible(false); 

	    ImageView editRight = newEditView(edit); 
	    
	    editRight.setOnMouseClicked(e -> {

	        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
	        alert.setTitle("Changer de nom d’utilisateur");
	        alert.setHeaderText("Veuillez entrer votre nouveau nom :");

	        TextField textField = new TextField();
	        textField.setPromptText("Nouveau nom ");

	        // === Physical limit to 20 characters ===
	        textField.setTextFormatter(new TextFormatter<String>(change -> {
	            if (change.isContentChange()) {
	                int newLength = change.getControlNewText().length();
	                if (newLength > 10) {
	                    return null; // blocks input
	                }
	            }
	            return change;
	        }));

	        alert.getDialogPane().setContent(textField);

	        ButtonType confirmer = new ButtonType("Confirmer", ButtonBar.ButtonData.OK_DONE);
	        ButtonType annuler = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);
	        alert.getButtonTypes().setAll(confirmer, annuler);

	        alert.initOwner(primaryStage);
	        alert.showAndWait().ifPresent(response -> {

	            if (response == confirmer) {
	                String nouveauNom = textField.getText().trim();

	                if (!nouveauNom.isEmpty()) {

	                    clientPrincipal.setNomUtilisateur(nouveauNom);
						clientPrincipal.getServeur().modifierNom(nouveauNom);
	                    refreshBorderPane1();
	                }
	            }
	        });
	    });

	    Label nomJoueur = new Label(clientPrincipal.getNomUtilisateur());
	    nomJoueur.styleProperty().bind(
	        utilisateur.widthProperty()
	            .multiply(20.0).divide(900)
	            .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold;"
	                    + "-fx-underline: true;-fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
	    );

	    HBox nomJoueurBox = new HBox(editLeft, nomJoueur, editRight);
	    nomJoueurBox.setAlignment(Pos.CENTER);
	    nomJoueurBox.setSpacing(20);
	    
	    
	    Label labelCartePrefere = new Label("Voici votre carte préférée :");
	    labelCartePrefere.styleProperty().bind(
	        utilisateur.widthProperty()
	            .multiply(24.0).divide(900)
	            .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold;"
	                    + "-fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
	    );
	    
	    ImageView editCarteVisible = newEditView(edit);
	    editCarteVisible.setOnMouseClicked(e ->{
	    		VBox center = Collection.genererCollection("utilisateur",
	    				utilisateur,
	    				primaryStage,
	    				clientPrincipal,
	    				new JoueurChangeSaMain(),
	    				contener1,
	    				new ProposerEchange(),
	    				new Client());
	    		
	    		BottomNavBarre newBarre = new BottomNavBarre(utilisateur, primaryStage, clientPrincipal,0);
	    		contener1.setBottom(newBarre.getBottomNavBarre());
	    		
	    		Label spaceur = new Label("Choisissez une nouvelle photo de profil ! ");
	    		spaceur.styleProperty().bind(
	                utilisateur.widthProperty()
	                         .multiply(25.0).divide(900)
	                         .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
	        );
	    		spaceur.setVisible(false);
	    		
            HBox top = new HBox(50);
            top.setAlignment(Pos.CENTER_LEFT);
            
            HBox revenirFleche = new HBox();
	    	    
	    	    Image fleche = new Image(getClass().getResourceAsStream("logos/revenirFleche.png"));
	    	    	ImageView flecheView = new ImageView(fleche);
	    	    	flecheView.setPickOnBounds(true);
	    	    	
	    	    	flecheView.fitWidthProperty().bind(utilisateur.widthProperty().multiply(40.0).divide(900));
	    	    	flecheView.fitHeightProperty().bind(flecheView.fitWidthProperty());
	    	    	EcranAccueil.addHoverScale(flecheView, 1.15, 200);
	    	
	    	    	revenirFleche.getChildren().add(flecheView);
	    	    	
	    	    	HBox.setMargin(revenirFleche, new Insets(20,0,0,20));
	    	    	HBox.setMargin(spaceur, new Insets(20,0,0,0));
	    	    	
	    	    	revenirFleche.setOnMouseClicked(event -> {
	    	    			Utilisateur uti = new Utilisateur(primaryStage,clientPrincipal,clientPrincipal.getCartePrefere());
			        	primaryStage.setScene(uti.getSceneUtilisateur());
	    	    });
	    	    	
	    	    	top.getChildren().addAll(revenirFleche,spaceur);
	    	    	
	    	    	contener1.setCenter(center);
	    	    	contener1.setTop(top);
	    		
	    });
	    
	    ImageView editCarteInvisible = newEditView(edit);
	    editCarteInvisible.setVisible(false);
	    

	    HBox cartePlusEdit = new HBox(20,editCarteInvisible,cartePrefere.getSPCarte(),editCarteVisible);
	    cartePlusEdit.setAlignment(Pos.BOTTOM_CENTER);
	    
	    VBox cartePlusLabel = new VBox(20,labelCartePrefere,cartePlusEdit);
	    cartePlusLabel.setAlignment(Pos.CENTER);
	    
	    VBox pdpPlusNomJoueur = new VBox(20,pdpPlusEdit, nomJoueurBox);
	    pdpPlusNomJoueur.setAlignment(Pos.CENTER);

	    VBox finalCenter = new VBox(30, pdpPlusNomJoueur, cartePlusLabel);
	    finalCenter.setAlignment(Pos.TOP_CENTER);

	    contener1.setCenter(finalCenter);
	}
	
	/**
	 * Refreshes the main profile image displayed in the second border pane.
	 * Updates the `contenerContener2` children with the current profile picture.
	 */
	public void refreshBorderPane2ImagePrincipale()
	{
		VBox aAjouter = recupHBoxphotoDeProfil(2);
		aAjouter.setAlignment(Pos.TOP_CENTER);
		
		contenerContener2.getChildren().set(0, aAjouter);
		
	}
	
	/**
	 * Initializes the grid of available profile images in the second border pane.
	 * Creates a selection interface allowing the user to choose a new profile picture from a predefined set.
	 */
	public void initialiserBorderPane2Images()
	{
		VBox imagesDifferentes = new VBox(20);
		imagesDifferentes.setAlignment(Pos.CENTER);
		imagesDifferentes.setStyle("-fx-border-radius: 10; -fx-border-width: 3; -fx-border-color: #37966F; "
	            + "-fx-background-color: #D4F7E6; -fx-background-radius: 10; -fx-padding: 10 10; "
	            + "-fx-font-size: 16px;");
	     
		imagesDifferentes.minWidthProperty().bind(utilisateur.widthProperty().multiply(600).divide(1200));
		imagesDifferentes.maxWidthProperty().bind(utilisateur.widthProperty().multiply(600).divide(1200));
		imagesDifferentes.maxHeightProperty().bind(utilisateur.heightProperty().multiply(400).divide(900));
		imagesDifferentes.setSpacing(10);
		imagesDifferentes.setAlignment(Pos.CENTER);
		imagesDifferentes.setPadding(new Insets(10));
		
		HBox ligne1 = new HBox(20);
		ligne1.maxWidthProperty().bind(imagesDifferentes.widthProperty().multiply(600).divide(1200));
		HBox ligne2 = new HBox(20);
		ligne2.maxWidthProperty().bind(imagesDifferentes.widthProperty().multiply(600).divide(1200));
		HBox ligne3 = new HBox(20);
		ligne3.maxWidthProperty().bind(imagesDifferentes.widthProperty().multiply(600).divide(1200));
		
		int tab1[] = {50,23,4,37,19};
		int tab2[] = {10,24,26,46,11};
		int tab3[] = {2,36,20,25,5};
		
		for(int k = 0;k<5;k++)
		{
			ligne1.getChildren().add(creerPhotoProfil(tab1[k]));
			ligne2.getChildren().add(creerPhotoProfil(tab2[k]));
			ligne3.getChildren().add(creerPhotoProfil(tab3[k]));
		}
		
		imagesDifferentes.getChildren().addAll(ligne1,ligne2,ligne3);
		
		contenerContener2.getChildren().set(1, imagesDifferentes);
		
	    // 50,23,4,37,19,10,24,26,46,11,2,36,20,25,5
	}
	
	
	/**
	 * Creates a StackPane representing a selectable profile picture.
	 * Configures the image view, circular clipping, hover effects, and click listener to update the profile picture.
	 * * @param idImagePdpDansBdd The ID of the image in the database/resources.
	 * @return A StackPane containing the formatted and interactive profile image.
	 */
	public StackPane creerPhotoProfil(int idImagePdpDansBdd)
	{

	    // === Profile picture ===
	    StackPane photoContener = new StackPane();
	    photoContener.setPrefSize(60, 60);
	    photoContener.setMaxSize(60, 60);
	    
		Image image;
        if (clientPrincipal.getListeImages().containsKey(idImagePdpDansBdd+".png")) 
        {
            image = clientPrincipal.getListeImages().get(idImagePdpDansBdd+".png");
        } else 
        {
            File imgChoisi = new File("images_cartes/" + idImagePdpDansBdd+".png");
            image = new Image(imgChoisi.toURI().toString());
            clientPrincipal.getListeImages().put(idImagePdpDansBdd+".png", image);
        }

	    ImageView profileImageView = new ImageView(image);
	    profileImageView.setPreserveRatio(true);

	    // Bind image size
	    profileImageView.fitWidthProperty().bind(
	        utilisateur.widthProperty().multiply(60.0 / 1200.0)
	    );
	    profileImageView.fitHeightProperty().bind(profileImageView.fitWidthProperty());

	    // Bind container
	    photoContener.prefWidthProperty().bind(profileImageView.fitWidthProperty());
	    photoContener.prefHeightProperty().bind(profileImageView.fitHeightProperty());

	    // Circular clip
	    Circle clip = new Circle();
	    clip.radiusProperty().bind(profileImageView.fitWidthProperty().divide(2));
	    clip.centerXProperty().bind(profileImageView.fitWidthProperty().divide(2));
	    clip.centerYProperty().bind(profileImageView.fitHeightProperty().divide(2));
	    profileImageView.setClip(clip);

	    // === Circular border ===
	    Circle borderCircle = new Circle();
	    borderCircle.radiusProperty().bind(profileImageView.fitWidthProperty().divide(2));
	    borderCircle.setFill(Color.TRANSPARENT);

	    // Transparent border initially
	    borderCircle.setStroke(Color.TRANSPARENT);
	    borderCircle.setStrokeWidth(3);

	    photoContener.getChildren().addAll(profileImageView, borderCircle);

	    // === Hover : blue effect ===
	    photoContener.setOnMouseEntered(e -> borderCircle.setStroke(Color.web("#3796FF")));
	    photoContener.setOnMouseExited(e -> borderCircle.setStroke(Color.TRANSPARENT));
	    
 		photoContener.setOnMouseClicked(event -> {
			clientPrincipal.getServeur().modifierImageProfil(""+idImagePdpDansBdd);
 		    clientPrincipal.setImagePdp(idImagePdpDansBdd);
 		    refreshBorderPane2ImagePrincipale();
 		    refreshBorderPane1();

 		});


	    // Shadow (if you want to keep your effect)
	    photoContener.setEffect(Historique.creerOmbre());

	    return photoContener;
	}
	
	/**
	 * Creates a styled ImageView for an edit button.
	 * Sets up responsive sizing, hover scaling effects, and opacity changes.
	 * * @param edit The Image object for the edit icon.
	 * @return A configured ImageView acting as an edit button.
	 */
	public ImageView newEditView(Image edit)
	{
		ImageView editView = new ImageView(edit);
		editView.setPickOnBounds(true);
		
		editView.fitWidthProperty().bind(utilisateur.widthProperty().multiply(20.0).divide(900));
		editView.fitHeightProperty().bind(editView.fitWidthProperty());
		EcranAccueil.addHoverScale(editView, 1.15, 200); 
		
		editView.setStyle(EDIT_DEFAULT_STYLE);
        
        editView.setOnMouseEntered(e -> {
            editView.setStyle(EDIT_HOVER_STYLE);
        });
        editView.setOnMouseExited(e -> {
            editView.setStyle(EDIT_DEFAULT_STYLE);
        });

		return editView;
		
	}
	
	/**
	 * Generates a VBox containing the user's current profile picture and edit controls.
	 * The layout differs slightly depending on whether it's for the main profile view or the image selection view.
	 * * @param quelPage Indicator of which page called this method (1 for main profile, 2 for image selection).
	 * @return A VBox containing the profile picture assembly.
	 */
	public VBox recupHBoxphotoDeProfil(int quelPage)
	{
		VBox aAjouter = new VBox(20);
		aAjouter.setAlignment(Pos.CENTER);
		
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
		
		// === Profile picture ===
	    StackPane photoContener = new StackPane();
	    photoContener.setPrefSize(80, 80);
	    photoContener.setMaxSize(80, 80);

		
		ImageView profileImageView = new ImageView(image);
	    profileImageView.setPreserveRatio(true);

	    // Bind image size
	    profileImageView.fitWidthProperty().bind(
	        utilisateur.widthProperty().multiply(150.0 / 1200.0)
	    );
	    profileImageView.fitHeightProperty().bind(profileImageView.fitWidthProperty());

	    // Bind container
	    photoContener.prefWidthProperty().bind(profileImageView.fitWidthProperty());
	    photoContener.prefHeightProperty().bind(profileImageView.fitHeightProperty());

	    // Circular clip
	    Circle clip = new Circle();
	    clip.radiusProperty().bind(profileImageView.fitWidthProperty().divide(2));
	    clip.centerXProperty().bind(profileImageView.fitWidthProperty().divide(2));
	    clip.centerYProperty().bind(profileImageView.fitHeightProperty().divide(2));
	    profileImageView.setClip(clip);

	    // === Circular border ===
	    Circle borderCircle = new Circle();
	    borderCircle.radiusProperty().bind(profileImageView.fitWidthProperty().divide(2));
	    borderCircle.setFill(Color.TRANSPARENT);
		
		Image fleche = new Image(getClass().getResourceAsStream("logos/flecheChangerImage.png"));
		ImageView flecheView = new ImageView(fleche);
		
		flecheView.fitWidthProperty().bind(utilisateur.widthProperty().multiply(20.0).divide(900));
		flecheView.fitHeightProperty().bind(flecheView.fitWidthProperty());
		if(quelPage==1)
		{
			flecheView.setVisible(false);
			flecheView.setManaged(false);
		}
		
		photoContener.setEffect(Historique.creerOmbre());
		photoContener.getChildren().addAll(profileImageView, borderCircle);
		
	    // Transparent border initially
	    borderCircle.setStroke(Color.web("#FFFFFF"));
	    borderCircle.setStrokeWidth(3);

	    // === Hover : blue effect ===
	    photoContener.setOnMouseEntered(e -> borderCircle.setStroke(Color.web("#000000")));
	    photoContener.setOnMouseExited(e -> borderCircle.setStroke(Color.web("#FFFFFF")));

	    
	    Image edit = new Image(getClass().getResourceAsStream("logos/Edit.png"));
	    ImageView editView = newEditView(edit);
		if(quelPage == 2) 
		{
			editView.setVisible(false);
		}
		editView.setOnMouseClicked(e -> {
            switcherBorderpane();
	    });
	    
		
		ImageView editViewFantome = newEditView(edit);
		editViewFantome.setVisible(false);
		
		HBox editViewContener = new HBox(editView);
		editViewContener.setAlignment(Pos.BOTTOM_LEFT);
		
		HBox pdpPlusEdit = new HBox(editViewFantome,photoContener,editViewContener);
		pdpPlusEdit.setAlignment(Pos.CENTER);
		
		
		
		aAjouter.getChildren().addAll(pdpPlusEdit,flecheView);
		
		return aAjouter;
		
	}
	
	
	/**
	 * Gets the main user scene.
	 * * @return The Scene object representing the user interface.
	 */
	public Scene getSceneUtilisateur()
	{
		return this.utilisateur;
	}

}