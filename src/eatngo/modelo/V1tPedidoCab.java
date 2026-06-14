package eatngo.modelo;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class V1tPedidoCab {
    private int pedCod, fraCod, canPedCod, modPedCod, estPedCod;
    private Integer cliCod;
    private Timestamp pedFec;
    private String pedDirEnt, estReg;
    private BigDecimal pedCarDom, pedMonMin, pedTot;

    public V1tPedidoCab() {}
    public V1tPedidoCab(int pedCod, int fraCod, Integer cliCod, int canPedCod, int modPedCod,
                         int estPedCod, Timestamp pedFec, String pedDirEnt,
                         BigDecimal pedCarDom, BigDecimal pedMonMin, BigDecimal pedTot, String estReg) {
        this.pedCod = pedCod; this.fraCod = fraCod; this.cliCod = cliCod;
        this.canPedCod = canPedCod; this.modPedCod = modPedCod; this.estPedCod = estPedCod;
        this.pedFec = pedFec; this.pedDirEnt = pedDirEnt; this.pedCarDom = pedCarDom;
        this.pedMonMin = pedMonMin; this.pedTot = pedTot; this.estReg = estReg;
    }

    public int getPedCod() { return pedCod; }
    public void setPedCod(int v) { pedCod = v; }
    public int getFraCod() { return fraCod; }
    public void setFraCod(int v) { fraCod = v; }
    public Integer getCliCod() { return cliCod; }
    public void setCliCod(Integer v) { cliCod = v; }
    public int getCanPedCod() { return canPedCod; }
    public void setCanPedCod(int v) { canPedCod = v; }
    public int getModPedCod() { return modPedCod; }
    public void setModPedCod(int v) { modPedCod = v; }
    public int getEstPedCod() { return estPedCod; }
    public void setEstPedCod(int v) { estPedCod = v; }
    public Timestamp getPedFec() { return pedFec; }
    public void setPedFec(Timestamp v) { pedFec = v; }
    public String getPedDirEnt() { return pedDirEnt; }
    public void setPedDirEnt(String v) { pedDirEnt = v; }
    public BigDecimal getPedCarDom() { return pedCarDom; }
    public void setPedCarDom(BigDecimal v) { pedCarDom = v; }
    public BigDecimal getPedMonMin() { return pedMonMin; }
    public void setPedMonMin(BigDecimal v) { pedMonMin = v; }
    public BigDecimal getPedTot() { return pedTot; }
    public void setPedTot(BigDecimal v) { pedTot = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }

    @Override public String toString() { return String.valueOf(pedCod); }
}
