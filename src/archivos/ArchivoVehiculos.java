package archivos;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import estructuras.List;
import modelos.Vehiculo;

public class ArchivoVehiculos {
    private final String nombreArchivo;

    public ArchivoVehiculos(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }

    public List leer() throws IOException {
        File archivo = new File(nombreArchivo);
        if (!archivo.exists()) {
            archivo.createNewFile();
        }

        List vehiculos = new List();
        try (BufferedReader lector = Files.newBufferedReader(
                archivo.toPath(), StandardCharsets.UTF_8)) {
            String registro;
            int numeroLinea = 0;
            while ((registro = lector.readLine()) != null) {
                numeroLinea++;
                String linea = registro.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }
                vehiculos.AddLast(leerVehiculo(linea, numeroLinea));
            }
        }
        return vehiculos;
    }

    private Vehiculo leerVehiculo(String registro, int numeroLinea)
            throws IOException {
        String[] campos = registro.split(";", -1);
        if (campos.length != 13) {
            throw new IOException(
                    "El registro de la línea " + numeroLinea
                            + " de " + nombreArchivo
                            + " debe tener 13 campos separados por punto y coma.");
        }

        for (int i = 0; i < campos.length; i++) {
            campos[i] = campos[i].trim();
            if (campos[i].isEmpty()) {
                throw new IOException(
                        "Hay un campo vacío en la línea " + numeroLinea
                                + " de " + nombreArchivo + ".");
            }
        }

        try {
            double capacidadKilogramos = Double.parseDouble(campos[2]);
            double capacidadMetrosCubicos = Double.parseDouble(campos[3]);
            double rendimiento = Double.parseDouble(campos[4]);
            double kilometrosRecorridos = Double.parseDouble(campos[7]);
            if (!Double.isFinite(capacidadKilogramos)
                    || !Double.isFinite(capacidadMetrosCubicos)
                    || !Double.isFinite(rendimiento)
                    || !Double.isFinite(kilometrosRecorridos)
                    || capacidadKilogramos <= 0
                    || capacidadMetrosCubicos <= 0
                    || rendimiento <= 0
                    || kilometrosRecorridos < 0) {
                throw new IOException(
                        "Hay capacidades, rendimiento o kilometraje inválidos "
                                + "en la línea " + numeroLinea
                                + " de " + nombreArchivo + ".");
            }

            return new Vehiculo(
                    campos[0],
                    campos[1],
                    capacidadKilogramos,
                    capacidadMetrosCubicos,
                    rendimiento,
                    campos[5],
                    campos[6],
                    kilometrosRecorridos,
                    campos[8],
                    campos[9],
                    campos[10],
                    campos[11],
                    campos[12]);
        } catch (NumberFormatException excepcion) {
            throw new IOException(
                    "Hay un valor numérico inválido en la línea " + numeroLinea
                            + " de " + nombreArchivo + ".");
        }
    }
}
