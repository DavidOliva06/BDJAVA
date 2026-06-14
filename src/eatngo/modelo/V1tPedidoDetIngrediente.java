package eatngo.modelo;

import java.math.BigDecimal;

public class V1tPedidoDetIngrediente {
    private int pedDetCod, ingCod;
    private BigDecimal pedDetIngPre;
    private String estReg;

    public V1tPedidoDetIngrediente() {}
    public V1tPedidoDetIngrediente(int pedDetCod, int ingCod, BigDecimal pedDetIngPre, String estReg) {
        this.pedDetCod = pedDetCod; this.ingCod = ingCod;
        this.pedDetIngPre = pedDetIngPre; this.estReg = estReg;
    }

    public int getPedDetCod() { return pedDetCod; }
    public void setPedDetCod(int v) { pedDetCod = v; }
    public int getIngCod() { return ingCod; }
    public void setIngCod(int v) { ingCod = v; }
    public BigDecimal getPedDetIngPre() { return pedDetIngPre; }
    public void setPedDetIngPre(BigDecimal v) { pedDetIngPre = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }

    @Override public String toString() { return pedDetCod + "-" + ingCod; }
}
