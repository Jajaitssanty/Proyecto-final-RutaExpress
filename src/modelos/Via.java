package modelos;

public class Via {
    private String codigoOrigen;
    private String codigoDestino;
    private int tiempo;
    private double peajes;
    private double distanciaEnKilometros;
    private String tipo;
    private String estado;

    public Via(String tiempo, int peajes, double distanciaEnKilometros, String estado) {
        this("", "", distanciaEnKilometros, Integer.parseInt(tiempo), peajes, "", estado);
    }

    public Via(String codigoOrigen, String codigoDestino, double distanciaEnKilometros,
            int tiempo, double peajes, String tipo, String estado) {
        this.codigoOrigen = codigoOrigen;
        this.codigoDestino = codigoDestino;
        this.tiempo = tiempo;
        this.peajes = peajes;
        this.distanciaEnKilometros = distanciaEnKilometros;
        this.tipo = tipo;
        this.estado = estado;
    }

    public String getCodigoOrigen() {
        return codigoOrigen;
    }

    public void setCodigoOrigen(String codigoOrigen) {
        this.codigoOrigen = codigoOrigen;
    }

    public String getCodigoDestino() {
        return codigoDestino;
    }

    public void setCodigoDestino(String codigoDestino) {
        this.codigoDestino = codigoDestino;
    }

    public int getTiempo() {
        return tiempo;
    }

    public void setTiempo(int tiempo) {
        this.tiempo = tiempo;
    }

    public double getPeajes() {
        return peajes;
    }

    public void setPeajes(double peajes) {
        this.peajes = peajes;
    }

    public double getDistanciaEnKilometros() {
        return distanciaEnKilometros;
    }

    public void setDistanciaEnKilometros(double distanciaEnKilometros) {
        this.distanciaEnKilometros = distanciaEnKilometros;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return codigoOrigen + " - " + codigoDestino
                + " (" + distanciaEnKilometros + " km, " + tiempo + " min, peajes $"
                + peajes + ", " + tipo + ", " + estado + ")";
    }
}
