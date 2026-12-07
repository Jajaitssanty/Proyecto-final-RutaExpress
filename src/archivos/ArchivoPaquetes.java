package archivos;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import arbolbinario.BinaryTree;
import estructuras.List;
import estructuras.Node;
import modelos.EventoRastreo;
import modelos.Paquete;

public class ArchivoPaquetes {
    private String nombreArchivo;

    public ArchivoPaquetes(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }

    public void guardar(BinaryTree arbolPaquetes) throws IOException {
        List paquetes = arbolPaquetes.paquetesEnOrden();
        Node auxiliar = paquetes.getHead();

        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(nombreArchivo))) {
            while (auxiliar != null) {
                Paquete paquete = (Paquete) auxiliar.getData();
                escritor.write(paquete.getNumeroDeGuia() + ";"
                        + paquete.getDocumentoRemitente() + ";"
                        + paquete.getNombreDestinatario() + ";"
                        + paquete.getTelefonoDestinatario() + ";"
                        + paquete.getCorreoDestinatario() + ";"
                        + paquete.getDireccionEntrega() + ";"
                        + paquete.getCodigoSedeOrigen() + ";"
                        + paquete.getCodigoSedeDestino() + ";"
                        + paquete.getPesoEnKilogramos() + ";"
                        + paquete.getLargoEnCentimetros() + ";"
                        + paquete.getAnchoEnCentimetros() + ";"
                        + paquete.getAltoEnCentimetros() + ";"
                        + paquete.getValorDeclarado() + ";"
                        + paquete.getTipoDeServicio() + ";"
                        + paquete.isFragil() + ";"
                        + paquete.getFechaDeAdmision() + ";"
                        + paquete.getEstado() + ";"
                        + paquete.getCostoEnvio() + ";"
                        + guardarHistorial(paquete));
                escritor.newLine();
                auxiliar = auxiliar.getLink();
            }
        }
    }

    public List leer() throws IOException {
        File archivo = new File(nombreArchivo);
        if (!archivo.exists()) {
            archivo.createNewFile();
        }

        List paquetes = new List();
        try (BufferedReader lector = new BufferedReader(new FileReader(archivo))) {
            String registro;
            int numeroLinea = 0;
            while ((registro = lector.readLine()) != null) {
                numeroLinea++;
                if (registro.trim().isEmpty()) {
                    continue;
                }
                paquetes.AddLast(leerPaquete(registro, numeroLinea));
            }
        }
        return paquetes;
    }

    private Paquete leerPaquete(String registro, int numeroLinea) throws IOException {
        String[] campos = registro.split(";", -1);
        if (campos.length != 19) {
            throw new IOException(
                    "El registro de la línea " + numeroLinea
                            + " de " + nombreArchivo + " debe tener 19 campos.");
        }

        try {
            Paquete paquete = new Paquete(
                    campos[0],
                    campos[1],
                    campos[2],
                    campos[3],
                    campos[4],
                    campos[5],
                    campos[6],
                    campos[7],
                    Double.parseDouble(campos[8]),
                    Double.parseDouble(campos[9]),
                    Double.parseDouble(campos[10]),
                    Double.parseDouble(campos[11]),
                    Double.parseDouble(campos[12]),
                    campos[13],
                    leerFragilidad(campos[14], numeroLinea),
                    campos[15],
                    campos[16],
                    Double.parseDouble(campos[17]));
            leerHistorial(paquete, campos[18], numeroLinea);
            return paquete;
        } catch (NumberFormatException excepcion) {
            throw new IOException(
                    "Hay un valor numérico inválido en la línea " + numeroLinea
                            + " de " + nombreArchivo + ".");
        }
    }

    private boolean leerFragilidad(String dato, int numeroLinea) throws IOException {
        if (dato.equalsIgnoreCase("true")) {
            return true;
        }
        if (dato.equalsIgnoreCase("false")) {
            return false;
        }
        throw new IOException(
                "El valor de fragilidad de la línea " + numeroLinea + " no es válido.");
    }

    private void leerHistorial(Paquete paquete, String historial, int numeroLinea)
            throws IOException {
        if (historial.isEmpty()) {
            return;
        }

        String[] eventos = historial.split("~", -1);
        for (int i = 0; i < eventos.length; i++) {
            String[] datosEvento = eventos[i].split("\\|", -1);
            if (datosEvento.length != 4) {
                throw new IOException(
                        "Hay un evento de rastreo inválido en la línea " + numeroLinea + ".");
            }
            EventoRastreo evento = new EventoRastreo(
                    datosEvento[0], datosEvento[1], datosEvento[2], datosEvento[3]);
            paquete.agregarEventoRastreo(evento);
        }
    }

    private String guardarHistorial(Paquete paquete) {
        String historial = "";
        Node auxiliar = paquete.getHistorialDeRastreo().getHead();
        while (auxiliar != null) {
            EventoRastreo evento = (EventoRastreo) auxiliar.getData();
            if (!historial.isEmpty()) {
                historial = historial + "~";
            }
            historial = historial + evento.getFechaHora() + "|"
                    + evento.getCodigoSede() + "|"
                    + evento.getDescripcion() + "|"
                    + evento.getResponsable();
            auxiliar = auxiliar.getLink();
        }
        return historial;
    }
}
