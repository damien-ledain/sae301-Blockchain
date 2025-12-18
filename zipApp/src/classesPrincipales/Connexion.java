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
import logic.RequetesBaseDeDonnees;
import logic.Serveur;

public class Connexion {
	private Scene connexion;
	private Client clientPrincipal;
	private Serveur serveur;
	
	public Connexion(Stage primaryStage,Client cp,Serveur s)
	{
		serveur =s;
		this.clientPrincipal = cp;
		
		BorderPane contener = new BorderPane();
		primaryStage.setTitle("K-CARTES - Connexion");
		
		connexion = new Scene(contener,primaryStage.getScene().getWidth(),primaryStage.getScene().getHeight());
    	connexion.getRoot().requestFocus();
		
		Label Titre = new Label("Bienvenue sur le jeu de K-CARTES !");
		
        // Titre - Police Impact Bold 30px
		Titre.styleProperty().bind(
			    connexion.widthProperty()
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

    	// rappel : new Insets(top, right, bottom, left) 

    	BorderPane.setAlignment(Titre, Pos.CENTER);
    	BorderPane.setMargin(Titre, new Insets(30, 0, 0, 0));
		VBox formulaire = creationFormulaire(primaryStage);
		
		contener.setBottom(formulaire);
		BorderPane.setAlignment(formulaire, Pos.CENTER);
		BorderPane.setMargin(formulaire, new Insets(0, 0, 1000, 0));
        
		
		logoPrincipalView.fitWidthProperty().bind(connexion.widthProperty().multiply(100.0).divide(900));
	    logoPrincipalView.fitHeightProperty().bind(logoPrincipalView.fitWidthProperty());
    	
	}
	
	public VBox creationFormulaire(Stage primaryStage) 
	{
        // Espacement VBox (20px) - Basé sur la largeur pour rester cohérent avec la taille du formulaire
		VBox formulaire = new VBox();
        formulaire.spacingProperty().bind(connexion.widthProperty().multiply(20.0).divide(900));
        
		formulaire.setMaxSize(500, 350);
		
        // Formulaire - Taille Max (500x350)
		formulaire.maxWidthProperty().bind(connexion.widthProperty().multiply(500.0).divide(900));
		formulaire.maxHeightProperty().bind(connexion.heightProperty().multiply(350.0).divide(640));
		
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
		
		
		
		Label seConnecter = new Label("Se connecter");
        // Label "Se connecter" - Police Arial Bold 20px
		seConnecter.styleProperty().bind(
            connexion.widthProperty()
                     .multiply(20.0).divide(900)
                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );
    	
        // Barre 1 (350px)
    	Line barre = new Line(0, 0, 350, 0); 
        barre.endXProperty().bind(connexion.widthProperty().multiply(350.0).divide(900));
    	
    	String fieldStyle = "-fx-background-radius: 15px;"
    			+ "-fx-border-radius: 15px;  "
    			+ "-fx-padding: 6 10 6 10;   "
    			+ "-fx-background-color: white;"
    			+ "-fx-border-color: #cccccc;"
    			+ "-fx-border-width: 1.5px;"
    			+ "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);";

    	TextField identifiant = new TextField();
        // Champ Identifiant (220px)
    	identifiant.prefWidthProperty().bind(connexion.widthProperty().multiply(220.0).divide(900));
    	identifiant.setPromptText("Identifiant");
    	identifiant.setStyle(fieldStyle);
    	
    	identifiant.setTextFormatter(new TextFormatter<String>(change -> 
        change.getControlNewText().length() <= 20 ? change : null));
    	Image identifiantImage = new Image(getClass().getResourceAsStream("logos/id.png"));
    	ImageView idImageView = new ImageView(identifiantImage);
        
    	
        idImageView.fitWidthProperty().bind(connexion.widthProperty().multiply(16.0).divide(900));
        idImageView.fitHeightProperty().bind(idImageView.fitWidthProperty()); // Image carrée
    	HBox champIdentifiant = new HBox(5, idImageView, identifiant);
        // Espacement HBox (5px)
        champIdentifiant.spacingProperty().bind(connexion.widthProperty().multiply(5.0).divide(900));
    	champIdentifiant.setAlignment(Pos.CENTER);
    	champIdentifiant.setFillHeight(false);
    	
    	PasswordField motDePasseCache = new PasswordField();
    	motDePasseCache.setPromptText("Mot de passe");
        // Champ Mot de passe caché (220px)
    	motDePasseCache.prefWidthProperty().bind(connexion.widthProperty().multiply(220.0).divide(900));
    	motDePasseCache.setStyle(fieldStyle);
    	motDePasseCache.setTextFormatter(new TextFormatter<String>(change ->
    	    change.getControlNewText().length() <= 20 ? change : null));

    	TextField motDePasseVisible = new TextField();
    	motDePasseVisible.setManaged(false); 
    	motDePasseVisible.setVisible(false);
        // Champ Mot de passe visible (220px)
    	motDePasseVisible.prefWidthProperty().bind(connexion.widthProperty().multiply(220.0).divide(900));
    	motDePasseVisible.setStyle(fieldStyle);
    	motDePasseVisible.setTextFormatter(new TextFormatter<String>(change ->
	    change.getControlNewText().length() <= 20 ? change : null));

    	Button oeil = new Button("👁");
        // Bouton Oeil - Police 12px (estimation pour l'icône)
        oeil.styleProperty().bind(
            connexion.widthProperty()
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
    	
    	Label erreurConnexion = new Label("Identifiant ou Mot de passe incorrect");
        // Label Erreur - Police 10pt (approx 13px) - Basé sur la largeur
        erreurConnexion.styleProperty().bind(
            connexion.widthProperty()
                     .multiply(13.0).divide(900)
                     .asString("-fx-text-fill: red; -fx-font-size: %.2fpx;")
        );
    	erreurConnexion.setVisible(false); 
    	erreurConnexion.setManaged(false);

    	Image cadenasImage = new Image(getClass().getResourceAsStream("logos/cadenas.png"));
    	ImageView cadenasImageView = new ImageView(cadenasImage);
        // Icône Cadenas (16x16)
        cadenasImageView.fitWidthProperty().bind(connexion.widthProperty().multiply(16.0).divide(900));
        cadenasImageView.fitHeightProperty().bind(cadenasImageView.fitWidthProperty());
    	
    	HBox champMdp = new HBox(5, cadenasImageView, motDePasseCache, motDePasseVisible, oeil);
        // Espacement HBox (5px)
        champMdp.spacingProperty().bind(connexion.widthProperty().multiply(5.0).divide(900));
    	champMdp.setAlignment(Pos.CENTER);
    	champMdp.setFillHeight(false);
    	

    	
        Button validation = new Button("Se connecter");
        // Bouton Valider - Police 13px (standard) + Largeur préférée 220px
        validation.prefWidthProperty().bind(connexion.widthProperty().multiply(220.0).divide(900));
        validation.styleProperty().bind(
            connexion.widthProperty()
                     .multiply(13.0).divide(900)
                     .asString("-fx-font-size: %.2fpx;")
        );


        validation.setOnAction(e -> {
        	
            String saisieId = identifiant.getText();
            String saisieMdp;
            if (motDePasseCache.isVisible()) {
                saisieMdp = motDePasseCache.getText();
            } else {
                saisieMdp = motDePasseVisible.getText(); 
            }
            
            String result = connexionButtonVerifierSiClientExiste(saisieId,saisieMdp);
            
            
            if (result.equals("Utilisateur introuvable")) { 
        	    erreurConnexion.setVisible(true);
        	    erreurConnexion.setManaged(true);
        	} else if (result.equals("OK")){
        	    erreurConnexion.setVisible(false);
        	    erreurConnexion.setManaged(false);
        	    EcranAccueil accueil = new EcranAccueil(primaryStage,this.clientPrincipal);
            	primaryStage.setScene(accueil.getSceneEcranAccueil());
        	}	
            
            });
    	
        // Barre 2 (300px)
    	Line barre2 = new Line(0, 0, 300, 0); 
        barre2.endXProperty().bind(connexion.widthProperty().multiply(300.0).divide(900));
    	
    	Label ou = new Label("ou");
        // Label "ou" - Police Arial Italic 13px
    	ou.styleProperty().bind(
            connexion.widthProperty()
                     .multiply(13.0).divide(900)
                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-style: italic; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );
    	
    	Button sInscrire = new Button("S'inscrire");
        // Bouton S'inscrire - Police 13px (standard)
    	sInscrire.styleProperty().bind(
            connexion.widthProperty()
                     .multiply(13.0).divide(900)
                     .asString("-fx-font-size: %.2fpx; -fx-background-color: transparent; -fx-text-fill: black; -fx-underline: true; -fx-cursor: hand;")
        );
    	
    	sInscrire.setOnAction(e -> {
        	
    		Inscription inscription = new Inscription(primaryStage,clientPrincipal,serveur);
            primaryStage.setScene(inscription.getSceneInscription());}
    	);
    	
    	formulaire.getChildren().addAll(seConnecter,barre,champIdentifiant,champMdp,validation,erreurConnexion,barre2,ou,sInscrire);
        // Translation HBox (16px)
    	champMdp.translateXProperty().bind(connexion.widthProperty().multiply(16.0).divide(900));
    	
    	return formulaire;
	}
	
	public String connexionButtonVerifierSiClientExiste(String saisieId, String saisieMdp)
	{
		serveur.recupererImages("images_cartes","images_personnalisees");
		this.clientPrincipal = serveur.connexionClient(saisieId,saisieMdp,false);

		if(clientPrincipal.getId()==0)
		{
			return "Utilisateur introuvable";
		}else
		{
			serveur.setClientPrincipal(clientPrincipal);
			return "OK";
		}

	}
	
	public Scene getSceneConnexion()
	{
		return this.connexion;
	}

}