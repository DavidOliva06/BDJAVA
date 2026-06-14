package eatngo.modelo;

public class V1mIngrediente {
    private int ingCod;
    private String ingNom, estReg;

    public V1mIngrediente() {}
    public V1mIngrediente(int ingCod, String ingNom, String estReg) {
        this.ingCod = ingCod; this.ingNom = ingNom; this.estReg = estReg;
    }

    public int getIngCod() { return ingCod; }
    public void setIngCod(int v) { ingCod = v; }
    public String getIngNom() { return ingNom; }
    public void setIngNom(String v) { ingNom = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }

    @Override public String toString() { return ingCod + " - " + ingNom; }
}
