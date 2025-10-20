public class App {
    public static void main(String[] args) {
        Client client = new Client();
        
        System.out.println("Début");
        
        client.seConnecter(false);
        
        System.out.println("Fin");
        
        for(int kk = 0; kk <= 3; kk++){
            System.out.println("100");
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
