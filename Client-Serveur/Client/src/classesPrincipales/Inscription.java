package classesPrincipales;


import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Line;
import javafx.stage.Stage;
import logic.Client;
import logic.Serveur;

public class Inscription {
	private Scene inscription;
	private Client clientPrincipal;
	private Serveur serveur;
	
	/**
	 * Constructor for the Inscription (Registration) class.
	 * Initializes the registration scene, sets up the main layout, title, logo, 
	 * and embeds the registration form.
	 * * @param primaryStage The primary stage of the application.
	 * @param cp The main client object.
	 * @param s The server instance to handle registration requests.
	 */
	public Inscription(Stage primaryStage,Client cp,Serveur s)
	{
		serveur = s;
		this.clientPrincipal = cp;
		primaryStage.setTitle("K-CARTES - Inscription");
		
		BorderPane contener = new BorderPane();
		
		inscription = new Scene(contener,primaryStage.getScene().getWidth(),primaryStage.getScene().getHeight());
    	inscription.getRoot().requestFocus();
		
		Label Titre = new Label("Bienvenue sur le jeu de K-CARTES !");
		Titre.styleProperty().bind(
			    inscription.widthProperty()
			             .multiply(30.0).divide(900)
			             .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Impact'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
			);
		contener.setTop(Titre);
		contener.setStyle("""
			    -fx-background-color: linear-gradient(to bottom, #A8E6CF 0%, #A8E6CF 60%, #FFFFFF 65%, #FFFFFF 100%);
			""");
		
		
		Image logoPrincipal = new Image(getClass().getResourceAsStream("logos/bleu.png"));
    	ImageView logoPrincipalView = new ImageView(logoPrincipal);
    	contener.setLeft(logoPrincipalView);
    	
    	BorderPane.setAlignment(logoPrincipalView, Pos.TOP_CENTER);
    	BorderPane.setMargin(logoPrincipalView, new Insets(0, 0, 0, 40));

    	BorderPane.setAlignment(Titre, Pos.CENTER);
    	BorderPane.setMargin(Titre, new Insets(30, 0, 0, 0));
		VBox formulaire = creerFormulaire(primaryStage);
		
		contener.setBottom(formulaire);
		BorderPane.setAlignment(formulaire, Pos.CENTER);
		BorderPane.setMargin(formulaire, new Insets(0, 0, 1000, 0));
        
		
		logoPrincipalView.fitWidthProperty().bind(inscription.widthProperty().multiply(100.0).divide(900));
	    logoPrincipalView.fitHeightProperty().bind(logoPrincipalView.fitWidthProperty());
		
	}
	
