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
		Label infosJoueur = new Label("Id joueur combattu : "+idClient
				+"\n Nom joueur : " + nomClient);
		Label infosCarte = new Label("- Carte Échangée : "+ idCarteEchangee
								+"\nNom carte : "+ nomCarteEchangee
								+"\n- Carte Reçu : "+ idCarteRecu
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

	public int getIdClient() { return idClient; }
    public String getNomClient() { return nomClient; }

    public int getIdCarteEchangee() { return idCarteEchangee; }
    public String getNomCarteEchangee() { return nomCarteEchangee; }

    public int getIdCarteRecu() { return idCarteRecu; }
    public String getNomCarteRecu() { return nomCarteRecu; }
	
}
