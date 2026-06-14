package eatngo.modelo;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class V1tRepostaje {
    private int repGasCod, scoCod;
    private Timestamp repGasFec;
    private BigDecimal repGasKm, repGasCan, repGasCos;
    private String repGasBol, estReg;

    public V1tRepostaje() {}
    public V1tRepostaje(int repGasCod, int scoCod, Timestamp repGasFec, BigDecimal repGasKm,
                         BigDecimal repGasCan, BigDecimal repGasCos, String repGasBol, String estReg) {
        this.repGasCod = repGasCod; this.scoCod = scoCod; this.repGasFec = repGasFec;
        this.repGasKm = repGasKm; this.repGasCan = repGasCan; this.repGasCos = repGasCos;
        this.repGasBol = repGasBol; this.estReg = estReg;
    }

    public int getRepGasCod() { return repGasCod; }
    public void setRepGasCod(int v) { repGasCod = v; }
    public int getScoCod() { return scoCod; }
    public void setScoCod(int v) { scoCod = v; }
    public Timestamp getRepGasFec() { return repGasFec; }
    public void setRepGasFec(Timestamp v) { repGasFec = v; }
    public BigDecimal getRepGasKm() { return repGasKm; }
    public void setRepGasKm(BigDecimal v) { repGasKm = v; }
    public BigDecimal getRepGasCan() { return repGasCan; }
    public void setRepGasCan(BigDecimal v) { repGasCan = v; }
    public BigDecimal getRepGasCos() { return repGasCos; }
    public void setRepGasCos(BigDecimal v) { repGasCos = v; }
    public String getRepGasBol() { return repGasBol; }
    public void setRepGasBol(String v) { repGasBol = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }
}
