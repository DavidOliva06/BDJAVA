package eatngo.modelo;

public class GzzTipoMovimientoStock {
    private int tipMovCod;
    private String tipMovDes;
    private String estReg;

    public GzzTipoMovimientoStock() {}
    public GzzTipoMovimientoStock(int tipMovCod, String tipMovDes, String estReg) {
        this.tipMovCod = tipMovCod; this.tipMovDes = tipMovDes; this.estReg = estReg;
    }

    public int getTipMovCod() { return tipMovCod; }
    public void setTipMovCod(int v) { tipMovCod = v; }
    public String getTipMovDes() { return tipMovDes; }
    public void setTipMovDes(String v) { tipMovDes = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }

    @Override public String toString() { return tipMovCod + " - " + tipMovDes; }
}
