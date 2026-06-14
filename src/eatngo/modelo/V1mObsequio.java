package eatngo.modelo;

public class V1mObsequio {
    private int obsCod, obsSto;
    private String obsDes, estReg;

    public V1mObsequio() {}
    public V1mObsequio(int obsCod, String obsDes, int obsSto, String estReg) {
        this.obsCod = obsCod; this.obsDes = obsDes; this.obsSto = obsSto; this.estReg = estReg;
    }

    public int getObsCod() { return obsCod; }
    public void setObsCod(int v) { obsCod = v; }
    public String getObsDes() { return obsDes; }
    public void setObsDes(String v) { obsDes = v; }
    public int getObsSto() { return obsSto; }
    public void setObsSto(int v) { obsSto = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }

    @Override public String toString() { return obsCod + " - " + obsDes; }
}
