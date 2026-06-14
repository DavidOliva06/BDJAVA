package eatngo.modelo;

public class GzzModalidadPedido {
    private int modPedCod;
    private String modPedDes;
    private String estReg;

    public GzzModalidadPedido() {}
    public GzzModalidadPedido(int modPedCod, String modPedDes, String estReg) {
        this.modPedCod = modPedCod; this.modPedDes = modPedDes; this.estReg = estReg;
    }

    public int getModPedCod() { return modPedCod; }
    public void setModPedCod(int v) { modPedCod = v; }
    public String getModPedDes() { return modPedDes; }
    public void setModPedDes(String v) { modPedDes = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }

    @Override public String toString() { return modPedCod + " - " + modPedDes; }
}