	/**
	 * Creates the registration form interface.
	 * This method builds the VBox containing input fields for username, ID, and password, 
	 * handles password visibility toggling, and processes the registration logic upon validation.
	 * * @param primaryStage The stage used to transition to the next scene (Home or Login).
	 * @return A VBox containing the complete registration form elements.
	 */
	public VBox creerFormulaire(Stage primaryStage)
	{
		
		VBox formulaire = new VBox();
        formulaire.spacingProperty().bind(inscription.widthProperty().multiply(20.0).divide(900));
        
		formulaire.setMaxSize(500, 350);
		
		formulaire.maxWidthProperty().bind(inscription.widthProperty().multiply(500.0).divide(900));
		formulaire.maxHeightProperty().bind(inscription.heightProperty().multiply(350.0).divide(640));
		
		formulaire.setAlignment(Pos.CENTER);
		formulaire.setStyle("""
			    -fx-background-color: rgba(255,255,255,0.9);   
			    -fx-border-color: #A8E6CF;          
			    -fx-border-width: 1.5px;  
			    -fx-border-radius: 15px;  
			    -fx-background-radius: 15px;  
			    -fx-padding: 25px;    
			    -fx-effect: dropshadow(gaussian, rgba(168,230,207,1.0), 15, 0.0, 0, 15);
			""");
		
		
		
		Label sInscrire = new Label("S'inscrire");
		sInscrire.styleProperty().bind(
            inscription.widthProperty()
                     .multiply(20.0).divide(900)
                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );
    	
    	Line barre = new Line(0, 0, 350, 0); 
        barre.endXProperty().bind(inscription.widthProperty().multiply(350.0).divide(900));
    	
    	String fieldStyle = "-fx-background-radius: 15px;"
    			+ "-fx-border-radius: 15px;  "
    			+ "-fx-padding: 6 10 6 10;   "
    			+ "-fx-background-color: white;"
    			+ "-fx-border-color: #cccccc;"
    			+ "-fx-border-width: 1.5px;"
    			+ "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);";

    	TextField nomUtilisateur = new TextField();

    	nomUtilisateur.prefWidthProperty().bind(inscription.widthProperty().multiply(220.0).divide(900));
    	nomUtilisateur.setPromptText("Nom d'utilisateur");
    	nomUtilisateur.setStyle(fieldStyle);
    	nomUtilisateur.setTextFormatter(new TextFormatter<String>(change -> 
        change.getControlNewText().length() <= 10 ? change : null));
    	Image iutilisateurImage = new Image(getClass().getResourceAsStream("logos/utilisateur.png"));
    	ImageView utiImageView = new ImageView(iutilisateurImage);

        utiImageView.fitWidthProperty().bind(inscription.widthProperty().multiply(16.0).divide(900));
        utiImageView.fitHeightProperty().bind(utiImageView.fitWidthProperty());
    	HBox champUtilisateur = new HBox(5, utiImageView, nomUtilisateur);

        champUtilisateur.spacingProperty().bind(inscription.widthProperty().multiply(5.0).divide(900));
    	champUtilisateur.setAlignment(Pos.CENTER);
    	champUtilisateur.setFillHeight(false);
    	
    	
    	TextField identifiant = new TextField();

    	identifiant.prefWidthProperty().bind(inscription.widthProperty().multiply(220.0).divide(900));
    	identifiant.setPromptText("Identifiant");
    	identifiant.setStyle(fieldStyle);
    	identifiant.setTextFormatter(new TextFormatter<String>(change -> 
        change.getControlNewText().length() <= 20 ? change : null));
    	Image identifiantImage = new Image(getClass().getResourceAsStream("logos/id.png"));
    	ImageView idImageView = new ImageView(identifiantImage);

        idImageView.fitWidthProperty().bind(inscription.widthProperty().multiply(16.0).divide(900));
        idImageView.fitHeightProperty().bind(idImageView.fitWidthProperty());
    	HBox champIdentifiant = new HBox(5, idImageView, identifiant);

        champIdentifiant.spacingProperty().bind(inscription.widthProperty().multiply(5.0).divide(900));
    	champIdentifiant.setAlignment(Pos.CENTER);
    	champIdentifiant.setFillHeight(false);
    	
    	
    	
    	PasswordField motDePasseCache = new PasswordField();
    	motDePasseCache.setPromptText("Mot de passe");
 
    	motDePasseCache.prefWidthProperty().bind(inscription.widthProperty().multiply(220.0).divide(900));
    	motDePasseCache.setStyle(fieldStyle);
    	motDePasseCache.setTextFormatter(new TextFormatter<String>(change ->
    	    change.getControlNewText().length() <= 20 ? change : null));

    	TextField motDePasseVisible = new TextField();
    	motDePasseVisible.setManaged(false); 
    	motDePasseVisible.setVisible(false);

    	motDePasseVisible.prefWidthProperty().bind(inscription.widthProperty().multiply(220.0).divide(900));
    	motDePasseVisible.setStyle(fieldStyle);
    	motDePasseVisible.setTextFormatter(new TextFormatter<String>(change ->
	    change.getControlNewText().length() <= 20 ? change : null));

    	Button oeil = new Button("👁");
    
        oeil.styleProperty().bind(
            inscription.widthProperty()
                     .multiply(12.0).divide(900)
                     .asString("-fx-font-size: %.2fpx;")
        );
    	oeil.setOnAction(e -> {
    	    if (motDePasseCache.isVisible()) {
    	    	motDePasseVisible.setText(motDePasseCache.getText());
    	        motDePasseCache.setVisible(false);
    	        motDePasseCache.setManaged(false);
    	        motDePasseVisible.setVisible(true);
    	        motDePasseVisible.setManaged(true);
    	    } else {
    	    	motDePasseCache.setText(motDePasseVisible.getText());
    	    	motDePasseVisible.setVisible(false);
    	    	motDePasseVisible.setManaged(false);
    	        motDePasseCache.setVisible(true);
    	        motDePasseCache.setManaged(true);
    	    }
    	});

    	Image cadenasImage = new Image(getClass().getResourceAsStream("logos/cadenas.png"));
    	ImageView cadenasImageView = new ImageView(cadenasImage);
 
        cadenasImageView.fitWidthProperty().bind(inscription.widthProperty().multiply(16.0).divide(900));
        cadenasImageView.fitHeightProperty().bind(cadenasImageView.fitWidthProperty());
    	
    	HBox champMdp = new HBox(5, cadenasImageView, motDePasseCache, motDePasseVisible, oeil);

        champMdp.spacingProperty().bind(inscription.widthProperty().multiply(5.0).divide(900));
    	champMdp.setAlignment(Pos.CENTER);
    	champMdp.setFillHeight(false);
    	

    	
        Button validation = new Button("Valider l'inscription");

        validation.prefWidthProperty().bind(inscription.widthProperty().multiply(220.0).divide(900));
        validation.styleProperty().bind(
            inscription.widthProperty()
                     .multiply(13.0).divide(900)
                     .asString("-fx-font-size: %.2fpx;")
        );
        
        Label erreurConnexion = new Label("Veuillez remplir tout les champs.");
  
    	erreurConnexion.styleProperty().bind(
            inscription.widthProperty()
                     .multiply(13.0).divide(900)
                     .asString("-fx-text-fill: red; -fx-font-size: %.2fpx;")
        );
    	erreurConnexion.setVisible(false); 
    	erreurConnexion.setManaged(false);


        validation.setOnAction(e -> {
        	
        	String saisieUti = nomUtilisateur.getText();
            String saisieId = identifiant.getText();
            String saisieMdp;
            if (motDePasseCache.isVisible()) {
                saisieMdp = motDePasseCache.getText(); 
            } else {
                saisieMdp = motDePasseVisible.getText(); 
            }

            if(saisieUti.isEmpty()||saisieId.isEmpty()||saisieMdp.isEmpty())
            {
				erreurConnexion.setText("Veuillez remplir tout les champs.");
	            erreurConnexion.setVisible(true); 
	        	erreurConnexion.setManaged(true);
            }else
            {
				int res = serveur.inscriptionClient(saisieUti,saisieId,saisieMdp);
				if(res==-1)
				{
					erreurConnexion.setText("Erreur lors de la connexion");
					erreurConnexion.setVisible(true); 
	        		erreurConnexion.setManaged(true);
				}else if(res ==-2)
				{
					erreurConnexion.setText("Identifiant déjà utilisé, veuillez le modifier");
					erreurConnexion.setVisible(true); 
	        		erreurConnexion.setManaged(true);
				}else if(res==0)
				{
					erreurConnexion.setVisible(false); 
					erreurConnexion.setManaged(false);

					serveur.recupererImages("images_cartes","images_personnalisees");

					this.clientPrincipal = serveur.connexionClient(saisieId,saisieMdp,true);
					serveur.setClientPrincipal(clientPrincipal);
					
					EcranAccueil accueil = new EcranAccueil(primaryStage,this.clientPrincipal);
					primaryStage.setScene(accueil.getSceneEcranAccueil());
				}
            }
            
        });
    	
 
    	Line barre2 = new Line(0, 0, 300, 0); 
        barre2.endXProperty().bind(inscription.widthProperty().multiply(300.0).divide(900));
    	
    	Label ou = new Label("ou");
    
    	ou.styleProperty().bind(
            inscription.widthProperty()
                     .multiply(13.0).divide(900)
                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-style: italic; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );
    	
    	Button seConnecter = new Button("Se connecter");

    	seConnecter.styleProperty().bind(
            inscription.widthProperty()
                     .multiply(13.0).divide(900)
                     .asString("-fx-font-size: %.2fpx; -fx-background-color: transparent; -fx-text-fill: #36454F; -fx-underline: true; -fx-cursor: hand;")
        );
    	
    	seConnecter.setOnAction(e -> {
        	
    		Connexion connexion = new Connexion(primaryStage,this.clientPrincipal,serveur);
            primaryStage.setScene(connexion.getSceneConnexion());}
    	);
    	
    	formulaire.getChildren().addAll(sInscrire,barre,champUtilisateur,champIdentifiant,champMdp,validation,erreurConnexion,barre2,ou,seConnecter);

    	champMdp.translateXProperty().bind(inscription.widthProperty().multiply(16.0).divide(900));
    	
    	return formulaire;
	}
	
	
	/**
	 * Gets the registration scene.
	 * * @return The Scene object representing the registration screen.
	 */
	public Scene getSceneInscription()
	{
		return this.inscription;
	}

}