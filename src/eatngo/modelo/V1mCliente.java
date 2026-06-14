package eatngo.modelo;

public class V1mCliente {
    private int cliCod;
    private String cliDoc, cliNom, cliApe, cliTel, cliDir, estReg;

    public V1mCliente() {}
    public V1mCliente(int cliCod, String cliDoc, String cliNom, String cliApe,
                       String cliTel, String cliDir, String estReg) {
        this.cliCod = cliCod; this.cliDoc = cliDoc; this.cliNom = cliNom;
        this.cliApe = cliApe; this.cliTel = cliTel; this.cliDir = cliDir; this.estReg = estReg;
    }

    public int getCliCod() { return cliCod; }
    public void setCliCod(int v) { cliCod = v; }
    public String getCliDoc() { return cliDoc; }
    public void setCliDoc(String v) { cliDoc = v; }
    public String getCliNom() { return cliNom; }
    public void setCliNom(String v) { cliNom = v; }
    public String getCliApe() { return cliApe; }
    public void setCliApe(String v) { cliApe = v; }
    public String getCliTel() { return cliTel; }
    public void setCliTel(String v) { cliTel = v; }
    public String getCliDir() { return cliDir; }
    public void setCliDir(String v) { cliDir = v; }
    public String getEstReg() { return estReg; }
    public void setEstReg(String v) { estReg = v; }

    @Override public String toString() { return cliCod + " - " + cliNom + " " + (cliApe != null ? cliApe : ""); }
}
