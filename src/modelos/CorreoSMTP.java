package modelos;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.GmailScopes;
import com.google.api.services.gmail.model.Message;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

public class CorreoSMTP {
    private static final String NOMBRE_APLICACION = "RutaExpress";
    private static final String ARCHIVO_CREDENCIALES = "credentials.json";
    private static final String DIRECTORIO_TOKENS = "tokens";
    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
    private static final List<String> ALCANCES =
            Collections.singletonList(GmailScopes.GMAIL_SEND);

    private String cuenta;
    private boolean activo;
    private String errorConfiguracion;
    private Gmail servicioGmail;

    public CorreoSMTP(String archivoConfiguracion) {
        leerConfiguracion(archivoConfiguracion);
    }

    private void leerConfiguracion(String archivoConfiguracion) {
        activo = false;
        cuenta = "";

        try (BufferedReader lector = new BufferedReader(new InputStreamReader(
                new FileInputStream(archivoConfiguracion), StandardCharsets.UTF_8))) {
            String linea = lector.readLine();
            while (linea != null) {
                int separador = linea.indexOf('=');
                if (separador > 0) {
                    String clave = linea.substring(0, separador).trim();
                    String valor = linea.substring(separador + 1).trim();
                    if (clave.equalsIgnoreCase("activo")) {
                        activo = valor.equalsIgnoreCase("true");
                    } else if (clave.equalsIgnoreCase("cuenta")) {
                        cuenta = valor;
                    }
                }
                linea = lector.readLine();
            }
        } catch (IOException excepcion) {
            activo = false;
            errorConfiguracion = "No se pudo leer " + archivoConfiguracion + ": "
                    + excepcion.getMessage();
        }
    }

    public String enviar(String destinatario, String asunto, String mensaje) {
        if (errorConfiguracion != null) {
            return errorConfiguracion;
        }
        if (!activo) {
            return "El correo no está habilitado en correo.properties.";
        }
        if (!esCorreoValido(cuenta) || !esCorreoValido(destinatario)) {
            return "Configura una cuenta y un destinatario de correo válidos.";
        }
        if (asunto == null || mensaje == null) {
            return "El asunto y el mensaje no pueden ser nulos.";
        }

        try {
            Gmail gmail = obtenerServicioGmail();
            Message correo = new Message().setRaw(
                    codificarMensajeMIME(destinatario, asunto, mensaje));
            gmail.users().messages().send("me", correo).execute();
        } catch (IOException excepcion) {
            return "No se pudo enviar el correo con Gmail API: "
                    + excepcion.getMessage();
        }

        try {
            guardarEvidencia(destinatario, asunto, mensaje);
        } catch (IOException excepcion) {
            return "El correo fue enviado, pero no se pudo guardar la evidencia: "
                    + excepcion.getMessage();
        }
        return "";
    }

    private Gmail obtenerServicioGmail() throws IOException {
        if (servicioGmail != null) {
            return servicioGmail;
        }

        File archivoCredenciales = new File(ARCHIVO_CREDENCIALES);
        if (!archivoCredenciales.isFile()) {
            throw new FileNotFoundException(
                    "No se encontró credentials.json en la carpeta principal del proyecto.");
        }

        NetHttpTransport transporte = new NetHttpTransport();
        GoogleClientSecrets secretos;
        try (InputStreamReader lector = new InputStreamReader(
                new FileInputStream(archivoCredenciales), StandardCharsets.UTF_8)) {
            secretos = GoogleClientSecrets.load(JSON_FACTORY, lector);
        }

        GoogleAuthorizationCodeFlow flujo = new GoogleAuthorizationCodeFlow.Builder(
                transporte, JSON_FACTORY, secretos, ALCANCES)
                .setDataStoreFactory(
                        new FileDataStoreFactory(new File(DIRECTORIO_TOKENS)))
                .setAccessType("offline")
                .build();
        LocalServerReceiver receptor = new LocalServerReceiver.Builder()
                .setPort(8888)
                .build();
        Credential credencial = new AuthorizationCodeInstalledApp(flujo, receptor)
                .authorize("RutaExpress");

        servicioGmail = new Gmail.Builder(transporte, JSON_FACTORY, credencial)
                .setApplicationName(NOMBRE_APLICACION)
                .build();
        return servicioGmail;
    }

    private String codificarMensajeMIME(
            String destinatario, String asunto, String mensaje) {
        String mensajeNormalizado = mensaje.replace("\r\n", "\n")
                .replace('\r', '\n')
                .replace("\n", "\r\n");
        String cuerpoCodificado = Base64.getMimeEncoder(
                76, "\r\n".getBytes(StandardCharsets.US_ASCII))
                .encodeToString(mensajeNormalizado.getBytes(StandardCharsets.UTF_8));

        String mensajeMIME = "From: <" + cuenta + ">\r\n"
                + "To: <" + destinatario + ">\r\n"
                + "Subject: " + codificarAsunto(asunto) + "\r\n"
                + "MIME-Version: 1.0\r\n"
                + "Content-Type: text/plain; charset=UTF-8\r\n"
                + "Content-Transfer-Encoding: base64\r\n"
                + "\r\n"
                + cuerpoCodificado + "\r\n";
        return Base64.getUrlEncoder().withoutPadding().encodeToString(
                mensajeMIME.getBytes(StandardCharsets.UTF_8));
    }

    private String codificarAsunto(String asunto) {
        String asuntoBase64 = Base64.getEncoder().encodeToString(
                asunto.getBytes(StandardCharsets.UTF_8));
        StringBuilder codificado = new StringBuilder();
        int maximoPorBloque = 52;
        for (int inicio = 0; inicio < asuntoBase64.length(); inicio += maximoPorBloque) {
            int fin = Math.min(inicio + maximoPorBloque, asuntoBase64.length());
            if (inicio > 0) {
                codificado.append("\r\n ");
            }
            codificado.append("=?UTF-8?B?")
                    .append(asuntoBase64, inicio, fin)
                    .append("?=");
        }
        return codificado.toString();
    }

    private boolean esCorreoValido(String correo) {
        if (correo == null || correo.isEmpty()
                || correo.indexOf('\r') >= 0 || correo.indexOf('\n') >= 0
                || correo.indexOf(' ') >= 0) {
            return false;
        }
        int separador = correo.indexOf('@');
        return separador > 0 && separador < correo.length() - 1
                && correo.indexOf('@', separador + 1) < 0;
    }

    private void guardarEvidencia(String destinatario, String asunto, String mensaje)
            throws IOException {
        try (BufferedWriter evidencia = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream("evidencias.txt", true), StandardCharsets.UTF_8))) {
            evidencia.write("Fecha y hora: " + LocalDateTime.now());
            evidencia.newLine();
            evidencia.write("Destinatario: " + destinatario);
            evidencia.newLine();
            evidencia.write("Asunto: " + asunto);
            evidencia.newLine();
            evidencia.write("Mensaje:");
            evidencia.newLine();
            evidencia.write(mensaje);
            evidencia.newLine();
            evidencia.write("----------------------------------------");
            evidencia.newLine();
            evidencia.newLine();
        }
    }
}
