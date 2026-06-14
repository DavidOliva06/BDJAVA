package eatngo.modelo;

import java.math.BigDecimal;

public class V1mArticulo {
    private int artCod, tipArtCod;
    private Integer tamCod;
    private String artNom, estReg;
    private BigDecimal artPreBas;

    public V1mArticulo() {}
    public V1mArticulo(int artCod, int tipArtCod, Integer tamCod, String artNom,
                        BigDecimal artPreBas, String estReg) {
        this.artCod = artCod; this.tipArtCod = tipArtCod; this.tamCod = tamCod;
        this.artNom = artNom; this.artPreBas = artPreBas; this.estReg = estReg;
    }

    public int getArtCod() { return artCod; }
    public void setArtCod(int v) { artCod = v; }
    public int getTipArtCod() { return tipArtCod; }
    public void setTipArtCod(int v) { tipArtCod = v; }
    public Integer getTamCod() { return tamCod; }
    public void setTamCod(Integer v) { tamCod = v; }
    public String getArtNom() { return artNom; }
    public void setArtNom(String v) { artNom = v; }
    public BigDecimal getArtPreBas() { return artPreBas; }
    public void setArtPreBas(BigDecimal v) { artPreBas = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }

    @Override public String toString() { return artCod + " - " + artNom; }
}
