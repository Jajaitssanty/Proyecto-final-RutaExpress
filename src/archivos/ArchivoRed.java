package archivos;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

import grafo.Graph;
import modelos.Sede;
import modelos.Via;

public class ArchivoRed {
    public Graph cargar(String nombreArchivo) throws IOException {
        Graph red = new Graph();
        BufferedReader lector = new BufferedReader(new FileReader(nombreArchivo));
        String linea;
        boolean bloqueSedes = false;
        boolean encontroSedes = false;
        boolean encontroVias = false;
        int numeroLinea = 0;

        try {
            while ((linea = lector.readLine()) != null) {
                numeroLinea++;
                linea = linea.trim();
                if (linea.isEmpty()) {
                    continue;
                }

                if (linea.equalsIgnoreCase("SEDES")) {
                    bloqueSedes = true;
                    encontroSedes = true;
                    continue;
                }
                if (linea.equalsIgnoreCase("VIAS")) {
                    if (!encontroSedes) {
                        throw new IOException("El bloque VIAS aparece antes del bloque SEDES.");
                    }
                    bloqueSedes = false;
                    encontroVias = true;
                    continue;
                }

                String[] campos = linea.split(";", -1);
                if (bloqueSedes) {
                    agregarSede(red, campos, numeroLinea);
                } else if (encontroVias) {
                    agregarVia(red, campos, numeroLinea);
                } else {
                    throw new IOException(
                            "La línea " + numeroLinea + " no pertenece a SEDES ni a VIAS.");
                }
            }
        } finally {
            lector.close();
        }

        if (!encontroSedes || !encontroVias) {
            throw new IOException("El archivo debe tener los bloques SEDES y VIAS.");
        }
        return red;
    }

    private void agregarSede(Graph red, String[] campos, int numeroLinea)
            throws IOException {
        if (campos.length != 8) {
            throw new IOException(
                    "La sede de la línea " + numeroLinea + " debe tener 8 campos.");
        }

        double capacidad;
        try {
            capacidad = Double.parseDouble(campos[5].trim());
        } catch (NumberFormatException excepcion) {
            throw new IOException(
                    "La capacidad de bodega de la línea " + numeroLinea + " no es válida.");
        }
        if (capacidad <= 0) {
            throw new IOException(
                    "La capacidad de bodega de la línea " + numeroLinea + " debe ser mayor que cero.");
        }

        Sede sede = new Sede(
                campos[0].trim(),
                campos[1].trim(),
                campos[2].trim(),
                campos[3].trim(),
                campos[4].trim().toUpperCase(),
                capacidad,
                campos[6].trim(),
                campos[7].trim());
        if (!red.agregarSede(sede)) {
            throw new IOException(
                    "No se pudo agregar la sede de la línea " + numeroLinea
                            + ". Verifique que el código no esté repetido.");
        }
    }

    private void agregarVia(Graph red, String[] campos, int numeroLinea)
            throws IOException {
        if (campos.length != 7) {
            throw new IOException(
                    "La vía de la línea " + numeroLinea + " debe tener 7 campos.");
        }

        double distancia;
        int tiempo;
        double peajes;
        try {
            distancia = Double.parseDouble(campos[2].trim());
            tiempo = Integer.parseInt(campos[3].trim());
            peajes = Double.parseDouble(campos[4].trim());
        } catch (NumberFormatException excepcion) {
            throw new IOException(
                    "Los valores numéricos de la vía en la línea " + numeroLinea + " no son válidos.");
        }

        Via via = new Via(
                campos[0].trim(),
                campos[1].trim(),
                distancia,
                tiempo,
                peajes,
                campos[5].trim().toUpperCase(),
                campos[6].trim().toUpperCase());
        if (!red.agregarVia(via)) {
            throw new IOException(
                    "No se pudo agregar la vía de la línea " + numeroLinea
                            + ". Verifique sus sedes, valores y que no esté duplicada.");
        }
    }
}
