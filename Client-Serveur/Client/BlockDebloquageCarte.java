public class BlockDebloquageCarte extends Block {

    private String nomCarte;
    private int idCarte;

    public BlockDebloquageCarte(String timestampString, String nomCarte, int idCarte) {
        super(timestampString);
        this.nomCarte = nomCarte;
        this.idCarte = idCarte;
    }

    public String getNomCarte() { return nomCarte; }
    public int getIdCarte() { return idCarte; }
}
