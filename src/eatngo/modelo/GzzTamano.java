package eatngo.modelo;

public class GzzTamano {
    private int tamCod;
    private String tamDes;
    private String estReg;

    public GzzTamano() {}
    public GzzTamano(int tamCod, String tamDes, String estReg) {
        this.tamCod = tamCod; this.tamDes = tamDes; this.estReg = estReg;
    }

    public int getTamCod() { return tamCod; }
    public void setTamCod(int v) { tamCod = v; }
    public String getTamDes() { return tamDes; }
    public void setTamDes(String v) { tamDes = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }

    @Override public String toString() { return tamCod + " - " + tamDes; }
}
