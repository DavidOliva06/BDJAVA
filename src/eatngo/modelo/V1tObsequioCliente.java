package eatngo.modelo;

import java.sql.Timestamp;

public class V1tObsequioCliente {
    private int obsCliCod, cliCod, obsCod;
    private Integer pedCod;
    private Timestamp obsCliFec;
    private String estReg;

    public V1tObsequioCliente() {}
    public V1tObsequioCliente(int obsCliCod, int cliCod, int obsCod, Integer pedCod,
                               Timestamp obsCliFec, String estReg) {
        this.obsCliCod = obsCliCod; this.cliCod = cliCod; this.obsCod = obsCod;
        this.pedCod = pedCod; this.obsCliFec = obsCliFec; this.estReg = estReg;
    }

    public int getObsCliCod() { return obsCliCod; }
    public void setObsCliCod(int v) { obsCliCod = v; }
    public int getCliCod() { return cliCod; }
    public void setCliCod(int v) { cliCod = v; }
    public int getObsCod() { return obsCod; }
    public void setObsCod(int v) { obsCod = v; }
    public Integer getPedCod() { return pedCod; }
    public void setPedCod(Integer v) { pedCod = v; }
    public Timestamp getObsCliFec() { return obsCliFec; }
    public void setObsCliFec(Timestamp v) { obsCliFec = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }
}
