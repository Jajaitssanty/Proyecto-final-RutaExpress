package modelos;

import estructuras.Stack;

public class Vehiculo {
    private String placa;
    private String tipoVehiculo;
    private double capacidadKilogramos;
    private double capacidadMetrosCubicos;
    private double rendimientoKilometrosPorGalon;
    private String codigoSedeBase;
    private String estado;
    private double kilometrosRecorridos;
    private String cedulaConductor;
    private String nombreConductor;
    private String celularConductor;
    private String correoConductor;
    private String categoriaLicencia;
    private Stack pilaDePaquetes;

    public Vehiculo(String placa, String tipoVehiculo,
            double capacidadKilogramos, double capacidadMetrosCubicos,
            double rendimientoKilometrosPorGalon, String codigoSedeBase,
            String estado, double kilometrosRecorridos,
            String cedulaConductor, String nombreConductor,
            String celularConductor, String correoConductor,
            String categoriaLicencia) {
        this.placa = placa;
        this.tipoVehiculo = tipoVehiculo;
        this.capacidadKilogramos = capacidadKilogramos;
        this.capacidadMetrosCubicos = capacidadMetrosCubicos;
        this.rendimientoKilometrosPorGalon = rendimientoKilometrosPorGalon;
        this.codigoSedeBase = codigoSedeBase;
        this.estado = estado;
        this.kilometrosRecorridos = kilometrosRecorridos;
        this.cedulaConductor = cedulaConductor;
        this.nombreConductor = nombreConductor;
        this.celularConductor = celularConductor;
        this.correoConductor = correoConductor;
        this.categoriaLicencia = categoriaLicencia;
        pilaDePaquetes = new Stack();
    }

    public String getPlaca() {
        return placa;
    }

    public String getTipoVehiculo() {
        return tipoVehiculo;
    }

    public double getCapacidadKilogramos() {
        return capacidadKilogramos;
    }

    public double getCapacidadMetrosCubicos() {
        return capacidadMetrosCubicos;
    }

    public double getRendimientoKilometrosPorGalon() {
        return rendimientoKilometrosPorGalon;
    }

    public String getCodigoSedeBase() {
        return codigoSedeBase;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public double getKilometrosRecorridos() {
        return kilometrosRecorridos;
    }

    public void setKilometrosRecorridos(double kilometrosRecorridos) {
        this.kilometrosRecorridos = kilometrosRecorridos;
    }

    public String getCedulaConductor() {
        return cedulaConductor;
    }

    public String getNombreConductor() {
        return nombreConductor;
    }

    public String getCelularConductor() {
        return celularConductor;
    }

    public String getCorreoConductor() {
        return correoConductor;
    }

    public String getCategoriaLicencia() {
        return categoriaLicencia;
    }

    public Stack getPilaDePaquetes() {
        return pilaDePaquetes;
    }

    public void setPilaDePaquetes(Stack pilaDePaquetes) {
        this.pilaDePaquetes = pilaDePaquetes;
    }

    @Override
    public String toString() {
        return "Vehiculo{" +
                "placa='" + placa + '\'' +
                ", tipoVehiculo='" + tipoVehiculo + '\'' +
                ", capacidadKilogramos=" + capacidadKilogramos +
                ", capacidadMetrosCubicos=" + capacidadMetrosCubicos +
                ", rendimientoKilometrosPorGalon=" + rendimientoKilometrosPorGalon +
                ", sedeBase='" + codigoSedeBase + '\'' +
                ", estado='" + estado + '\'' +
                ", kilometrosRecorridos=" + kilometrosRecorridos +
                ", conductor='" + nombreConductor + '\'' +
                ", pilaDePaquetes=" + pilaDePaquetes +
                '}';
    }
}
