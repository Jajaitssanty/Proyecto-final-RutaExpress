package modelos;

import estructuras.List;

public class PQR {
    private int numeroDePeticion;
    private String documentoCliente;
    private String numeroDeGuia;
    private String tipo;
    private String descripcion;
    private String fechaRadicacion;
    private String estado;
    private List seguimiento;

    public PQR(int numeroDePeticion, String documentoCliente,
            String numeroDeGuia, String tipo, String descripcion,
            String fechaRadicacion, String estado) {
        this.numeroDePeticion = numeroDePeticion;
        this.documentoCliente = documentoCliente;
        this.numeroDeGuia = numeroDeGuia;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.fechaRadicacion = fechaRadicacion;
        this.estado = estado;
        seguimiento = new List();
    }

    public PQR(int numeroDePeticion) {
        this(numeroDePeticion, "", "", "Sugerencia",
                "", java.time.LocalDate.now().toString(), "Abierta");
    }

    public int getNumeroDePeticion() {
        return numeroDePeticion;
    }

    public void setNumeroDePeticion(int numeroDePeticion) {
        this.numeroDePeticion = numeroDePeticion;
    }

    public String getDocumentoCliente() {
        return documentoCliente;
    }

    public String getNumeroDeGuia() {
        return numeroDeGuia;
    }

    public String getTipo() {
        return tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getFechaRadicacion() {
        return fechaRadicacion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public List getSeguimiento() {
        return seguimiento;
    }

    public void setSeguimiento(List seguimiento) {
        this.seguimiento = seguimiento;
    }

    @Override
    public String toString() {
        return "PQR{" +
                "numeroDePeticion=" + numeroDePeticion +
                ", seguimiento=" + seguimiento +
                '}';
    }
}
