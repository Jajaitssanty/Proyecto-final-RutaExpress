package archivos;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import estructuras.List;
import estructuras.Node;
import modelos.Cliente;

public class ArchivoClientes {
    private String nombreArchivo;

    public ArchivoClientes(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }

    public void guardar(List clientes) throws IOException {
        BufferedWriter escritor = new BufferedWriter(new FileWriter(nombreArchivo));
        Node auxiliar = clientes.getHead();

        while (auxiliar != null) {
            Cliente cliente = (Cliente) auxiliar.getData();
            escritor.write(cliente.getDocumento() + ";"
                    + cliente.getTipoDeCliente() + ";"
                    + cliente.getNombre() + ";"
                    + cliente.getTelefono() + ";"
                    + cliente.getCorreo() + ";"
                    + cliente.getDireccion() + ";"
                    + cliente.getMunicipio() + ";"
                    + cliente.getFechaDeRegistro() + ";"
                    + obtenerGuias(cliente));
            escritor.newLine();
            auxiliar = auxiliar.getLink();
        }

        escritor.close();
    }

    public List leer() throws IOException {
        File archivo = new File(nombreArchivo);
        if (!archivo.exists()) {
            archivo.createNewFile();
        }

        List clientes = new List();
        BufferedReader lector = new BufferedReader(new FileReader(archivo));
        String registro;
        int numeroLinea = 0;

        try {
            while ((registro = lector.readLine()) != null) {
                numeroLinea++;
                if (registro.trim().isEmpty()) {
                    continue;
                }

                String[] campos = registro.split(";", -1);
                if (campos.length != 9) {
                    throw new IOException(
                            "El registro de la línea " + numeroLinea
                                    + " de " + nombreArchivo + " no tiene 9 campos separados por punto y coma.");
                }

                Cliente cliente = new Cliente(
                        campos[0], campos[1], campos[2], campos[3],
                        campos[4], campos[5], campos[6], campos[7]);
                agregarGuias(cliente, campos[8]);
                clientes.AddLast(cliente);
            }
        } finally {
            lector.close();
        }

        return clientes;
    }

    private String obtenerGuias(Cliente cliente) {
        String guias = "";
        Node auxiliar = cliente.getGuiaDePedidos().getHead();

        while (auxiliar != null) {
            if (!guias.isEmpty()) {
                guias = guias + "|";
            }
            guias = guias + auxiliar.getData();
            auxiliar = auxiliar.getLink();
        }

        return guias;
    }

    private void agregarGuias(Cliente cliente, String guiasGuardadas) {
        if (!guiasGuardadas.isEmpty()) {
            String[] guias = guiasGuardadas.split("\\|");
            for (int i = 0; i < guias.length; i++) {
                cliente.agregarGuia(guias[i]);
            }
        }
    }
}
