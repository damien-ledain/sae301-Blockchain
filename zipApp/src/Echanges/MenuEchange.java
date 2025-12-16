package Echanges;


import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import logic.Client;
import logic.RequetesBaseDeDonnees;
import sae301_Groupe_k.EcranAccueil;
import sae301_Groupe_k.Historique;
import view.BottomNavBarre;
import java.util.ArrayList;


public class MenuEchange {
	private Scene menuEchange;
	private Client clientPrincipal;
	private Stage primaryStage;
	private BorderPane contener;
	
	private boolean echangeVraiJoueur;
	
	final String BUTTON_STYLE ="-fx-background-color: #D4F7E6; -fx-background-radius: 10; -fx-padding: 10 10; "
            + "-fx-font-size: 16px; -fx-text-fill: #37966F;";
    final String HOVER_STYLE = "-fx-background-color: #C1E2D3;";
    
    IntegerProperty etatCenter = new SimpleIntegerProperty();
	
	public MenuEchange(Stage pm,Client cp, int siNotificationOuPas)
	{
		etatCenter.set(siNotificationOuPas);
		clientPrincipal = cp;
		primaryStage = pm;
		primaryStage.setTitle("K-CARTES - Menu des échanges");
		contener = new BorderPane();
		menuEchange = new Scene(contener,primaryStage.getScene().getWidth(),primaryStage.getScene().getHeight());

		contener.setStyle("""
			    -fx-background-color: linear-gradient(to right, #D4F7E6 0%, #FFFFFF 10%, #FFFFFF 90%, #D4F7E6 100%);
			""");
		
		BottomNavBarre bottom = new BottomNavBarre(menuEchange, primaryStage, clientPrincipal,3);
		contener.setBottom(bottom.getBottomNavBarre());
		
		echangeVraiJoueur = true;
		
		if(siNotificationOuPas==0)
		{
			contener.setCenter(boutonsEchange()); // Si "siNotificationOuPas" = 0 
		}else if(siNotificationOuPas==1)
		{
			contener.setCenter(choisirUnJoueurPourEchanger()); // Si "siNotificationOuPas" = 1
			notificationsEnCours();
		}
		
		// --- listener sur la propriété etatCenter ---
		etatCenter.addListener((observable, oldValue, newValue) -> {
		    contener.setCenter(null); // clear le center

		    if (newValue.intValue() == 0) {
		        contener.setCenter(boutonsEchange());
		    } 
		    else if (newValue.intValue() == 1) {
		        contener.setCenter(choisirUnJoueurPourEchanger());
		        notificationsEnCours();
		    }
		});
	 
	    contener.setTop(creerBanderole("Echanges !",menuEchange));

	}
	
	
	public static VBox creerBanderole(String nomTitre,Scene s)
	{
		VBox titreDeOuf = new VBox();
	    titreDeOuf.setMinHeight(300);
	    BorderPane.setMargin(titreDeOuf, new Insets(40, 0, 0, 0));
	    
	    
	    HBox titreDeOufHaut = new HBox();
	    titreDeOufHaut.setMinHeight(100);
	    titreDeOufHaut.setMaxHeight(100);
	    
	    titreDeOufHaut.minHeightProperty().bind(s.heightProperty().multiply(100).divide(900));
	    titreDeOufHaut.maxHeightProperty().bind(s.heightProperty().multiply(100).divide(900));
	    
	    titreDeOufHaut.setStyle("""
	    	    -fx-background-color: #1EF993;
	    	    -fx-border-color: black transparent black transparent;
	    	    -fx-border-width: 1 0 0 0;
	    	""");
	    
	    // Ombre du haut (plus légère, plus douce)
	    DropShadow shadowTitreHaut = new DropShadow();
	    shadowTitreHaut.setRadius(20);
	    shadowTitreHaut.setSpread(0.05);
	    shadowTitreHaut.setOffsetX(0);
	    shadowTitreHaut.setOffsetY(-8); // vers le haut
	    shadowTitreHaut.setColor(Color.rgb(0, 0, 0, 0.25));
	    titreDeOufHaut.setEffect(shadowTitreHaut);
	    
	    
	    HBox titreDeOufMilieu = new HBox();
	    titreDeOufMilieu.setAlignment(Pos.CENTER);
	    titreDeOufMilieu.setMinHeight(100);
	    titreDeOufMilieu.setMaxHeight(100);
	    
	    titreDeOufMilieu.minHeightProperty().bind(s.heightProperty().multiply(100).divide(900));
	    titreDeOufMilieu.maxHeightProperty().bind(s.heightProperty().multiply(100).divide(900));
	    
	    titreDeOufMilieu.setStyle("""
	    	    -fx-background-color: #AEFFDA;
	    	    -fx-border-color: black transparent black transparent;
	    	    -fx-border-width: 1 0 1 0;
	    	""");

	 // Ombre du bas (classique, effet de relief)
	    DropShadow shadowBas = new DropShadow();
	    shadowBas.setRadius(25);
	    shadowBas.setSpread(0.1);
	    shadowBas.setOffsetX(0);
	    shadowBas.setOffsetY(8);
	    shadowBas.setColor(Color.rgb(0, 0, 0, 0.4));

	    // Ombre du haut (plus légère, plus douce)
	    DropShadow shadowHaut = new DropShadow();
	    shadowHaut.setRadius(20);
	    shadowHaut.setSpread(0.05);
	    shadowHaut.setOffsetX(0);
	    shadowHaut.setOffsetY(-8); // vers le haut
	    shadowHaut.setColor(Color.rgb(0, 0, 0, 0.25));

	    // On combine les deux : le haut s'applique "au-dessus" du bas
	    shadowHaut.setInput(shadowBas);

	    // Application de l’effet combiné
	    titreDeOufMilieu.setEffect(shadowHaut);

	    Label labelTitre = new Label(nomTitre);
	    labelTitre.styleProperty().bind(
	        s.heightProperty()
	                 .multiply(40.0).divide(900)
	                 .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F;"
	                 		+ " -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);"));
	    titreDeOufMilieu.getChildren().addAll(labelTitre);
	    
	    
	    
