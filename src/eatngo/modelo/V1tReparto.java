package eatngo.modelo;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class V1tReparto {
    private int repPedCod, pedCod, turRepCod;
    private Timestamp repPedFecSal, repPedFecEnt;
    private BigDecimal repPedKmIni, repPedKmFin;
    private String estReg;

    public V1tReparto() {}
    public V1tReparto(int repPedCod, int pedCod, int turRepCod, Timestamp repPedFecSal,
                       Timestamp repPedFecEnt, BigDecimal repPedKmIni, BigDecimal repPedKmFin, String estReg) {
        this.repPedCod = repPedCod; this.pedCod = pedCod; this.turRepCod = turRepCod;
        this.repPedFecSal = repPedFecSal; this.repPedFecEnt = repPedFecEnt;
        this.repPedKmIni = repPedKmIni; this.repPedKmFin = repPedKmFin; this.estReg = estReg;
    }

    public int getRepPedCod() { return repPedCod; }
    public void setRepPedCod(int v) { repPedCod = v; }
    public int getPedCod() { return pedCod; }
    public void setPedCod(int v) { pedCod = v; }
    public int getTurRepCod() { return turRepCod; }
    public void setTurRepCod(int v) { turRepCod = v; }
    public Timestamp getRepPedFecSal() { return repPedFecSal; }
    public void setRepPedFecSal(Timestamp v) { repPedFecSal = v; }
    public Timestamp getRepPedFecEnt() { return repPedFecEnt; }
    public void setRepPedFecEnt(Timestamp v) { repPedFecEnt = v; }
    public BigDecimal getRepPedKmIni() { return repPedKmIni; }
    public void setRepPedKmIni(BigDecimal v) { repPedKmIni = v; }
    public BigDecimal getRepPedKmFin() { return repPedKmFin; }
    public void setRepPedKmFin(BigDecimal v) { repPedKmFin = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }

    @Override public String toString() { return String.valueOf(repPedCod); }
}
