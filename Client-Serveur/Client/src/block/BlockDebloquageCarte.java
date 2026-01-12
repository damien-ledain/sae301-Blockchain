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

public class BlockDebloquageCarte extends Block {
	private String nomCarte;
    private int idCarte;

    /**
     * Constructor for the BlockDebloquageCarte class.
     * Initializes a block representing the unlocking of a card, displaying details like card name, ID, and unlock time.
     * @param timestampString The timestamp of the unlock event.
     * @param nomCarte The name of the unlocked card.
     * @param idCarte The unique identifier of the unlocked card.
     */
	public BlockDebloquageCarte(String timestampString, String nomCarte,int idCarte) 
	{

		super(timestampString);
		this.nomCarte = nomCarte;
		this.idCarte = idCarte;
		contener.setStyle("-fx-background-radius: 10;-fx-background-color: #F2FF79;");
		
		
		Label titre = new Label("Carte débloquée");
		Label separateur = new Label("            ");
		Label infosCarte = new Label("Carte débloquée : "+ idCarte
									+"\nNom carte : "+ nomCarte);
		Label labelDateEtHeure = new Label("Date : "+ dateEtHeure[0]
										+"\nHeure : "+ dateEtHeure[1]);
		
		titre.fontProperty().bind(
			Bindings.createObjectBinding(
				() -> Font.font("Arial", FontWeight.BOLD, contener.getWidth() * 14 / 700),
				contener.widthProperty()
			)
		);
		separateur.fontProperty().bind(
				Bindings.createObjectBinding(
					() -> Font.font("Arial", FontWeight.BOLD, contener.getWidth() * 14 / 700),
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
		
		infosCarte.setTextFill(Color.web("#36454F"));
		infosCarte.setEffect(new DropShadow(3, 1, 1, Color.rgb(0, 0, 0, 0.2)));
		
		labelDateEtHeure.setTextFill(Color.web("#36454F"));
		labelDateEtHeure.setEffect(new DropShadow(3, 1, 1, Color.rgb(0, 0, 0, 0.2)));
		
		HBox.setHgrow(titre, Priority.ALWAYS);
		HBox.setHgrow(separateur, Priority.ALWAYS);
		HBox.setHgrow(infosCarte, Priority.ALWAYS);
		HBox.setHgrow(labelDateEtHeure, Priority.ALWAYS);

		titre.setMaxWidth(Double.MAX_VALUE);
		separateur.setMaxWidth(Double.MAX_VALUE);
		infosCarte.setMaxWidth(Double.MAX_VALUE);
		labelDateEtHeure.setMaxWidth(Double.MAX_VALUE);
		
		titre.setAlignment(Pos.CENTER);
		separateur.setAlignment(Pos.CENTER);
		infosCarte.setAlignment(Pos.CENTER);
		labelDateEtHeure.setAlignment(Pos.CENTER);
		
		contener.getChildren().addAll(titre,separateur,infosCarte,labelDateEtHeure);
	}

    /**
     * Retrieves the name of the unlocked card.
     * @return The name of the card as a String.
     */
	public String getNomCarte() { return nomCarte; }
	
    /**
     * Retrieves the unique identifier of the unlocked card.
     * @return The ID of the card.
     */
    public int getIdCarte() { return idCarte; }
}