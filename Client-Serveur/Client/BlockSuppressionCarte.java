public class BlockSuppressionCarte extends Block {

    private String nomCarte;
    private int idCarte;

    public BlockSuppressionCarte(String timestampString, String nomCarte, int idCarte) {
        super(timestampString);
        this.nomCarte = nomCarte;
        this.idCarte = idCarte;
    }

    public String getNomCarte() { return nomCarte; }
    public int getIdCarte() { return idCarte; }
}
