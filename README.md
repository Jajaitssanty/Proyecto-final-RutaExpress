# Proyecto-final-RutaExpress
RutaExpress es el proyecto de curso de Estructura de Datos del semestre 2026-2 de la Institución Universitaria de Envigado.

## Requisitos

- Java JDK instalado.
- Java 17 o posterior.
- Cuenta Gmail exclusiva para el proyecto.
- Proyecto de Google Cloud con Gmail API habilitada.
- Ejecutar desde la carpeta principal del proyecto.

## Compilación

```text
.\mvnw.cmd compile
```

## Ejecución

```text
.\mvnw.cmd compile exec:java -Dexec.mainClass=main.Main -Dexec.classpathScope=runtime
```

La interfaz usa cuadros de diálogo `JOptionPane`. El menú principal organiza las operaciones en seis grupos.

## Configuración de Gmail API

1. En [Google Cloud Console](https://console.cloud.google.com/), crea un proyecto y habilita **Gmail API**.
2. Configura la pantalla de consentimiento OAuth como **Externa**, agrega la cuenta Gmail del proyecto como usuario de prueba y permite el alcance `https://www.googleapis.com/auth/gmail.send` si la consola lo solicita.
3. Crea un ID de cliente OAuth de tipo **Aplicación de escritorio** y descarga el JSON.
4. Guarda el archivo descargado como `credentials.json` en la carpeta principal del proyecto. No lo compartas ni lo subas a Git.
5. Copia `correo.properties.example` como `correo.properties`; configura `cuenta` con la misma cuenta Gmail y establece `activo=true` cuando quieras habilitar los envíos.
6. Ejecuta el programa. En el primer envío se abrirá el navegador para autorizar el permiso. Inicia sesión con esa misma cuenta y acepta el permiso de envío. El token se guarda localmente en `tokens/`. Para cambiar de cuenta, elimina esa carpeta y autoriza de nuevo.
7. Para probarlo, usa **Clientes → R1 - Registrar clientes** con datos ficticios y como correo del cliente la cuenta de prueba. Esto registra un cliente de prueba en `clientes.txt`; el correo aceptado queda en `evidencias.txt`.

Mientras la aplicación OAuth esté en modo de prueba, Google puede hacer que el permiso expire a los 7 días; en ese caso, elimina `tokens/` y autoriza de nuevo.

## Archivos principales

- `red.txt`: sedes y vías.
- `clientes.txt`: clientes.
- `vehiculos.txt`: vehículos de ejemplo que se cargan en la flota al iniciar.
- `paquetes.txt`: paquetes y rastreo.
- `correo.properties`: cuenta Gmail y activación de correo.
- `correo.properties.example`: plantilla de configuración.
- `credentials.json`: cliente OAuth descargado de Google Cloud (archivo local, ignorado por Git).
- `tokens/`: credenciales OAuth locales (ignorado por Git).
- `evidencias.txt`: registro de correos aceptados por Gmail API.
- `contexto.md`: decisiones y estado del proyecto.

`vehiculos.txt` usa una línea por vehículo y campos separados por punto y coma. Los conductores y correos del archivo son datos ficticios; reemplaza sus correos por direcciones válidas antes de probar notificaciones al conductor.

Cada correo aceptado por Gmail API se agrega a `evidencias.txt` con fecha, destinatario, asunto y mensaje. El archivo puede contener datos personales; usa datos de prueba y revisa su contenido antes de compartirlo.
