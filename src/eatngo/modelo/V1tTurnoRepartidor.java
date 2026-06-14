package eatngo.modelo;

import java.math.BigDecimal;
import java.sql.Date;

public class V1tTurnoRepartidor {
    private int turRepCod, repCod, scoCod;
    private Date turRepFec;
    private BigDecimal turRepKmIni, turRepKmFin;
    private String estReg;

    public V1tTurnoRepartidor() {}
    public V1tTurnoRepartidor(int turRepCod, int repCod, int scoCod, Date turRepFec,
                               BigDecimal turRepKmIni, BigDecimal turRepKmFin, String estReg) {
        this.turRepCod = turRepCod; this.repCod = repCod; this.scoCod = scoCod;
        this.turRepFec = turRepFec; this.turRepKmIni = turRepKmIni;
        this.turRepKmFin = turRepKmFin; this.estReg = estReg;
    }

    public int getTurRepCod() { return turRepCod; }
    public void setTurRepCod(int v) { turRepCod = v; }
    public int getRepCod() { return repCod; }
    public void setRepCod(int v) { repCod = v; }
    public int getScoCod() { return scoCod; }
    public void setScoCod(int v) { scoCod = v; }
    public Date getTurRepFec() { return turRepFec; }
    public void setTurRepFec(Date v) { turRepFec = v; }
    public BigDecimal getTurRepKmIni() { return turRepKmIni; }
    public void setTurRepKmIni(BigDecimal v) { turRepKmIni = v; }
    public BigDecimal getTurRepKmFin() { return turRepKmFin; }
    public void setTurRepKmFin(BigDecimal v) { turRepKmFin = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }

    @Override public String toString() { return turRepCod + " - " + turRepFec; }
}
