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

public class BlockCombat extends Block {
	private boolean gagnant;
    private int idClient;
    private String nomClient;
    private int idCarte;
    private String nomCarte;

	
	public BlockCombat(String timestampString,boolean g,int idClient, String nomClient,int idCarte,String nomCarte) {
			
		super(timestampString);
		this.gagnant = gagnant;
		this.idClient = idClient;
		this.nomClient = nomClient;
		this.idCarte = idCarte;
		this.nomCarte = nomCarte;
		
		gagnant = g;
			Label labelResCombat;
			Label infosJoueur = new Label("Id joueur combattu : "+idClient
					+"\n Nom joueur : " + nomClient);
			Label infosCarte;
			Label labelDateEtHeure = new Label("Date : "+ dateEtHeure[0]
											+"\nHeure : "+ dateEtHeure[1]);
			if(g)
			{
				labelResCombat = new Label("Combat Gagné !");
				infosCarte = new Label("Id Carte gagnée : "+idCarte
								+"\nNom carte: "+ nomCarte);
				contener.setStyle("-fx-background-radius: 10;-fx-background-color: #82F3A0;");
			}else
			{
				labelResCombat = new Label("Combat perdu...");
				infosCarte = new Label("Id Carte perdue : "+idCarte
						+"\nNom carte: "+ nomCarte);
				contener.setStyle("-fx-background-radius: 10;-fx-background-color: #FF8484;");	
			}
			
			labelResCombat.fontProperty().bind(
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
			
			
			labelResCombat.setTextFill(Color.web("#36454F"));
			labelResCombat.setStyle("-fx-underline: true;");
			labelResCombat.setEffect(new DropShadow(3, 1, 1, Color.rgb(0, 0, 0, 0.2)));
			
			infosJoueur.setTextFill(Color.web("#36454F"));
			infosJoueur.setEffect(new DropShadow(3, 1, 1, Color.rgb(0, 0, 0, 0.2)));
			
			infosCarte.setTextFill(Color.web("#36454F"));
			infosCarte.setEffect(new DropShadow(3, 1, 1, Color.rgb(0, 0, 0, 0.2)));
			
			labelDateEtHeure.setTextFill(Color.web("#36454F"));
			labelDateEtHeure.setEffect(new DropShadow(3, 1, 1, Color.rgb(0, 0, 0, 0.2)));
			
			HBox.setHgrow(labelResCombat, Priority.ALWAYS);
			HBox.setHgrow(infosJoueur, Priority.ALWAYS);
			HBox.setHgrow(infosCarte, Priority.ALWAYS);
			HBox.setHgrow(labelDateEtHeure, Priority.ALWAYS);

			labelResCombat.setMaxWidth(Double.MAX_VALUE);
			infosJoueur.setMaxWidth(Double.MAX_VALUE);
			infosCarte.setMaxWidth(Double.MAX_VALUE);
			labelDateEtHeure.setMaxWidth(Double.MAX_VALUE);
			
			labelResCombat.setAlignment(Pos.CENTER);
			infosJoueur.setAlignment(Pos.CENTER);
			infosCarte.setAlignment(Pos.CENTER);
			labelDateEtHeure.setAlignment(Pos.CENTER);
			
			contener.getChildren().addAll(labelResCombat,infosJoueur,infosCarte,labelDateEtHeure);
		
	}

	public boolean getGagnant() { return gagnant; }
	public int getIdClient() { return idClient; }
	public String getNomClient() { return nomClient; }
	public int getIdCarte() { return idCarte; }
	public String getNomCarte() { return nomCarte; }
}
