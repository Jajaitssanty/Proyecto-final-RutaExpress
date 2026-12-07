package modelos;

public class SeguimientoPQR {
    private String fechaHora;
    private String funcionario;
    private String anotacion;

    public SeguimientoPQR(String fechaHora, String funcionario,
            String anotacion) {
        this.fechaHora = fechaHora;
        this.funcionario = funcionario;
        this.anotacion = anotacion;
    }

    public String getFechaHora() {
        return fechaHora;
    }

    public String getFuncionario() {
        return funcionario;
    }

    public String getAnotacion() {
        return anotacion;
    }

    @Override
    public String toString() {
        return fechaHora + " - " + funcionario + ": " + anotacion;
    }
}
