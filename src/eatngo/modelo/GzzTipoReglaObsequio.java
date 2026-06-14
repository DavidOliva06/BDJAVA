package eatngo.modelo;

public class GzzTipoReglaObsequio {
    private int tipRegObsCod;
    private String tipRegObsDes;
    private String estReg;

    public GzzTipoReglaObsequio() {}
    public GzzTipoReglaObsequio(int tipRegObsCod, String tipRegObsDes, String estReg) {
        this.tipRegObsCod = tipRegObsCod; this.tipRegObsDes = tipRegObsDes; this.estReg = estReg;
    }

    public int getTipRegObsCod() { return tipRegObsCod; }
    public void setTipRegObsCod(int v) { tipRegObsCod = v; }
    public String getTipRegObsDes() { return tipRegObsDes; }
    public void setTipRegObsDes(String v) { tipRegObsDes = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }

    @Override public String toString() { return tipRegObsCod + " - " + tipRegObsDes; }
}
