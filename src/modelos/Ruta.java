package modelos;

public class Ruta {
    private String secuenciaSedes;
    private double distanciaEnKilometros;
    private int tiempoEnMinutos;
    private double valorPeajes;

    public Ruta(String secuenciaSedes, double distanciaEnKilometros,
            int tiempoEnMinutos, double valorPeajes) {
        this.secuenciaSedes = secuenciaSedes;
        this.distanciaEnKilometros = distanciaEnKilometros;
        this.tiempoEnMinutos = tiempoEnMinutos;
        this.valorPeajes = valorPeajes;
    }

    public String getSecuenciaSedes() {
        return secuenciaSedes;
    }

    public double getDistanciaEnKilometros() {
        return distanciaEnKilometros;
    }

    public int getTiempoEnMinutos() {
        return tiempoEnMinutos;
    }

    public double getValorPeajes() {
        return valorPeajes;
    }
}
