public class BlockCombat extends Block {

    private boolean gagnant;
    private int idClient;
    private String nomClient;
    private int idCarte;
    private String nomCarte;

    public BlockCombat(String timestampString, boolean gagnant,
                       int idClient, String nomClient,
                       int idCarte, String nomCarte)
    {
        super(timestampString);

        this.gagnant = gagnant;
        this.idClient = idClient;
        this.nomClient = nomClient;
        this.idCarte = idCarte;
        this.nomCarte = nomCarte;
    }

    public boolean getGagnant() { return gagnant; }
    public int getIdClient() { return idClient; }
    public String getNomClient() { return nomClient; }
    public int getIdCarte() { return idCarte; }
    public String getNomCarte() { return nomCarte; }
}
