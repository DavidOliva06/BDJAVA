package eatngo.modelo;

public class V1mScooter {
    private int scoCod;
    private String scoPla, estReg;
    private Integer scoAno;

    public V1mScooter() {}
    public V1mScooter(int scoCod, String scoPla, Integer scoAno, String estReg) {
        this.scoCod = scoCod; this.scoPla = scoPla; this.scoAno = scoAno; this.estReg = estReg;
    }

    public int getScoCod() { return scoCod; }
    public void setScoCod(int v) { scoCod = v; }
    public String getScoPla() { return scoPla; }
    public void setScoPla(String v) { scoPla = v; }
    public Integer getScoAno() { return scoAno; }
    public void setScoAno(Integer v) { scoAno = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }

    @Override public String toString() { return scoCod + " - " + scoPla; }
}
