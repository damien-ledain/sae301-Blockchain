public class Commande {
    public String commande;
    public String[] arguments;
    
    public Commande(){
        this.commande = "";
        this.arguments = new String[10];
        
        // Remplie de chaine de caractère vide
        for (int i = 0; i < arguments.length; i++) {
            arguments[i] = "";
        }
    }
}
