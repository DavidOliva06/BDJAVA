package eatngo.modelo;

public class GzzEstadoPedido {
    private int estPedCod;
    private String estPedDes;
    private String estReg;

    public GzzEstadoPedido() {}
    public GzzEstadoPedido(int estPedCod, String estPedDes, String estReg) {
        this.estPedCod = estPedCod; this.estPedDes = estPedDes; this.estReg = estReg;
    }

    public int getEstPedCod() { return estPedCod; }
    public void setEstPedCod(int v) { estPedCod = v; }
    public String getEstPedDes() { return estPedDes; }
    public void setEstPedDes(String v) { estPedDes = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }

    @Override public String toString() { return estPedCod + " - " + estPedDes; }
}
