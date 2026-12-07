package modelos;

public class EventoRastreo {
    private String fechaHora;
    private String codigoSede;
    private String descripcion;
    private String responsable;

    public EventoRastreo(String fechaHora, String codigoSede,
            String descripcion, String responsable) {
        this.fechaHora = fechaHora;
        this.codigoSede = codigoSede;
        this.descripcion = descripcion;
        this.responsable = responsable;
    }

    public String getFechaHora() {
        return fechaHora;
    }

    public String getCodigoSede() {
        return codigoSede;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getResponsable() {
        return responsable;
    }

    @Override
    public String toString() {
        return fechaHora + " | " + codigoSede + " | "
                + descripcion + " | Responsable: " + responsable;
    }
}
