package eatngo.modelo;

public class GzzTipoArticulo {
    private int tipArtCod;
    private String tipArtDes;
    private String estReg;

    public GzzTipoArticulo() {}
    public GzzTipoArticulo(int tipArtCod, String tipArtDes, String estReg) {
        this.tipArtCod = tipArtCod; this.tipArtDes = tipArtDes; this.estReg = estReg;
    }

    public int getTipArtCod() { return tipArtCod; }
    public void setTipArtCod(int v) { tipArtCod = v; }
    public String getTipArtDes() { return tipArtDes; }
    public void setTipArtDes(String v) { tipArtDes = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }

    @Override public String toString() { return tipArtCod + " - " + tipArtDes; }
}
