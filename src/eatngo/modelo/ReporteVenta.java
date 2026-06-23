package eatngo.modelo;

import java.sql.Timestamp;

public class ReporteVenta {
    private int pedCod;
    private String franom;
    private String cliente;
    private String canal;
    private String modalidad;
    private String estado;
    private Timestamp pedFec;
    private double pedTot;

    // Constructor vacío
    public ReporteVenta() {}

    // Constructor completo
    public ReporteVenta(int pedCod, String franom, String cliente, String canal, 
                        String modalidad, String estado, Timestamp pedFec, double pedTot) {
        this.pedCod = pedCod;
        this.franom = franom;
        this.cliente = cliente;
        this.canal = canal;
        this.modalidad = modalidad;
        this.estado = estado;
        this.pedFec = pedFec;
        this.pedTot = pedTot;
    }

    // Getters y Setters
    public int getPedCod() { return pedCod; }
    public void setPedCod(int pedCod) { this.pedCod = pedCod; }

    public String getFranom() { return franom; }
    public void setFranom(String franom) { this.franom = franom; }

    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }

    public String getCanal() { return canal; }
    public void setCanal(String canal) { this.canal = canal; }

    public String getModalidad() { return modalidad; }
    public void setModalidad(String modalidad) { this.modalidad = modalidad; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Timestamp getPedFec() { return pedFec; }
    public void setPedFec(Timestamp pedFec) { this.pedFec = pedFec; }

    public double getPedTot() { return pedTot; }
    public void setPedTot(double pedTot) { this.pedTot = pedTot; }
}
