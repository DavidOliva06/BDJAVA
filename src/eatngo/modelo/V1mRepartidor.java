package eatngo.modelo;

public class V1mRepartidor {
    private int repCod;
    private String repDoc, repNom, repTel, estReg;

    public V1mRepartidor() {}
    public V1mRepartidor(int repCod, String repDoc, String repNom, String repTel, String estReg) {
        this.repCod = repCod; this.repDoc = repDoc; this.repNom = repNom;
        this.repTel = repTel; this.estReg = estReg;
    }

    public int getRepCod() { return repCod; }
    public void setRepCod(int v) { repCod = v; }
    public String getRepDoc() { return repDoc; }
    public void setRepDoc(String v) { repDoc = v; }
    public String getRepNom() { return repNom; }
    public void setRepNom(String v) { repNom = v; }
    public String getRepTel() { return repTel; }
    public void setRepTel(String v) { repTel = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }

    @Override public String toString() { return repCod + " - " + repNom; }
}
