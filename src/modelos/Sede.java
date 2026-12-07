package modelos;

import estructuras.Queue;

public class Sede {
    private String codigo;
    private String nombre;
    private String municipio;
    private String direccion;
    private String tipoDeSede;
    private double capacidadBodegaKg;
    private String telefono;
    private String correoCoordinador;
    private Queue paquetesParaDespachar;

    public Sede(String nombre, String tipoDeSede) {
        this("", nombre, "", "", tipoDeSede, 0, "", "");
    }

    public Sede(String codigo, String nombre, String municipio, String direccion,
            String tipoDeSede, double capacidadBodegaKg, String telefono,
            String correoCoordinador) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.municipio = municipio;
        this.direccion = direccion;
        this.tipoDeSede = tipoDeSede;
        this.capacidadBodegaKg = capacidadBodegaKg;
        this.telefono = telefono;
        this.correoCoordinador = correoCoordinador;
        paquetesParaDespachar = new Queue();
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getMunicipio() {
        return municipio;
    }

    public void setMunicipio(String municipio) {
        this.municipio = municipio;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getTipoDeSede() {
        return tipoDeSede;
    }

    public void setTipoDeSede(String tipoDeSede) {
        this.tipoDeSede = tipoDeSede;
    }

    public double getCapacidadBodegaKg() {
        return capacidadBodegaKg;
    }

    public void setCapacidadBodegaKg(double capacidadBodegaKg) {
        this.capacidadBodegaKg = capacidadBodegaKg;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreoCoordinador() {
        return correoCoordinador;
    }

    public void setCorreoCoordinador(String correoCoordinador) {
        this.correoCoordinador = correoCoordinador;
    }

    public Queue getPaquetesParaDespachar() {
        return paquetesParaDespachar;
    }

    public void setPaquetesParaDespachar(Queue paquetesParaDespachar) {
        this.paquetesParaDespachar = paquetesParaDespachar;
    }

    @Override
    public String toString() {
        return "Sede{" +
                "codigo='" + codigo + '\'' +
                ", nombre='" + nombre + '\'' +
                ", municipio='" + municipio + '\'' +
                ", direccion='" + direccion + '\'' +
                ", tipoDeSede='" + tipoDeSede + '\'' +
                ", capacidadBodegaKg=" + capacidadBodegaKg +
                ", telefono='" + telefono + '\'' +
                ", paquetesParaDespachar=" + paquetesParaDespachar +
                '}';
    }
}