	    HBox titreDeOufBas = new HBox();
	    titreDeOufBas.setMinHeight(100);
	    titreDeOufBas.setMaxHeight(100);
	    
	    titreDeOufBas.minHeightProperty().bind(s.heightProperty().multiply(100).divide(900));
	    titreDeOufBas.maxHeightProperty().bind(s.heightProperty().multiply(100).divide(900));
	    
	    titreDeOufBas.setStyle("""
	    	    -fx-background-color: #1EF993;
	    	    -fx-border-color: black transparent black transparent;
	    	    -fx-border-width: 0 0 1 0;
	    	""");

	    // Ajout d'une ombre portée
	    DropShadow shadow = new DropShadow();
	    shadow.setRadius(25);
	    shadow.setSpread(0.1);
	    shadow.setOffsetX(0);
	    shadow.setOffsetY(8);
	    shadow.setColor(Color.rgb(0, 0, 0, 0.4));
	    titreDeOufBas.setEffect(shadow);
	    
	    titreDeOufHaut.setViewOrder(0.0);
	    titreDeOufBas.setViewOrder(0.0);
	    titreDeOufMilieu.setViewOrder(-1.0);
	    
	    
	    titreDeOuf.getChildren().addAll(titreDeOufHaut,titreDeOufMilieu,titreDeOufBas);
	    
	    
	    return titreDeOuf;
	}

	
	public VBox boutonsEchange()
	{
		Button echangeAvecUnJoueur = new Button("Échanger avec un joueur");
		echangeAvecUnJoueur.setStyle(BUTTON_STYLE);

		echangeAvecUnJoueur.prefWidthProperty().bind(
	    		menuEchange.widthProperty().multiply(240.0 / 1200.0)
	    );
		echangeAvecUnJoueur.prefHeightProperty().bind(
	    		menuEchange.heightProperty().multiply(40.0 / 900.0)
	    );
		echangeAvecUnJoueur.hoverProperty().addListener((obs, oldVal, newVal) -> {
	        if (newVal)
	        	echangeAvecUnJoueur.setStyle(BUTTON_STYLE + HOVER_STYLE);
	        else
	        	echangeAvecUnJoueur.setStyle(BUTTON_STYLE);
	    });

		echangeAvecUnJoueur.setOnAction(e -> {
			echangeVraiJoueur = true;
	    		etatCenter.set(1);
	    });
		echangeAvecUnJoueur.setEffect(Historique.creerOmbre()); 
	    
	    
	    

	    Button echangerAvecUnBot = new Button("Échanger avec un bot");
	    echangerAvecUnBot.setStyle(BUTTON_STYLE);

	    echangerAvecUnBot.prefWidthProperty().bind(
	    		menuEchange.widthProperty().multiply(240.0 / 1200.0)
	    );
	    echangerAvecUnBot.prefHeightProperty().bind(
	    		menuEchange.heightProperty().multiply(40.0 / 900.0)
	    );

	    echangerAvecUnBot.hoverProperty().addListener((obs, oldVal, newVal) -> {
	        if (newVal)
	        	echangerAvecUnBot.setStyle(BUTTON_STYLE + HOVER_STYLE);
	        else
	        	echangerAvecUnBot.setStyle(BUTTON_STYLE);
	    });
	    echangerAvecUnBot.setOnAction(e -> {
    			echangeVraiJoueur = false;
		    	etatCenter.set(1);
	    });
	    echangerAvecUnBot.setEffect(Historique.creerOmbre()); 
	    
	    VBox echangerCombattre = new VBox(20,echangeAvecUnJoueur,echangerAvecUnBot);
	    echangerCombattre.setAlignment(Pos.CENTER);
	    
	    return echangerCombattre;
	}
	
	
	
	
	public HBox choisirUnJoueurPourEchanger()
	{
		HBox flecheScrollPaneEtInfoCourantes = new HBox(50);
		flecheScrollPaneEtInfoCourantes.setAlignment(Pos.TOP_CENTER);
		
		ScrollPane actionsEnCours = new ScrollPane();
		
		HBox revenirFleche = new HBox();
	    
	    Image fleche = new Image(getClass().getResourceAsStream("logos/revenirFleche.png"));
	    	ImageView flecheView = new ImageView(fleche);
	    	flecheView.setPickOnBounds(true);
	    	
	    	flecheView.fitWidthProperty().bind(menuEchange.widthProperty().multiply(60.0).divide(900));
	    	flecheView.fitHeightProperty().bind(flecheView.fitWidthProperty());
	    	EcranAccueil.addHoverScale(flecheView, 1.15, 200);
	
	    	revenirFleche.getChildren().add(flecheView);
	    	
	    	revenirFleche.setOnMouseClicked(event -> {
	    			etatCenter.set(0);
	        });
	    	
	    	ObservableList<Client> listeClients = FXCollections.observableArrayList();
			ArrayList<Client> tmpArray;
	    	if(echangeVraiJoueur)
	    	{
	    		tmpArray = clientPrincipal.getServeur().getActiveClient(clientPrincipal.getId());
	    	}else
	    	{
	    		tmpArray = clientPrincipal.getServeur().getFreeBot();
	    	}

			for(Client cTmp : tmpArray)
			{
				listeClients.add(cTmp);
			}
	    	
	    	
	    	VBox container = new VBox(10); // 10 px de spacing entre les lignes
	    	container.setStyle("-fx-background-color: #D4F7E6;");
        container.setPadding(new Insets(10));
        
        // Pour chaque client connecté, créer une ligne
        for (Client client : listeClients) {
            HBox ligne = new HBox(20); // 20 px d'espacement entre nom et boutons
            ligne.setAlignment(Pos.CENTER_LEFT);

            // Nom du client
            Label nomClient = new Label(client.getNomUtilisateur());
            nomClient.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
            nomClient.setMinWidth(150);

            Button proposerEchange = new Button("Proposer un Échange");
            proposerEchange.setOnAction(e -> {
            			clientPrincipal.lancerPropositionEchange(primaryStage, client);
            });
            proposerEchange.setStyle(BUTTON_STYLE+"-fx-background-color: #D2FFEB;");
            proposerEchange.setEffect(Historique.creerOmbre());
            proposerEchange.hoverProperty().addListener((obs, oldVal, newVal) -> {
    	        if (newVal)
    	        	proposerEchange.setStyle(BUTTON_STYLE +"-fx-background-color: #AAC3B7;");
    	        else
    	        	proposerEchange.setStyle(BUTTON_STYLE+"-fx-background-color: #D2FFEB;");
    	    });
            
            
        
            ligne.getChildren().addAll(nomClient, proposerEchange);
            container.getChildren().add(ligne);
        }

        // ScrollPane qui contient le VBox
        ScrollPane scrollPane = new ScrollPane(container);
        scrollPane.setFitToWidth(true); // le VBox prend toute la largeur
        scrollPane.setFitToHeight(true);
        scrollPane.setPannable(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle(BUTTON_STYLE);
        scrollPane.setEffect(Historique.creerOmbre()); 
        scrollPane.maxHeightProperty().bind(menuEchange.heightProperty().multiply(300).divide(900));
        scrollPane.minWidthProperty().bind(menuEchange.widthProperty().multiply(300).divide(900));
        scrollPane.maxWidthProperty().bind(menuEchange.widthProperty().multiply(300).divide(900));
    
	    	flecheScrollPaneEtInfoCourantes.getChildren().addAll(revenirFleche,scrollPane,actionsEnCours);
	    
	    	
	    	return flecheScrollPaneEtInfoCourantes;
	}
	
	
	public void notificationsEnCours()
	{
	    VBox zoneDeTexte = new VBox(10);
	    zoneDeTexte.maxHeightProperty().bind(menuEchange.heightProperty().multiply(300).divide(900));
	    zoneDeTexte.setEffect(Historique.creerOmbre()); 
	    zoneDeTexte.setStyle(BUTTON_STYLE + "-fx-background-radius: 0;");
	    zoneDeTexte.setPrefWidth(300);
	    zoneDeTexte.setPadding(new Insets(10));

	    // ScrollPane
	    ScrollPane scrollPane = new ScrollPane(zoneDeTexte);
	    scrollPane.setFitToWidth(true);
	    scrollPane.setFitToHeight(true);
	    scrollPane.setPannable(true);
	    scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
	    scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
	    scrollPane.setStyle(BUTTON_STYLE );
	    scrollPane.setEffect(Historique.creerOmbre()); 
	    scrollPane.maxHeightProperty().bind(menuEchange.heightProperty().multiply(300).divide(900));

	    HBox centre = (HBox) contener.getCenter();
	    centre.getChildren().set(2, scrollPane);
	    
	    if(!echangeVraiJoueur)
	    {
	    		zoneDeTexte.setVisible(false);
	    		scrollPane.setVisible(false);
	    }

	    for (int k = 0; k < clientPrincipal.getPropositionEchange().size(); k++)
	    {
	    	final int index =k;
	        String nom = clientPrincipal.getPropositionEchange().get(k).getClientDemandeur().getNomUtilisateur();

	        // VBox pour 1 notification
	        VBox boxNotif = new VBox(5);
	        boxNotif.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 10;");
	        boxNotif.setPadding(new Insets(10));
	        boxNotif.setEffect(Historique.creerOmbre());

	        // Label du nom de l'utilisateur
	        Label nomLabel = new Label(nom + " veut échanger !");
	        nomLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

	        // Bouton refuser (rouge)
	        Button btnConsulter = new Button("   Consulter   ");
	        String styleConsulter = "-fx-background-color: #FFB552;" +
		            "-fx-text-fill: white;" +
		            "-fx-font-weight: bold;" +
		            "-fx-background-radius: 8;";
	        btnConsulter.setStyle(styleConsulter);
	        btnConsulter.hoverProperty().addListener((obs, oldVal, newVal) -> {
    	        if (newVal)
    	        	btnConsulter.setStyle(styleConsulter +"-fx-background-color: #D79846;-fx-text-fill: #D1D1D1;");
    	        else
    	        	btnConsulter.setStyle(styleConsulter);
    	    });
	        btnConsulter.setEffect(Historique.creerOmbre());

	        // HBox pour les boutons
	        HBox boutons = new HBox(10, btnConsulter);
	        boutons.setAlignment(Pos.CENTER_RIGHT);

	        boxNotif.getChildren().addAll(nomLabel, boutons);

	        zoneDeTexte.getChildren().add(boxNotif);
	        
	        btnConsulter.setOnAction(e -> {
	        		boolean verifierSiClient2EstToujoursEnAttente = true;
	        		//TODO demander au serveur
	        	
	        		if(!verifierSiClient2EstToujoursEnAttente)
	        		{
		        		Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
			        alert.setTitle("L'échange a éxpiré");
			        alert.setHeaderText("Le joueur a annulé sa proposition d'échange");
			
			        ButtonType boutonCompris = new ButtonType("     Compris    ", ButtonBar.ButtonData.CANCEL_CLOSE);
			
			        alert.getButtonTypes().setAll(boutonCompris);
			
			        DialogPane dialogPane = alert.getDialogPane();
			        dialogPane.applyCss();
			
			        ButtonBar buttonBar = (ButtonBar) dialogPane.lookup(".button-bar");
			        if (buttonBar != null) {
			            buttonBar.setButtonOrder(ButtonBar.BUTTON_ORDER_NONE); 
			            buttonBar.setStyle("-fx-alignment: center;"); 
			        }
			        alert.showAndWait().ifPresent(reponse -> {
			            if (reponse == boutonCompris) {
			            	clientPrincipal.supprimerDansListeEchange(clientPrincipal.getPropositionEchange().get(index).getClientDemandeur().getId());
			            	notificationsEnCours();
			            	
			            }
			        });
	        		}else
	        		{
	        			clientPrincipal.consulterEchange(primaryStage,clientPrincipal,clientPrincipal.getPropositionEchange().get(index));
	        			clientPrincipal.getPropositionEchange().remove(index);
	        		}
	        });
	    }
	}
	
	
	public Scene getSceneMenuEchange()
	{
		return this.menuEchange;
	}

}










