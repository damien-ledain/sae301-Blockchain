public class BlockEchange extends Block {

    private int idClient;
    private String nomClient;

    private int idCarteEchangee;
    private String nomCarteEchangee;

    private int idCarteRecu;
    private String nomCarteRecu;

    public BlockEchange(String timestampString,
                        int idClient, String nomClient,
                        int idCarteEchangee, String nomCarteEchangee,
                        int idCarteRecu, String nomCarteRecu)
    {
        super(timestampString);

        this.idClient = idClient;
        this.nomClient = nomClient;
        this.idCarteEchangee = idCarteEchangee;
        this.nomCarteEchangee = nomCarteEchangee;
        this.idCarteRecu = idCarteRecu;
        this.nomCarteRecu = nomCarteRecu;
    }

    public int getIdClient() { return idClient; }
    public String getNomClient() { return nomClient; }

    public int getIdCarteEchangee() { return idCarteEchangee; }
    public String getNomCarteEchangee() { return nomCarteEchangee; }

    public int getIdCarteRecu() { return idCarteRecu; }
    public String getNomCarteRecu() { return nomCarteRecu; }
}
