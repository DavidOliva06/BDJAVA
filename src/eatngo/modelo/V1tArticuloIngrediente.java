package eatngo.modelo;

import java.math.BigDecimal;

public class V1tArticuloIngrediente {
    private int artCod, ingCod;
    private BigDecimal artIngPre, artIngCan;
    private String estReg;

    public V1tArticuloIngrediente() {}
    public V1tArticuloIngrediente(int artCod, int ingCod, BigDecimal artIngPre,
                                   BigDecimal artIngCan, String estReg) {
        this.artCod = artCod; this.ingCod = ingCod; this.artIngPre = artIngPre;
        this.artIngCan = artIngCan; this.estReg = estReg;
    }

    public int getArtCod() { return artCod; }
    public void setArtCod(int v) { artCod = v; }
    public int getIngCod() { return ingCod; }
    public void setIngCod(int v) { ingCod = v; }
    public BigDecimal getArtIngPre() { return artIngPre; }
    public void setArtIngPre(BigDecimal v) { artIngPre = v; }
    public BigDecimal getArtIngCan() { return artIngCan; }
    public void setArtIngCan(BigDecimal v) { artIngCan = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }
}
