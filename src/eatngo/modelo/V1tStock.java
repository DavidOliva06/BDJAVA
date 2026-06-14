package eatngo.modelo;

import java.math.BigDecimal;

public class V1tStock {
    private int almCod, ingCod;
    private BigDecimal stoAct, stoMin, stoSeg, stoMax;
    private String estReg;

    public V1tStock() {}
    public V1tStock(int almCod, int ingCod, BigDecimal stoAct, BigDecimal stoMin,
                     BigDecimal stoSeg, BigDecimal stoMax, String estReg) {
        this.almCod = almCod; this.ingCod = ingCod; this.stoAct = stoAct;
        this.stoMin = stoMin; this.stoSeg = stoSeg; this.stoMax = stoMax; this.estReg = estReg;
    }

    public int getAlmCod() { return almCod; }
    public void setAlmCod(int v) { almCod = v; }
    public int getIngCod() { return ingCod; }
    public void setIngCod(int v) { ingCod = v; }
    public BigDecimal getStoAct() { return stoAct; }
    public void setStoAct(BigDecimal v) { stoAct = v; }
    public BigDecimal getStoMin() { return stoMin; }
    public void setStoMin(BigDecimal v) { stoMin = v; }
    public BigDecimal getStoSeg() { return stoSeg; }
    public void setStoSeg(BigDecimal v) { stoSeg = v; }
    public BigDecimal getStoMax() { return stoMax; }
    public void setStoMax(BigDecimal v) { stoMax = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }
}
