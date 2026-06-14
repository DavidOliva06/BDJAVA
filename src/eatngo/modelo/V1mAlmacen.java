package eatngo.modelo;

public class V1mAlmacen {
    private int almCod, fraCod;
    private String almNom, estReg;

    public V1mAlmacen() {}
    public V1mAlmacen(int almCod, int fraCod, String almNom, String estReg) {
        this.almCod = almCod; this.fraCod = fraCod; this.almNom = almNom; this.estReg = estReg;
    }

    public int getAlmCod() { return almCod; }
    public void setAlmCod(int v) { almCod = v; }
    public int getFraCod() { return fraCod; }
    public void setFraCod(int v) { fraCod = v; }
    public String getAlmNom() { return almNom; }
    public void setAlmNom(String v) { almNom = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }

    @Override public String toString() { return almCod + " - " + almNom; }
}
