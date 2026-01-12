package block;

import javafx.beans.binding.Bindings;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class BlockEchange extends Block {

	private int idClient;
    private String nomClient;

    private int idCarteEchangee;
    private String nomCarteEchangee;

    private int idCarteRecu;
    private String nomCarteRecu;

    /**
     * Constructor for the BlockEchange class.
     * Initializes a block representing a card exchange, displaying details about the trader, the card exchanged, and the card received.
     * @param timestampString The timestamp of the exchange event.
     * @param idClient The ID of the client involved in the exchange.
     * @param nomClient The name of the client involved in the exchange.
     * @param idCarteEchangee The ID of the card sent/exchanged by the client.
     * @param nomCarteEchangee The name of the card sent/exchanged.
     * @param idCarteRecu The ID of the card received by the client.
     * @param nomCarteRecu The name of the card received.
     */
	public BlockEchange(String timestampString,int idClient, String nomClient,
			int idCarteEchangee,String nomCarteEchangee,int idCarteRecu,String nomCarteRecu) {
		
		super(timestampString);

		this.idClient = idClient;
        this.nomClient = nomClient;
        this.idCarteEchangee = idCarteEchangee;
        this.nomCarteEchangee = nomCarteEchangee;
        this.idCarteRecu = idCarteRecu;
        this.nomCarteRecu = nomCarteRecu;

		Label titre = new Label("Echange");
		Label infosJoueur = new Label("Id de l'échangeur : "+idClient
				+"\n Nom joueur : " + nomClient);
		Label infosCarte = new Label("- Carte Échangée : "+ idCarteEchangee
								+"\nNom carte : "+ nomCarteEchangee
								+"\n- Carte Reçue : "+ idCarteRecu
								+"\nNom carte : "+nomCarteRecu);
		Label labelDateEtHeure = new Label("Date : "+ dateEtHeure[0]
										+"\nHeure : "+ dateEtHeure[1]);
		
		contener.setStyle("-fx-background-radius: 10;-fx-background-color: #FFC684;");
		
		
		titre.fontProperty().bind(
			Bindings.createObjectBinding(
				() -> Font.font("Arial", FontWeight.BOLD, contener.getWidth() * 14 / 700),
				contener.widthProperty()
			)
		);
		infosJoueur.fontProperty().bind(
				Bindings.createObjectBinding(
					() -> Font.font("Arial", FontWeight.BOLD, contener.getWidth() * 11 / 700),
					contener.widthProperty()
				)
			);
		infosCarte.fontProperty().bind(
				Bindings.createObjectBinding(
					() -> Font.font("Arial", FontWeight.BOLD, contener.getWidth() * 11 / 700),
					contener.widthProperty()
				)
			);
		labelDateEtHeure.fontProperty().bind(
				Bindings.createObjectBinding(
						() -> Font.font("Arial", FontWeight.BOLD, contener.getWidth() * 11 / 700),
						contener.widthProperty()
					)
				);
		
		
		titre.setTextFill(Color.web("#36454F"));
		titre.setStyle("-fx-underline: true;");
		titre.setEffect(new DropShadow(3, 1, 1, Color.rgb(0, 0, 0, 0.2)));
		
		infosJoueur.setTextFill(Color.web("#36454F"));
		infosJoueur.setEffect(new DropShadow(3, 1, 1, Color.rgb(0, 0, 0, 0.2)));
		
		infosCarte.setTextFill(Color.web("#36454F"));
		infosCarte.setEffect(new DropShadow(3, 1, 1, Color.rgb(0, 0, 0, 0.2)));
		
		labelDateEtHeure.setTextFill(Color.web("#36454F"));
		labelDateEtHeure.setEffect(new DropShadow(3, 1, 1, Color.rgb(0, 0, 0, 0.2)));
		
		HBox.setHgrow(titre, Priority.ALWAYS);
		HBox.setHgrow(infosJoueur, Priority.ALWAYS);
		HBox.setHgrow(infosCarte, Priority.ALWAYS);
		HBox.setHgrow(labelDateEtHeure, Priority.ALWAYS);

		titre.setMaxWidth(Double.MAX_VALUE);
		infosJoueur.setMaxWidth(Double.MAX_VALUE);
		infosCarte.setMaxWidth(Double.MAX_VALUE);
		labelDateEtHeure.setMaxWidth(Double.MAX_VALUE);
		
		titre.setAlignment(Pos.CENTER);
		infosJoueur.setAlignment(Pos.CENTER);
		infosCarte.setAlignment(Pos.CENTER);
		labelDateEtHeure.setAlignment(Pos.CENTER);
		
		contener.getChildren().addAll(titre,infosJoueur,infosCarte,labelDateEtHeure);
	
	
	}

    /**
     * Retrieves the ID of the client involved in the exchange.
     * @return The integer ID of the client.
     */
	public int getIdClient() { return idClient; }
	
    /**
     * Retrieves the name of the client involved in the exchange.
     * @return The name of the client.
     */
    public String getNomClient() { return nomClient; }

    /**
     * Retrieves the ID of the card that was exchanged (given away).
     * @return The integer ID of the exchanged card.
     */
    public int getIdCarteEchangee() { return idCarteEchangee; }
    
    /**
     * Retrieves the name of the card that was exchanged (given away).
     * @return The name of the exchanged card.
     */
    public String getNomCarteEchangee() { return nomCarteEchangee; }

    /**
     * Retrieves the ID of the card that was received.
     * @return The integer ID of the received card.
     */
    public int getIdCarteRecu() { return idCarteRecu; }
    
    /**
     * Retrieves the name of the card that was received.
     * @return The name of the received card.
     */
    public String getNomCarteRecu() { return nomCarteRecu; }
	
}