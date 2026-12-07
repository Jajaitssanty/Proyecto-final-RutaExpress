package modelos;

import java.time.LocalDate;
import estructuras.List;

public class Paquete {
    private String numeroDeGuia;
    private String documentoRemitente;
    private String nombreDestinatario;
    private String telefonoDestinatario;
    private String correoDestinatario;
    private String direccionEntrega;
    private String codigoSedeOrigen;
    private String codigoSedeDestino;
    private double pesoEnKilogramos;
    private double largoEnCentimetros;
    private double anchoEnCentimetros;
    private double altoEnCentimetros;
    private double valorDeclarado;
    private String tipoDeServicio;
    private boolean fragil;
    private String fechaDeAdmision;
    private String estado;
    private double costoEnvio;
    private List historialDeRastreo;

    public Paquete(String numeroDeGuia) {
        this.numeroDeGuia = numeroDeGuia;
        this.estado = "Admitido";
        this.costoEnvio = 0;
        this.historialDeRastreo = new List();
    }

    public Paquete(String numeroDeGuia, String estado, double costoEnvio) {
        this.numeroDeGuia = numeroDeGuia;
        this.estado = estado;
        this.costoEnvio = costoEnvio;
        this.historialDeRastreo = new List();
    }

    public Paquete(String numeroDeGuia, String documentoRemitente,
            String nombreDestinatario, String telefonoDestinatario,
            String correoDestinatario, String direccionEntrega,
            String codigoSedeOrigen, String codigoSedeDestino,
            double pesoEnKilogramos, double largoEnCentimetros,
            double anchoEnCentimetros, double altoEnCentimetros,
            double valorDeclarado, String tipoDeServicio, boolean fragil,
            String fechaDeAdmision, String estado, double costoEnvio) {
        this.numeroDeGuia = numeroDeGuia;
        this.documentoRemitente = documentoRemitente;
        this.nombreDestinatario = nombreDestinatario;
        this.telefonoDestinatario = telefonoDestinatario;
        this.correoDestinatario = correoDestinatario;
        this.direccionEntrega = direccionEntrega;
        this.codigoSedeOrigen = codigoSedeOrigen;
        this.codigoSedeDestino = codigoSedeDestino;
        this.pesoEnKilogramos = pesoEnKilogramos;
        this.largoEnCentimetros = largoEnCentimetros;
        this.anchoEnCentimetros = anchoEnCentimetros;
        this.altoEnCentimetros = altoEnCentimetros;
        this.valorDeclarado = valorDeclarado;
        this.tipoDeServicio = tipoDeServicio;
        this.fragil = fragil;
        this.fechaDeAdmision = fechaDeAdmision;
        this.estado = estado;
        this.costoEnvio = costoEnvio;
        this.historialDeRastreo = new List();
    }

    public String getNumeroDeGuia() {
        return numeroDeGuia;
    }

    public void setNumeroDeGuia(String numeroDeGuia) {
        this.numeroDeGuia = numeroDeGuia;
    }

    public String getDocumentoRemitente() {
        return documentoRemitente;
    }

    public String getNombreDestinatario() {
        return nombreDestinatario;
    }

    public String getTelefonoDestinatario() {
        return telefonoDestinatario;
    }

    public String getCorreoDestinatario() {
        return correoDestinatario;
    }

    public String getDireccionEntrega() {
        return direccionEntrega;
    }

    public String getCodigoSedeOrigen() {
        return codigoSedeOrigen;
    }

    public String getCodigoSedeDestino() {
        return codigoSedeDestino;
    }

    public double getPesoEnKilogramos() {
        return pesoEnKilogramos;
    }

    public double getLargoEnCentimetros() {
        return largoEnCentimetros;
    }

    public double getAnchoEnCentimetros() {
        return anchoEnCentimetros;
    }

    public double getAltoEnCentimetros() {
        return altoEnCentimetros;
    }

    public double getValorDeclarado() {
        return valorDeclarado;
    }

    public String getTipoDeServicio() {
        return tipoDeServicio;
    }

    public boolean isFragil() {
        return fragil;
    }

    public String getFechaDeAdmision() {
        return fechaDeAdmision;
    }

    public LocalDate getFechaMaximaEntrega() {
        int diasDeEntrega = tipoDeServicio.equalsIgnoreCase("Express") ? 1 : 3;
        return LocalDate.parse(fechaDeAdmision).plusDays(diasDeEntrega);
    }

    public boolean estaVencido(LocalDate fechaActual) {
        return !estado.equalsIgnoreCase("Entregado")
                && fechaActual.isAfter(getFechaMaximaEntrega());
    }

    public double getPesoVolumetrico() {
        return (largoEnCentimetros * anchoEnCentimetros * altoEnCentimetros) / 5000;
    }

    public double getPesoFacturable() {
        return Math.max(pesoEnKilogramos, getPesoVolumetrico());
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public double getCostoEnvio() {
        return costoEnvio;
    }

    public void setCostoEnvio(double costoEnvio) {
        this.costoEnvio = costoEnvio;
    }

    public List getHistorialDeRastreo() {
        return historialDeRastreo;
    }

    public void setHistorialDeRastreo(List historialDeRastreo) {
        this.historialDeRastreo = historialDeRastreo;
    }

    public void agregarEventoRastreo(EventoRastreo evento) {
        historialDeRastreo.AddLast(evento);
    }

    @Override
    public String toString() {
        return "Paquete{" +
                "numeroDeGuia='" + numeroDeGuia + '\'' +
                ", documentoRemitente='" + documentoRemitente + '\'' +
                ", destinatario='" + nombreDestinatario + '\'' +
                ", telefonoDestinatario='" + telefonoDestinatario + '\'' +
                ", correoDestinatario='" + correoDestinatario + '\'' +
                ", direccionEntrega='" + direccionEntrega + '\'' +
                ", origen='" + codigoSedeOrigen + '\'' +
                ", destino='" + codigoSedeDestino + '\'' +
                ", pesoEnKilogramos=" + pesoEnKilogramos +
                ", dimensiones=" + largoEnCentimetros + "x"
                + anchoEnCentimetros + "x" + altoEnCentimetros + " cm" +
                ", valorDeclarado=" + valorDeclarado +
                ", tipoDeServicio='" + tipoDeServicio + '\'' +
                ", fragil=" + fragil +
                ", fechaDeAdmision='" + fechaDeAdmision + '\'' +
                ", estado='" + estado + '\'' +
                ", costoEnvio=" + costoEnvio +
                ", historialDeRastreo=" + historialDeRastreo +
                '}';
    }
}
