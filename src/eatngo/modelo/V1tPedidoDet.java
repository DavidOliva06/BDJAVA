package eatngo.modelo;

import java.math.BigDecimal;

public class V1tPedidoDet {
    private int pedDetCod, pedCod, artCod, pedDetCan;
    private BigDecimal pedDetPre, pedDetSub;
    private String estReg;

    public V1tPedidoDet() {}
    public V1tPedidoDet(int pedDetCod, int pedCod, int artCod, int pedDetCan,
                         BigDecimal pedDetPre, BigDecimal pedDetSub, String estReg) {
        this.pedDetCod = pedDetCod; this.pedCod = pedCod; this.artCod = artCod;
        this.pedDetCan = pedDetCan; this.pedDetPre = pedDetPre;
        this.pedDetSub = pedDetSub; this.estReg = estReg;
    }

    public int getPedDetCod() { return pedDetCod; }
    public void setPedDetCod(int v) { pedDetCod = v; }
    public int getPedCod() { return pedCod; }
    public void setPedCod(int v) { pedCod = v; }
    public int getArtCod() { return artCod; }
    public void setArtCod(int v) { artCod = v; }
    public int getPedDetCan() { return pedDetCan; }
    public void setPedDetCan(int v) { pedDetCan = v; }
    public BigDecimal getPedDetPre() { return pedDetPre; }
    public void setPedDetPre(BigDecimal v) { pedDetPre = v; }
    public BigDecimal getPedDetSub() { return pedDetSub; }
    public void setPedDetSub(BigDecimal v) { pedDetSub = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }

    @Override public String toString() { return String.valueOf(pedDetCod); }
}
