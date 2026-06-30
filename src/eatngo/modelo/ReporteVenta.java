package eatngo.modelo;
import java.sql.Timestamp;

public class ReporteVenta {
    private int pedCod;
    private String franom, cliente, canal, modalidad, estado;
    private Timestamp pedFec;
    private double pedTot;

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

    // Getters necesarios para que la Vista lea los datos del objeto
    public int getPedCod() { return pedCod; }
    public String getFranom() { return franom; }
    public String getCliente() { return cliente; }
    public String getCanal() { return canal; }
    public String getModalidad() { return modalidad; }
    public String getEstado() { return estado; }
    public Timestamp getPedFec() { return pedFec; }
    public double getPedTot() { return pedTot; }
}
