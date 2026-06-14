package eatngo.modelo;

public class V1mFranquicia {
    private int fraCod;
    private String fraNom, fraDir, fraCiu, fraReg, fraTel, estReg;

    public V1mFranquicia() {}
    public V1mFranquicia(int fraCod, String fraNom, String fraDir, String fraCiu,
                          String fraReg, String fraTel, String estReg) {
        this.fraCod = fraCod; this.fraNom = fraNom; this.fraDir = fraDir;
        this.fraCiu = fraCiu; this.fraReg = fraReg; this.fraTel = fraTel; this.estReg = estReg;
    }

    public int getFraCod() { return fraCod; }
    public void setFraCod(int v) { fraCod = v; }
    public String getFraNom() { return fraNom; }
    public void setFraNom(String v) { fraNom = v; }
    public String getFraDir() { return fraDir; }
    public void setFraDir(String v) { fraDir = v; }
    public String getFraCiu() { return fraCiu; }
    public void setFraCiu(String v) { fraCiu = v; }
    public String getFraReg() { return fraReg; }
    public void setFraReg(String v) { fraReg = v; }
    public String getFraTel() { return fraTel; }
    public void setFraTel(String v) { fraTel = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }

    @Override public String toString() { return fraCod + " - " + fraNom; }
}
