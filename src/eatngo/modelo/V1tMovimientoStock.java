package eatngo.modelo;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class V1tMovimientoStock {
    private int movStoCod, almCod, ingCod, tipMovCod;
    private Timestamp movStoFec;
    private BigDecimal movStoCan;
    private String movStoObs, estReg;

    public V1tMovimientoStock() {}
    public V1tMovimientoStock(int movStoCod, int almCod, int ingCod, int tipMovCod,
                               Timestamp movStoFec, BigDecimal movStoCan,
                               String movStoObs, String estReg) {
        this.movStoCod = movStoCod; this.almCod = almCod; this.ingCod = ingCod;
        this.tipMovCod = tipMovCod; this.movStoFec = movStoFec; this.movStoCan = movStoCan;
        this.movStoObs = movStoObs; this.estReg = estReg;
    }

    public int getMovStoCod() { return movStoCod; }
    public void setMovStoCod(int v) { movStoCod = v; }
    public int getAlmCod() { return almCod; }
    public void setAlmCod(int v) { almCod = v; }
    public int getIngCod() { return ingCod; }
    public void setIngCod(int v) { ingCod = v; }
    public int getTipMovCod() { return tipMovCod; }
    public void setTipMovCod(int v) { tipMovCod = v; }
    public Timestamp getMovStoFec() { return movStoFec; }
    public void setMovStoFec(Timestamp v) { movStoFec = v; }
    public BigDecimal getMovStoCan() { return movStoCan; }
    public void setMovStoCan(BigDecimal v) { movStoCan = v; }
    public String getMovStoObs() { return movStoObs; }
    public void setMovStoObs(String v) { movStoObs = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }
}
