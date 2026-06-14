package eatngo.modelo;

public class GzzCanalPedido {
    private int canPedCod;
    private String canPedDes;
    private String estReg;

    public GzzCanalPedido() {}
    public GzzCanalPedido(int canPedCod, String canPedDes, String estReg) {
        this.canPedCod = canPedCod; this.canPedDes = canPedDes; this.estReg = estReg;
    }

    public int getCanPedCod() { return canPedCod; }
    public void setCanPedCod(int v) { canPedCod = v; }
    public String getCanPedDes() { return canPedDes; }
    public void setCanPedDes(String v) { canPedDes = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }

    @Override public String toString() { return canPedCod + " - " + canPedDes; }
}
