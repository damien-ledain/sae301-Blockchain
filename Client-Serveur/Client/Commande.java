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

/* Description des commandes

IMAGE :
    arg0 = Id de l'image à envoyer
    arg1 = Chemin de l'image

RECUP IMAGE :
    arg0 = Chemin du dossier des images originales
    arg1 = Chemin du dossier des images personnalisées

CREER_CARTE :
    arg0 = Id de la carte à creer
    arg1 = Titre
    arg2 = Pv
    arg3 = Atq
    arg4 = Id de l'image
    arg5 = Chemin de l'image
    arg6 = Rareté
    arg7 = Description
*/