public class App {
    public static void main(String[] args) {
        Client client = new Client();
        
        client.seConnecter(false);
        
        for(int kk = 0; kk <= 3; kk++){
            System.out.println("100");
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        
        if(client.connected == true){
            System.out.println("Déconnexion par le programme principal");
            client.seDeconnecter();
        }
    }
}
