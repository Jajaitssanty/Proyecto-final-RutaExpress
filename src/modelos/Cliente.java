package modelos;

import estructuras.List;

public class Cliente {
    private String documento;
    private String tipoDeCliente;
    private String nombre;
    private String telefono;
    private String correo;
    private String direccion;
    private String municipio;
    private String fechaDeRegistro;
    private List guiaDePedidos;

    public Cliente(String documento, String tipoDeCliente, String nombre, String telefono, String correo,
                   String direccion, String municipio, String fechaDeRegistro) {
        this.documento = documento;
        this.tipoDeCliente = tipoDeCliente;
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
        this.direccion = direccion;
        this.fechaDeRegistro = fechaDeRegistro;
        this.municipio = municipio;
        guiaDePedidos = new List();
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getMunicipio() {
        return municipio;
    }

    public void setMunicipio(String municipio) {
        this.municipio = municipio;
    }

    public String getTipoDeCliente() {
        return tipoDeCliente;
    }

    public void setTipoDeCliente(String tipoDeCliente) {
        this.tipoDeCliente = tipoDeCliente;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getFechaDeRegistro() {
        return fechaDeRegistro;
    }

    public void setFechaDeRegistro(String fechaDeRegistro) {
        this.fechaDeRegistro = fechaDeRegistro;
    }

    public List getGuiaDePedidos() {
        return guiaDePedidos;
    }

    public void setGuiaDePedidos(List guiaDePedidos) {
        this.guiaDePedidos = guiaDePedidos;
    }

    public void agregarGuia(String numeroDeGuia) {
        guiaDePedidos.AddLast(numeroDeGuia);
    }

    @Override
    public String toString() {
        return "Cliente{" +
                "documento=" + documento + "\n" +
                ", tipoDeCliente='" + tipoDeCliente + '\n' +
                ", nombre='" + nombre + '\n' +
                ", telefono=" + telefono + "\n" +
                ", correo=" + correo + "\n" +
                ", direccion='" + direccion + '\n' +
                ", municipio='" + municipio + '\n' +
                ", fechaDeRegistro='" + fechaDeRegistro + '\n' +
                ", guiaDePedidos=" + guiaDePedidos +
                '}' + "\n";
    }
}
