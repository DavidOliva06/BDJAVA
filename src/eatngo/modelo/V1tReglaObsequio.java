package eatngo.modelo;

import java.math.BigDecimal;

public class V1tReglaObsequio {
    private int regObsCod, obsCod, tipRegObsCod;
    private Integer tipArtCod, regObsCanMin;
    private BigDecimal regObsMonMin;
    private String estReg;

    public V1tReglaObsequio() {}
    public V1tReglaObsequio(int regObsCod, int obsCod, int tipRegObsCod, Integer tipArtCod,
                             Integer regObsCanMin, BigDecimal regObsMonMin, String estReg) {
        this.regObsCod = regObsCod; this.obsCod = obsCod; this.tipRegObsCod = tipRegObsCod;
        this.tipArtCod = tipArtCod; this.regObsCanMin = regObsCanMin;
        this.regObsMonMin = regObsMonMin; this.estReg = estReg;
    }

    public int getRegObsCod() { return regObsCod; }
    public void setRegObsCod(int v) { regObsCod = v; }
    public int getObsCod() { return obsCod; }
    public void setObsCod(int v) { obsCod = v; }
    public int getTipRegObsCod() { return tipRegObsCod; }
    public void setTipRegObsCod(int v) { tipRegObsCod = v; }
    public Integer getTipArtCod() { return tipArtCod; }
    public void setTipArtCod(Integer v) { tipArtCod = v; }
    public Integer getRegObsCanMin() { return regObsCanMin; }
    public void setRegObsCanMin(Integer v) { regObsCanMin = v; }
    public BigDecimal getRegObsMonMin() { return regObsMonMin; }
    public void setRegObsMonMin(BigDecimal v) { regObsMonMin = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }
}
