package main;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.awt.Dimension;
import javax.swing.JScrollPane;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;

import archivos.ArchivoClientes;
import archivos.ArchivoPaquetes;
import archivos.ArchivoRed;
import archivos.ArchivoVehiculos;
import arbolternario.ArbolTernario;
import arbolbinario.BinaryTree;
import estructuras.DoubleList;
import estructuras.DoubleNode;
import estructuras.List;
import estructuras.Node;
import estructuras.Queue;
import estructuras.Stack;
import grafo.Graph;
import modelos.Cliente;
import modelos.CorreoSMTP;
import modelos.EventoRastreo;
import modelos.Paquete;
import modelos.Ruta;
import modelos.Sede;
import modelos.PQR;
import modelos.SeguimientoPQR;
import modelos.Vehiculo;
import modelos.Via;

public class Main {
    private static final List clientes = new List();
    private static final BinaryTree arbolPaquetes = new BinaryTree();
    private static final ArbolTernario clientesPorNombre = new ArbolTernario();
    private static final DoubleList flota = new DoubleList();
    private static final Queue pqrPendientes = new Queue();
    private static final List pqrHistorico = new List();
    private static final ArchivoRed archivoRed = new ArchivoRed();
    private static final ArchivoPaquetes archivoPaquetes = new ArchivoPaquetes("paquetes.txt");
    private static final ArchivoVehiculos archivoVehiculos =
            new ArchivoVehiculos("vehiculos.txt");
    private static Graph red = new Graph();
    private static final ArchivoClientes archivoClientes = new ArchivoClientes("clientes.txt");
    private static final CorreoSMTP correo = new CorreoSMTP("correo.properties");

    private static final String[] menu = {
        "Clientes",
        "Paquetes",
        "Flota",
        "Red de sedes",
        "PQR",
        "Reportes",
        "Salir"
    };

    private static final String[][] accionesPorGrupo = {
        {
            "R1 - Registrar clientes",
            "R2 - Buscar clientes por nombre",
            "R3 - Consultar historial del cliente"
        },
        {
            "R4 - Admitir paquete",
            "R5 - Rastrear paquete",
            "R6 - Listar paquetes",
            "R7 - Mostrar estadisticas del arbol",
            "R8 - Ver bodega de una sede"
        },
        {
            "R9 - Registrar vehiculos",
            "R10 - Recorrer la flota",
            "R11 - Cargar vehiculo",
            "R12 - Despachar vehiculo",
            "R13 - Registrar entregas"
        },
        {
            "R14 - Cargar la red inicial",
            "R15 - Registrar sedes y vias",
            "R16 - Cambiar estado de una via",
            "R17 - Mostrar la red",
            "R18 - Consultar la mejor ruta"
        },
        {
            "R19 - Radicar una PQR",
            "R20 - Atender PQR"
        },
        {
            "R21 - Generar informe de la operacion"
        }
    };

    private static final int[][] requerimientosPorGrupo = {
        {1, 2, 3},
        {4, 5, 6, 7, 8},
        {9, 10, 11, 12, 13},
        {14, 15, 16, 17, 18},
        {19, 20},
        {21}
    };

    private Main() {
    }

    public static void main(String[] args) {
        abrir();
    }

    public static void abrir() {
        r1CargarClientes();
        r14CargarRedInicial(false);
        r9CargarVehiculos();
        r5CargarPaquetes();
        JOptionPane.showMessageDialog(
                null,
                "Bienvenido al sistema de gestión de RutaExpress",
                "RutaExpress",
                JOptionPane.INFORMATION_MESSAGE);
        mostrarMenuPrincipal();
    }

    public static void mostrarMenuPrincipal() {
        String opcion;

        do {
            opcion = (String) JOptionPane.showInputDialog(
                    null, "Seleccione", "Menu",
                    JOptionPane.QUESTION_MESSAGE, null, menu, menu[0]);

            if (opcion == null) {
                opcion = "Salir";
            }

            switch (opcion) {
                case "Clientes" -> mostrarMenuAcciones(0);
                case "Paquetes" -> mostrarMenuAcciones(1);
                case "Flota" -> mostrarMenuAcciones(2);
                case "Red de sedes" -> mostrarMenuAcciones(3);
                case "PQR" -> mostrarMenuAcciones(4);
                case "Reportes" -> mostrarMenuAcciones(5);
                case "Salir" -> {
                }
                default -> JOptionPane.showMessageDialog(null, "Opcion invalida");
            }
        } while (!opcion.equals("Salir"));
    }

    private static void mostrarMenuAcciones(int grupo) {
        String accion = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione una operación:",
                "Menu",
                JOptionPane.QUESTION_MESSAGE,
                null,
                accionesPorGrupo[grupo],
                accionesPorGrupo[grupo][0]);

        if (accion == null) {
            return;
        }

        for (int i = 0; i < accionesPorGrupo[grupo].length; i++) {
            if (accion.equals(accionesPorGrupo[grupo][i])) {
                abrirRequerimiento(requerimientosPorGrupo[grupo][i]);
            }
        }
    }

    public static void abrirRequerimiento(int requerimiento) {
        if (requerimiento == 1) {
            r1RegistrarCliente();
        } else if (requerimiento == 2) {
            r2BuscarClientesPorPrefijo();
        } else if (requerimiento == 3) {
            r3ConsultarHistorialCliente();
        } else if (requerimiento == 4) {
            r4AdmitirPaquete();
        } else if (requerimiento == 5) {
            r5RastrearPaquete();
        } else if (requerimiento == 6) {
            r6ListarPaquetes();
        } else if (requerimiento == 7) {
            r7MostrarEstadisticasArbol();
        } else if (requerimiento == 8) {
            r8VerBodegaSede();
        } else if (requerimiento == 9) {
            r9RegistrarVehiculo();
        } else if (requerimiento == 10) {
            r10RecorrerFlota();
        } else if (requerimiento == 11) {
            r11CargarVehiculo();
        } else if (requerimiento == 12) {
            r12DespacharVehiculo();
        } else if (requerimiento == 13) {
            r13RegistrarEntregas();
        } else if (requerimiento == 19) {
            r19RadicarPqr();
        } else if (requerimiento == 20) {
            r20AtenderPqr();
        } else if (requerimiento == 21) {
            r21GenerarInforme();
        } else if (requerimiento == 14) {
            r14CargarRedInicial(true);
        } else if (requerimiento == 15) {
            r15GestionarSedes();
        } else if (requerimiento == 16) {
            r16CambiarEstadoVia();
        } else if (requerimiento == 17) {
            r17MostrarRed();
        } else if (requerimiento == 18) {
            r18ConsultarMejorRuta();
        } else {
            JOptionPane.showMessageDialog(
                    null,
                    "Requerimiento R" + requerimiento
                            + "\nEsta funcionalidad está pendiente de implementación.",
                    "RutaExpress",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private static void r1RegistrarCliente() {
        String documento = JOptionPane.showInputDialog(
                null, "Documento del cliente:", "R1 - Registrar cliente",
                JOptionPane.QUESTION_MESSAGE);
        if (documento == null) {
            return;
        }

        String[] tipos = {"Estándar", "Premium"};
        String tipo = (String) JOptionPane.showInputDialog(
                null,
                "Tipo de cliente:",
                "R1 - Registrar cliente",
                JOptionPane.QUESTION_MESSAGE,
                null,
                tipos,
                tipos[0]);
        if (tipo == null) {
            return;
        }

        String nombre = JOptionPane.showInputDialog(
                null, "Nombre del cliente:", "R1 - Registrar cliente",
                JOptionPane.QUESTION_MESSAGE);
        if (nombre == null) {
            return;
        }

        String telefono = JOptionPane.showInputDialog(
                null, "Teléfono:", "R1 - Registrar cliente",
                JOptionPane.QUESTION_MESSAGE);
        if (telefono == null) {
            return;
        }

        String correoElectronico = JOptionPane.showInputDialog(
                null, "Correo electrónico:", "R1 - Registrar cliente",
                JOptionPane.QUESTION_MESSAGE);
        if (correoElectronico == null) {
            return;
        }

        String direccion = JOptionPane.showInputDialog(
                null, "Dirección:", "R1 - Registrar cliente",
                JOptionPane.QUESTION_MESSAGE);
        if (direccion == null) {
            return;
        }

        String municipio = JOptionPane.showInputDialog(
                null, "Municipio:", "R1 - Registrar cliente",
                JOptionPane.QUESTION_MESSAGE);
        if (municipio == null) {
            return;
        }

        documento = documento.trim();
        tipo = tipo.trim();
        nombre = nombre.trim();
        telefono = telefono.trim();
        correoElectronico = correoElectronico.trim();
        direccion = direccion.trim();
        municipio = municipio.trim();

        if (documento.isEmpty() || nombre.isEmpty() || telefono.isEmpty()
                || correoElectronico.isEmpty() || direccion.isEmpty()
                || municipio.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null, "Complete todos los datos.", "R1 - Registrar cliente",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (clientes.buscarClientePorDocumento(documento) != null) {
            JOptionPane.showMessageDialog(
                    null, "El documento ya está registrado.",
                    "R1 - Registrar cliente",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (correoElectronico.indexOf('@') < 1) {
            JOptionPane.showMessageDialog(
                    null, "Ingrese un correo electrónico válido.",
                    "R1 - Registrar cliente",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String fecha = LocalDate.now().toString();
        Cliente nuevoCliente = new Cliente(
                documento, tipo, nombre, telefono, correoElectronico,
                direccion, municipio, fecha);

        clientes.AddLast(nuevoCliente);
        clientesPorNombre.agregarCliente(nuevoCliente);

        String errorArchivo = "";
        try {
            archivoClientes.guardar(clientes);
        } catch (java.io.IOException excepcion) {
            errorArchivo = "No se pudo guardar el cliente en clientes.txt: "
                    + excepcion.getMessage();
        }

        String mensaje = "Hola " + nombre + ",\n\n"
                + "Tu registro en RutaExpress fue realizado correctamente.\n"
                + "Documento: " + documento + "\n"
                + "Tipo de cliente: " + tipo + "\n"
                + "Fecha de registro: " + fecha + "\n\n"
                + "RutaExpress";

        String resultadoCorreo = correo.enviar(
                correoElectronico,
                "Bienvenido a RutaExpress",
                mensaje);

        if (resultadoCorreo.isEmpty() && errorArchivo.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null,
                    "Cliente registrado en clientes.txt y correo de bienvenida enviado.",
                    "R1 - Registrar cliente",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            String aviso = "Cliente registrado en memoria.";
            if (!errorArchivo.isEmpty()) {
                aviso = aviso + "\n" + errorArchivo;
            }
            if (!resultadoCorreo.isEmpty()) {
                aviso = aviso + "\n" + resultadoCorreo;
            }
            JOptionPane.showMessageDialog(
                    null, aviso + "\nLa operación continúa.",
                    "R1 - Registrar cliente",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private static void r1CargarClientes() {
        try {
            List clientesGuardados = archivoClientes.leer();
            Node auxiliar = clientesGuardados.getHead();

            while (auxiliar != null) {
                Cliente cliente = (Cliente) auxiliar.getData();
                if (clientes.buscarClientePorDocumento(cliente.getDocumento()) != null) {
                    throw new java.io.IOException(
                            "El documento " + cliente.getDocumento()
                                    + " aparece más de una vez en clientes.txt.");
                }
                clientes.AddLast(cliente);
                clientesPorNombre.agregarCliente(cliente);
                auxiliar = auxiliar.getLink();
            }
        } catch (java.io.IOException excepcion) {
            JOptionPane.showMessageDialog(
                    null,
                    "No se pudieron cargar los clientes de clientes.txt.\n"
                            + excepcion.getMessage(),
                    "Error al cargar clientes",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void r2BuscarClientesPorPrefijo() {
        String prefijo = JOptionPane.showInputDialog(
                null,
                "Escriba las primeras letras del nombre:",
                "R2 - Buscar clientes",
                JOptionPane.QUESTION_MESSAGE);

        if (prefijo == null) {
            return;
        }

        prefijo = prefijo.trim();
        if (prefijo.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null,
                    "Escriba al menos una letra.",
                    "R2 - Buscar clientes",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        List clientesEncontrados = clientesPorNombre.buscarPorPrefijo(prefijo);
        if (clientesEncontrados.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null,
                    "No se encontraron clientes que comiencen con \"" + prefijo + "\".",
                    "R2 - Buscar clientes",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String textoClientes = "";
        Node auxiliar = clientesEncontrados.getHead();
        while (auxiliar != null) {
            Cliente cliente = (Cliente) auxiliar.getData();
            textoClientes = textoClientes + cliente.toString() + "\n";
            auxiliar = auxiliar.getLink();
        }

        mostrarDialogoDesplazable(
                textoClientes, "Clientes encontrados", JOptionPane.INFORMATION_MESSAGE);
    }

    private static void r3ConsultarHistorialCliente() {
        String documento = JOptionPane.showInputDialog(
                null,
                "Documento del cliente:",
                "R3 - Consultar historial",
                JOptionPane.QUESTION_MESSAGE);

        if (documento == null) {
            return;
        }

        documento = documento.trim();
        if (documento.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null,
                    "Ingrese el documento del cliente.",
                    "R3 - Consultar historial",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Node nodoCliente = clientes.buscarClientePorDocumento(documento);
        if (nodoCliente == null) {
            JOptionPane.showMessageDialog(
                    null,
                    "No existe un cliente con el documento \"" + documento + "\".",
                    "R3 - Consultar historial",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Cliente cliente = (Cliente) nodoCliente.getData();
        String texto = "Datos del cliente\n"
                + "Documento: " + cliente.getDocumento() + "\n"
                + "Tipo: " + cliente.getTipoDeCliente() + "\n"
                + "Nombre: " + cliente.getNombre() + "\n"
                + "Teléfono: " + cliente.getTelefono() + "\n"
                + "Correo: " + cliente.getCorreo() + "\n"
                + "Dirección: " + cliente.getDireccion() + "\n"
                + "Municipio: " + cliente.getMunicipio() + "\n"
                + "Fecha de registro: " + cliente.getFechaDeRegistro() + "\n\n"
                + "Envios del cliente\n";

        double totalPagado = 0;
        List guias = cliente.getGuiaDePedidos();
        if (guias.isEmpty()) {
            texto = texto + "El cliente aún no tiene envíos registrados.";
        } else {
            Node guiaAuxiliar = guias.getHead();
            for (int numeroEnvio = 1; numeroEnvio <= guias.Size(); numeroEnvio++) {
                String numeroDeGuia = (String) guiaAuxiliar.getData();
                Paquete paquete = arbolPaquetes.buscarPaquete(numeroDeGuia);

                texto = texto + numeroEnvio + ". Guía: " + numeroDeGuia + "\n";
                if (paquete == null) {
                    texto = texto + "   Estado: información pendiente\n"
                            + "   Costo: información pendiente\n";
                } else {
                    String estado = paquete.estaVencido(LocalDate.now())
                            ? "Vencido" : paquete.getEstado();
                    texto = texto + "   Estado: " + estado + "\n"
                            + "   Costo: $" + String.format("%.0f", paquete.getCostoEnvio()) + "\n";
                    totalPagado = totalPagado + paquete.getCostoEnvio();
                }
                texto = texto + "\n";

                guiaAuxiliar = guiaAuxiliar.getLink();
            }
        }

        texto = texto + "\nTotal pagado: $" + String.format("%.1f", totalPagado);

        mostrarDialogoDesplazable(
                texto, "R3 - Historial del cliente", JOptionPane.INFORMATION_MESSAGE);
    }

    private static void r5RastrearPaquete() {
        String numeroDeGuia = pedirTexto(
                "Número de guía de 9 dígitos:", "R5 - Rastrear paquete");
        if (numeroDeGuia == null) {
            return;
        }

        if (!r5EsGuiaValida(numeroDeGuia)) {
            JOptionPane.showMessageDialog(
                    null, "La guía debe tener exactamente 9 dígitos.",
                    "R5 - Rastrear paquete", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Paquete paquete = arbolPaquetes.buscarPaquete(numeroDeGuia);
        if (paquete == null) {
            JOptionPane.showMessageDialog(
                    null, "No se encontró un paquete con la guía " + numeroDeGuia + ".",
                    "R5 - Rastrear paquete", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        boolean vencido = paquete.estaVencido(LocalDate.now());
        String estado = paquete.getEstado();
        if (vencido) {
            estado = "Vencido (último estado: " + paquete.getEstado() + ")";
        }

        String texto = "Datos del paquete\n"
                + "Guía: " + paquete.getNumeroDeGuia() + "\n"
                + "Documento del remitente: " + paquete.getDocumentoRemitente() + "\n"
                + "Destinatario: " + paquete.getNombreDestinatario() + "\n"
                + "Teléfono del destinatario: " + paquete.getTelefonoDestinatario() + "\n"
                + "Correo del destinatario: " + paquete.getCorreoDestinatario() + "\n"
                + "Dirección de entrega: " + paquete.getDireccionEntrega() + "\n"
                + "Sede de origen: " + paquete.getCodigoSedeOrigen() + "\n"
                + "Sede de destino: " + paquete.getCodigoSedeDestino() + "\n"
                + "Peso real: " + String.format("%.2f", paquete.getPesoEnKilogramos()) + " kg\n"
                + "Peso volumétrico: " + String.format("%.2f", paquete.getPesoVolumetrico()) + " kg\n"
                + "Peso facturable: " + String.format("%.2f", paquete.getPesoFacturable()) + " kg\n"
                + "Dimensiones: " + paquete.getLargoEnCentimetros() + " x "
                + paquete.getAnchoEnCentimetros() + " x "
                + paquete.getAltoEnCentimetros() + " cm\n"
                + "Valor declarado: $" + String.format("%.0f", paquete.getValorDeclarado()) + "\n"
                + "Servicio: " + paquete.getTipoDeServicio() + "\n"
                + "Frágil: " + (paquete.isFragil() ? "Sí" : "No") + "\n"
                + "Fecha de admisión: " + paquete.getFechaDeAdmision() + "\n"
                + "Fecha máxima de entrega: " + paquete.getFechaMaximaEntrega() + "\n"
                + "Estado: " + estado + "\n"
                + "Costo de envío: $" + String.format("%.0f", paquete.getCostoEnvio())
                + "\n\nHistorial de rastreo (orden cronológico)\n";

        List historial = paquete.getHistorialDeRastreo();
        if (historial.isEmpty()) {
            texto = texto + "El paquete aún no tiene eventos de rastreo.";
        } else {
            Node eventoAuxiliar = historial.getHead();
            int numeroEvento = 1;
            while (eventoAuxiliar != null) {
                texto = texto + numeroEvento + ". " + eventoAuxiliar.getData() + "\n\n";
                numeroEvento++;
                eventoAuxiliar = eventoAuxiliar.getLink();
            }
        }

        mostrarDialogoDesplazable(
                texto, "R5 - Rastrear paquete",
                vencido ? JOptionPane.WARNING_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
    }

    private static void r6ListarPaquetes() {
        if (arbolPaquetes.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null,
                    "No hay paquetes registrados.",
                    "R6 - Listar paquetes",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String[] estados = {
            "Todos",
            "Admitido",
            "En ruta",
            "Entregado",
            "Devuelto",
            "Vencido"
        };

        String estadoSeleccionado = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione el estado que desea consultar:",
                "R6 - Listar paquetes",
                JOptionPane.QUESTION_MESSAGE,
                null,
                estados,
                estados[0]);

        if (estadoSeleccionado == null) {
            return;
        }

        List paquetesOrdenados = arbolPaquetes.paquetesEnOrden();
        String texto = "Paquetes registrados (menor a mayor guía)\n";
        if (!estadoSeleccionado.equals("Todos")) {
            texto = texto + "Filtro: " + estadoSeleccionado + "\n";
        }
        texto = texto + "\n";

        int cantidad = 0;
        Node auxiliar = paquetesOrdenados.getHead();
        while (auxiliar != null) {
            Paquete paquete = (Paquete) auxiliar.getData();
            boolean cumpleFiltro = r6CumpleFiltro(
                    paquete, estadoSeleccionado);

            if (cumpleFiltro) {
                String estadoMostrar = paquete.getEstado();
                if (paquete.estaVencido(LocalDate.now())) {
                    estadoMostrar = "Vencido (último estado: "
                            + paquete.getEstado() + ")";
                }

                texto = texto
                        + "Guía: " + paquete.getNumeroDeGuia() + "\n"
                        + "Destinatario: " + paquete.getNombreDestinatario() + "\n"
                        + "Origen: " + paquete.getCodigoSedeOrigen()
                        + "  Destino: " + paquete.getCodigoSedeDestino() + "\n"
                        + "Servicio: " + paquete.getTipoDeServicio()
                        + "  Peso: "
                        + String.format("%.2f", paquete.getPesoFacturable())
                        + " kg\n"
                        + "Estado: " + estadoMostrar
                        + "  Costo: $"
                        + String.format("%.0f", paquete.getCostoEnvio()) + "\n\n";
                cantidad++;
            }

            auxiliar = auxiliar.getLink();
        }

        if (cantidad == 0) {
            texto = texto + "No se encontraron paquetes con ese estado.";
        } else {
            texto = texto + "Total mostrado: " + cantidad;
        }

        mostrarDialogoDesplazable(
                texto, "R6 - Listar paquetes",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private static boolean r6CumpleFiltro(
            Paquete paquete, String estadoSeleccionado) {
        if (estadoSeleccionado.equals("Todos")) {
            return true;
        }
        if (estadoSeleccionado.equals("Vencido")) {
            return paquete.estaVencido(LocalDate.now());
        }
        return paquete.getEstado().equalsIgnoreCase(estadoSeleccionado);
    }

    private static void r7MostrarEstadisticasArbol() {
        if (arbolPaquetes.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null,
                    "No hay paquetes registrados.",
                    "R7 - Estadísticas del árbol",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String texto = "Estadísticas del árbol de paquetes\n\n"
                + "Cantidad de paquetes: "
                + arbolPaquetes.cantidadPaquetes() + "\n"
                + "Altura del árbol: "
                + arbolPaquetes.alturaArbol() + "\n"
                + "Guía menor: "
                + arbolPaquetes.guiaMenor() + "\n"
                + "Guía mayor: "
                + arbolPaquetes.guiaMayor() + "\n"
                + "Cantidad de hojas: "
                + arbolPaquetes.cantidadHojas();

        JOptionPane.showMessageDialog(
                null,
                texto,
                "R7 - Estadísticas del árbol",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private static void r9CargarVehiculos() {
        try {
            List vehiculos = archivoVehiculos.leer();
            Set<String> placas = new HashSet<>();
            Node auxiliar = vehiculos.getHead();
            while (auxiliar != null) {
                Vehiculo vehiculo = (Vehiculo) auxiliar.getData();
                String placa = vehiculo.getPlaca().toUpperCase();
                if (red.buscarSedePorCodigo(vehiculo.getCodigoSedeBase()) == null) {
                    throw new java.io.IOException(
                            "La sede base de la placa " + placa
                                    + " no existe en red.txt.");
                }
                if (!placas.add(placa)
                        || r9BuscarVehiculoPorPlaca(placa) != null) {
                    throw new java.io.IOException(
                            "La placa " + placa
                                    + " está repetida en la flota.");
                }
                auxiliar = auxiliar.getLink();
            }

            auxiliar = vehiculos.getHead();
            while (auxiliar != null) {
                r9AgregarVehiculoOrdenado((Vehiculo) auxiliar.getData());
                auxiliar = auxiliar.getLink();
            }
        } catch (java.io.IOException excepcion) {
            JOptionPane.showMessageDialog(
                    null,
                    "No se pudo cargar vehiculos.txt.\n" + excepcion.getMessage(),
                    "R9 - Cargar flota",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void r9RegistrarVehiculo() {
        if (red.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null,
                    "Primero debe cargar la red de sedes.",
                    "R9 - Registrar vehículo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String placa = pedirTexto(
                "Placa del vehículo:",
                "R9 - Registrar vehículo");
        if (placa == null) {
            return;
        }
        placa = placa.trim().toUpperCase();
        if (placa.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null,
                    "La placa no puede quedar vacía.",
                    "R9 - Registrar vehículo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (r9BuscarVehiculoPorPlaca(placa) != null) {
            JOptionPane.showMessageDialog(
                    null,
                    "Ya existe un vehículo con la placa " + placa + ".",
                    "R9 - Registrar vehículo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String[] tipos = {"Moto", "Furgón", "Camión"};
        String tipoVehiculo = (String) JOptionPane.showInputDialog(
                null,
                "Tipo de vehículo:",
                "R9 - Registrar vehículo",
                JOptionPane.QUESTION_MESSAGE,
                null,
                tipos,
                tipos[0]);
        if (tipoVehiculo == null) {
            return;
        }

        String capacidadKgTexto = pedirTexto(
                "Capacidad en kilogramos:",
                "R9 - Registrar vehículo");
        String capacidadVolumenTexto = pedirTexto(
                "Capacidad en metros cúbicos:",
                "R9 - Registrar vehículo");
        String rendimientoTexto = pedirTexto(
                "Rendimiento en kilómetros por galón:",
                "R9 - Registrar vehículo");
        if (capacidadKgTexto == null || capacidadVolumenTexto == null
                || rendimientoTexto == null) {
            return;
        }

        double capacidadKg;
        double capacidadVolumen;
        double rendimiento;
        try {
            capacidadKg = Double.parseDouble(capacidadKgTexto.trim());
            capacidadVolumen = Double.parseDouble(capacidadVolumenTexto.trim());
            rendimiento = Double.parseDouble(rendimientoTexto.trim());
        } catch (NumberFormatException excepcion) {
            JOptionPane.showMessageDialog(
                    null,
                    "La capacidad y el rendimiento deben ser números válidos.",
                    "R9 - Registrar vehículo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (capacidadKg <= 0 || capacidadVolumen <= 0 || rendimiento <= 0) {
            JOptionPane.showMessageDialog(
                    null,
                    "La capacidad y el rendimiento deben ser mayores que cero.",
                    "R9 - Registrar vehículo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int cantidadSedes = red.getVertices().Size();
        Sede[] sedes = new Sede[cantidadSedes];
        String[] opcionesSedes = new String[cantidadSedes];
        Node sedeAuxiliar = red.getVertices().getHead();
        int posicion = 0;
        while (sedeAuxiliar != null) {
            grafo.Vertex vertice = (grafo.Vertex) sedeAuxiliar.getData();
            Sede sede = (Sede) vertice.getData();
            sedes[posicion] = sede;
            opcionesSedes[posicion] = sede.getCodigo()
                    + " - " + sede.getNombre();
            posicion++;
            sedeAuxiliar = sedeAuxiliar.getLink();
        }

        String opcionSede = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione la sede base:",
                "R9 - Registrar vehículo",
                JOptionPane.QUESTION_MESSAGE,
                null,
                opcionesSedes,
                opcionesSedes[0]);
        if (opcionSede == null) {
            return;
        }

        Sede sedeBase = null;
        for (int i = 0; i < opcionesSedes.length; i++) {
            if (opcionSede.equals(opcionesSedes[i])) {
                sedeBase = sedes[i];
            }
        }

        String[] estados = {"Disponible", "En ruta", "En mantenimiento"};
        String estado = (String) JOptionPane.showInputDialog(
                null,
                "Estado inicial:",
                "R9 - Registrar vehículo",
                JOptionPane.QUESTION_MESSAGE,
                null,
                estados,
                estados[0]);
        if (estado == null) {
            return;
        }

        String cedulaConductor = pedirTexto(
                "Cédula del conductor:",
                "R9 - Registrar vehículo");
        String nombreConductor = pedirTexto(
                "Nombre del conductor:",
                "R9 - Registrar vehículo");
        String celularConductor = pedirTexto(
                "Celular del conductor:",
                "R9 - Registrar vehículo");
        String correoConductor = pedirTexto(
                "Correo del conductor:",
                "R9 - Registrar vehículo");
        if (cedulaConductor == null || nombreConductor == null
                || celularConductor == null || correoConductor == null) {
            return;
        }

        String[] categorias = {"A1", "A2", "B1", "B2", "B3", "C1", "C2", "C3"};
        String categoriaLicencia = (String) JOptionPane.showInputDialog(
                null,
                "Categoría de licencia:",
                "R9 - Registrar vehículo",
                JOptionPane.QUESTION_MESSAGE,
                null,
                categorias,
                categorias[0]);
        if (categoriaLicencia == null) {
            return;
        }

        Vehiculo vehiculo = new Vehiculo(
                placa,
                tipoVehiculo,
                capacidadKg,
                capacidadVolumen,
                rendimiento,
                sedeBase.getCodigo(),
                estado,
                0,
                cedulaConductor.trim(),
                nombreConductor.trim(),
                celularConductor.trim(),
                correoConductor.trim(),
                categoriaLicencia);
        r9AgregarVehiculoOrdenado(vehiculo);

        JOptionPane.showMessageDialog(
                null,
                "Vehículo registrado correctamente.\n\n"
                        + "Placa: " + vehiculo.getPlaca() + "\n"
                        + "Tipo: " + vehiculo.getTipoVehiculo() + "\n"
                        + "Sede base: " + sedeBase.getCodigo() + "\n"
                        + "Conductor: " + vehiculo.getNombreConductor(),
                "R9 - Vehículo registrado",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private static Vehiculo r9BuscarVehiculoPorPlaca(String placa) {
        DoubleNode auxiliar = flota.getHead();
        while (auxiliar != null) {
            Vehiculo vehiculo = (Vehiculo) auxiliar.getData();
            if (vehiculo.getPlaca().equalsIgnoreCase(placa.trim())) {
                return vehiculo;
            }
            auxiliar = auxiliar.getNext();
        }
        return null;
    }

    private static void r9AgregarVehiculoOrdenado(Vehiculo vehiculo) {
        if (flota.isEmpty()) {
            flota.AddFirst(vehiculo);
            return;
        }

        DoubleNode auxiliar = flota.getHead();
        int posicion = 1;
        while (auxiliar != null) {
            Vehiculo existente = (Vehiculo) auxiliar.getData();
            if (vehiculo.getPlaca().compareToIgnoreCase(
                    existente.getPlaca()) < 0) {
                flota.AddPos(vehiculo, posicion);
                return;
            }
            auxiliar = auxiliar.getNext();
            posicion++;
        }
        flota.AddLast(vehiculo);
    }

    private static void r10RecorrerFlota() {
        if (flota.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null,
                    "No hay vehículos registrados en la flota.",
                    "R10 - Recorrer la flota",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String[] tiposFiltro = {
            "Todos los vehículos",
            "Filtrar por sede base",
            "Filtrar por estado"
        };
        String tipoFiltro = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione cómo desea recorrer la flota:",
                "R10 - Recorrer la flota",
                JOptionPane.QUESTION_MESSAGE,
                null,
                tiposFiltro,
                tiposFiltro[0]);
        if (tipoFiltro == null) {
            return;
        }

        String sedeFiltro = "";
        String estadoFiltro = "";

        if (tipoFiltro.equals("Filtrar por sede base")) {
            if (red.isEmpty()) {
                JOptionPane.showMessageDialog(
                        null,
                        "No hay sedes registradas.",
                        "R10 - Recorrer la flota",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            int cantidadSedes = red.getVertices().Size();
            Sede[] sedes = new Sede[cantidadSedes];
            String[] opcionesSedes = new String[cantidadSedes];
            Node sedeAuxiliar = red.getVertices().getHead();
            int posicion = 0;
            while (sedeAuxiliar != null) {
                grafo.Vertex vertice = (grafo.Vertex) sedeAuxiliar.getData();
                Sede sede = (Sede) vertice.getData();
                sedes[posicion] = sede;
                opcionesSedes[posicion] = sede.getCodigo()
                        + " - " + sede.getNombre();
                posicion++;
                sedeAuxiliar = sedeAuxiliar.getLink();
            }

            String opcionSede = (String) JOptionPane.showInputDialog(
                    null,
                    "Seleccione la sede base:",
                    "R10 - Recorrer la flota",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    opcionesSedes,
                    opcionesSedes[0]);
            if (opcionSede == null) {
                return;
            }
            for (int i = 0; i < opcionesSedes.length; i++) {
                if (opcionSede.equals(opcionesSedes[i])) {
                    sedeFiltro = sedes[i].getCodigo();
                }
            }
        }

        if (tipoFiltro.equals("Filtrar por estado")) {
            String[] estados = {
                "Disponible",
                "En ruta",
                "En mantenimiento"
            };
            estadoFiltro = (String) JOptionPane.showInputDialog(
                    null,
                    "Seleccione el estado:",
                    "R10 - Recorrer la flota",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    estados,
                    estados[0]);
            if (estadoFiltro == null) {
                return;
            }
        }

        StringBuilder texto = new StringBuilder();
        int cantidadVehiculos = 0;
        DoubleNode actual = flota.getHead();
        while (actual != null) {
            Vehiculo vehiculo = (Vehiculo) actual.getData();
            if (r10VehiculoCumpleFiltro(
                    vehiculo, tipoFiltro, sedeFiltro, estadoFiltro)) {
                if (cantidadVehiculos > 0) {
                    texto.append("\n----------------------------------------\n\n");
                }
                texto.append("Placa: ").append(vehiculo.getPlaca()).append("\n")
                        .append("Tipo: ").append(vehiculo.getTipoVehiculo()).append("\n")
                        .append("Capacidad: ")
                        .append(String.format(
                                "%.2f", vehiculo.getCapacidadKilogramos()))
                        .append(" kg\n")
                        .append("Volumen: ")
                        .append(String.format(
                                "%.2f", vehiculo.getCapacidadMetrosCubicos()))
                        .append(" m³\n")
                        .append("Rendimiento: ")
                        .append(String.format(
                                "%.2f",
                                vehiculo.getRendimientoKilometrosPorGalon()))
                        .append(" km/galón\n")
                        .append("Sede base: ")
                        .append(vehiculo.getCodigoSedeBase()).append("\n")
                        .append("Estado: ").append(vehiculo.getEstado()).append("\n")
                        .append("Kilómetros recorridos: ")
                        .append(String.format(
                                "%.2f", vehiculo.getKilometrosRecorridos()))
                        .append("\n\nConductor\n")
                        .append("Cédula: ")
                        .append(vehiculo.getCedulaConductor()).append("\n")
                        .append("Nombre: ")
                        .append(vehiculo.getNombreConductor()).append("\n")
                        .append("Celular: ")
                        .append(vehiculo.getCelularConductor()).append("\n")
                        .append("Correo: ")
                        .append(vehiculo.getCorreoConductor()).append("\n")
                        .append("Licencia: ")
                        .append(vehiculo.getCategoriaLicencia());
                cantidadVehiculos++;
            }
            actual = actual.getNext();
        }

        if (cantidadVehiculos == 0) {
            JOptionPane.showMessageDialog(
                    null,
                    "No hay vehículos que coincidan con el filtro seleccionado.",
                    "R10 - Recorrer la flota",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        mostrarDialogoDesplazable(
                texto.toString(),
                "R10 - Recorrer la flota",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private static boolean r10VehiculoCumpleFiltro(
            Vehiculo vehiculo, String tipoFiltro,
            String sedeFiltro, String estadoFiltro) {
        if (tipoFiltro.equals("Todos los vehículos")) {
            return true;
        }
        if (tipoFiltro.equals("Filtrar por sede base")) {
            return vehiculo.getCodigoSedeBase().equalsIgnoreCase(sedeFiltro);
        }
        if (tipoFiltro.equals("Filtrar por estado")) {
            return vehiculo.getEstado().equalsIgnoreCase(estadoFiltro);
        }
        return false;
    }

    private static void r11CargarVehiculo() {
        if (flota.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null,
                    "No hay vehículos registrados en la flota.",
                    "R11 - Cargar vehículo",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if (red.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null,
                    "No hay sedes registradas.",
                    "R11 - Cargar vehículo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int cantidadVehiculos = 0;
        DoubleNode auxiliarVehiculo = flota.getHead();
        while (auxiliarVehiculo != null) {
            Vehiculo vehiculo = (Vehiculo) auxiliarVehiculo.getData();
            if (vehiculo.getEstado().equalsIgnoreCase("Disponible")) {
                cantidadVehiculos++;
            }
            auxiliarVehiculo = auxiliarVehiculo.getNext();
        }

        if (cantidadVehiculos == 0) {
            JOptionPane.showMessageDialog(
                    null,
                    "No hay vehículos disponibles.",
                    "R11 - Cargar vehículo",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Vehiculo[] vehiculosDisponibles = new Vehiculo[cantidadVehiculos];
        String[] opcionesVehiculos = new String[cantidadVehiculos];
        int posicionVehiculo = 0;
        auxiliarVehiculo = flota.getHead();
        while (auxiliarVehiculo != null) {
            Vehiculo vehiculo = (Vehiculo) auxiliarVehiculo.getData();
            if (vehiculo.getEstado().equalsIgnoreCase("Disponible")) {
                vehiculosDisponibles[posicionVehiculo] = vehiculo;
                opcionesVehiculos[posicionVehiculo] = vehiculo.getPlaca()
                        + " - " + vehiculo.getTipoVehiculo()
                        + " - Base " + vehiculo.getCodigoSedeBase();
                posicionVehiculo++;
            }
            auxiliarVehiculo = auxiliarVehiculo.getNext();
        }

        String opcionVehiculo = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione el vehículo disponible:",
                "R11 - Cargar vehículo",
                JOptionPane.QUESTION_MESSAGE,
                null,
                opcionesVehiculos,
                opcionesVehiculos[0]);
        if (opcionVehiculo == null) {
            return;
        }

        Vehiculo vehiculo = null;
        for (int i = 0; i < opcionesVehiculos.length; i++) {
            if (opcionVehiculo.equals(opcionesVehiculos[i])) {
                vehiculo = vehiculosDisponibles[i];
            }
        }
        if (vehiculo == null) {
            return;
        }

        if (!vehiculo.getPilaDePaquetes().isEmpty()) {
            JOptionPane.showMessageDialog(
                    null,
                    "El vehículo ya tiene paquetes cargados.",
                    "R11 - Cargar vehículo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Sede sedeBase = red.buscarSedePorCodigo(
                vehiculo.getCodigoSedeBase());
        if (sedeBase == null) {
            JOptionPane.showMessageDialog(
                    null,
                    "La sede base del vehículo no existe.",
                    "R11 - Cargar vehículo",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (sedeBase.getPaquetesParaDespachar().isEmpty()) {
            JOptionPane.showMessageDialog(
                    null,
                    "La bodega de la sede base no tiene paquetes.",
                    "R11 - Cargar vehículo",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int cantidadSedes = red.getVertices().Size();
        Sede[] sedesDestino = new Sede[cantidadSedes];
        String[] opcionesSedes = new String[cantidadSedes];
        int posicionSede = 0;
        Node sedeAuxiliar = red.getVertices().getHead();
        while (sedeAuxiliar != null) {
            grafo.Vertex vertice = (grafo.Vertex) sedeAuxiliar.getData();
            Sede sede = (Sede) vertice.getData();
            if (!sede.getCodigo().equalsIgnoreCase(sedeBase.getCodigo())) {
                Ruta rutaTemporal = red.rutaMasCorta(
                        sedeBase.getCodigo(), sede.getCodigo());
                if (rutaTemporal != null) {
                    sedesDestino[posicionSede] = sede;
                    opcionesSedes[posicionSede] = sede.getCodigo()
                            + " - " + sede.getNombre();
                    posicionSede++;
                }
            }
            sedeAuxiliar = sedeAuxiliar.getLink();
        }

        if (posicionSede == 0) {
            JOptionPane.showMessageDialog(
                    null,
                    "No hay rutas habilitadas desde la sede base.",
                    "R11 - Cargar vehículo",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Sede[] sedesDisponibles = new Sede[posicionSede];
        String[] opcionesDisponibles = new String[posicionSede];
        for (int i = 0; i < posicionSede; i++) {
            sedesDisponibles[i] = sedesDestino[i];
            opcionesDisponibles[i] = opcionesSedes[i];
        }

        String opcionSede = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione el destino final de la ruta:",
                "R11 - Cargar vehículo",
                JOptionPane.QUESTION_MESSAGE,
                null,
                opcionesDisponibles,
                opcionesDisponibles[0]);
        if (opcionSede == null) {
            return;
        }

        Sede sedeDestino = null;
        for (int i = 0; i < opcionesDisponibles.length; i++) {
            if (opcionSede.equals(opcionesDisponibles[i])) {
                sedeDestino = sedesDisponibles[i];
            }
        }
        if (sedeDestino == null) {
            return;
        }

        Ruta ruta = red.rutaMasCorta(
                sedeBase.getCodigo(), sedeDestino.getCodigo());
        if (ruta == null) {
            JOptionPane.showMessageDialog(
                    null,
                    "No existe una ruta habilitada.",
                    "R11 - Cargar vehículo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String[] codigosRuta = ruta.getSecuenciaSedes().split(" -> ");
        double pesoCargado = 0;
        double volumenCargado = 0;
        int cantidadCargados = 0;
        int cantidadConservados = 0;
        int cantidadMotoRechazados = 0;
        int cantidadSinLugar = 0;

        Queue colaBodega = sedeBase.getPaquetesParaDespachar();
        Queue colaNueva = new Queue();
        List paquetesCargados = new List();

        while (!colaBodega.isEmpty()) {
            Paquete paquete = (Paquete) colaBodega.Dequeue();
            boolean destinoEnRuta = r11DestinoEstaEnRuta(
                    paquete.getCodigoSedeDestino(), codigosRuta);

            if (!destinoEnRuta) {
                colaNueva.Enqueue(paquete);
                cantidadConservados++;
                continue;
            }

            double pesoPaquete = paquete.getPesoEnKilogramos();
            double volumenPaquete = (paquete.getLargoEnCentimetros()
                    * paquete.getAnchoEnCentimetros()
                    * paquete.getAltoEnCentimetros()) / 1000000.0;

            boolean restriccionesMoto = !vehiculo.getTipoVehiculo()
                    .equalsIgnoreCase("Moto")
                    || (pesoPaquete <= 10 && !paquete.isFragil());

            boolean cabeEnPeso = pesoCargado + pesoPaquete
                    <= vehiculo.getCapacidadKilogramos();
            boolean cabeEnVolumen = volumenCargado + volumenPaquete
                    <= vehiculo.getCapacidadMetrosCubicos();

            if (!restriccionesMoto) {
                colaNueva.Enqueue(paquete);
                cantidadMotoRechazados++;
            } else if (!cabeEnPeso || !cabeEnVolumen) {
                colaNueva.Enqueue(paquete);
                cantidadSinLugar++;
            } else {
                pesoCargado = pesoCargado + pesoPaquete;
                volumenCargado = volumenCargado + volumenPaquete;
                paquetesCargados.AddLast(paquete);
                cantidadCargados++;
            }
        }
        sedeBase.setPaquetesParaDespachar(colaNueva);

        Paquete[] cargados = new Paquete[cantidadCargados];
        Node paqueteAuxiliar = paquetesCargados.getHead();
        int indiceCargado = 0;
        while (paqueteAuxiliar != null) {
            cargados[indiceCargado] = (Paquete) paqueteAuxiliar.getData();
            indiceCargado++;
            paqueteAuxiliar = paqueteAuxiliar.getLink();
        }

        for (int i = codigosRuta.length - 1; i >= 0; i--) {
            for (int j = cargados.length - 1; j >= 0; j--) {
                if (cargados[j].getCodigoSedeDestino()
                        .equalsIgnoreCase(codigosRuta[i])) {
                    vehiculo.getPilaDePaquetes().Push(cargados[j]);
                }
            }
        }

        String texto = "Carga realizada correctamente.\n\n"
                + "Vehículo: " + vehiculo.getPlaca() + "\n"
                + "Ruta: " + ruta.getSecuenciaSedes() + "\n"
                + "Paquetes cargados: " + cantidadCargados + "\n"
                + "Peso cargado: " + String.format("%.2f", pesoCargado)
                + " kg\n"
                + "Volumen cargado: "
                + String.format("%.2f", volumenCargado) + " m³\n\n"
                + "Paquetes conservados en la cola: "
                + cantidadConservados + "\n"
                + "Rechazados por restricción de moto: "
                + cantidadMotoRechazados + "\n"
                + "Sin capacidad disponible: " + cantidadSinLugar;

        JOptionPane.showMessageDialog(
                null,
                texto,
                "R11 - Cargar vehículo",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private static boolean r11DestinoEstaEnRuta(
            String codigoDestino, String[] codigosRuta) {
        for (int i = 0; i < codigosRuta.length; i++) {
            if (codigoDestino.equalsIgnoreCase(codigosRuta[i].trim())) {
                return true;
            }
        }
        return false;
    }

    private static void r13RegistrarEntregas() {
        if (flota.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null,
                    "No hay vehículos registrados en la flota.",
                    "R13 - Registrar entregas",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int cantidadEnRuta = 0;
        DoubleNode auxiliarVehiculo = flota.getHead();
        while (auxiliarVehiculo != null) {
            Vehiculo vehiculo = (Vehiculo) auxiliarVehiculo.getData();
            if (vehiculo.getEstado().equalsIgnoreCase("En ruta")
                    && !vehiculo.getPilaDePaquetes().isEmpty()) {
                cantidadEnRuta++;
            }
            auxiliarVehiculo = auxiliarVehiculo.getNext();
        }

        if (cantidadEnRuta == 0) {
            JOptionPane.showMessageDialog(
                    null,
                    "No hay vehículos en ruta con paquetes cargados.",
                    "R13 - Registrar entregas",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Vehiculo[] vehiculosEnRuta = new Vehiculo[cantidadEnRuta];
        String[] opcionesVehiculos = new String[cantidadEnRuta];
        int posicionVehiculo = 0;
        auxiliarVehiculo = flota.getHead();
        while (auxiliarVehiculo != null) {
            Vehiculo vehiculo = (Vehiculo) auxiliarVehiculo.getData();
            if (vehiculo.getEstado().equalsIgnoreCase("En ruta")
                    && !vehiculo.getPilaDePaquetes().isEmpty()) {
                vehiculosEnRuta[posicionVehiculo] = vehiculo;
                opcionesVehiculos[posicionVehiculo] = vehiculo.getPlaca()
                        + " - " + vehiculo.getNombreConductor()
                        + " - Base " + vehiculo.getCodigoSedeBase();
                posicionVehiculo++;
            }
            auxiliarVehiculo = auxiliarVehiculo.getNext();
        }

        String opcionVehiculo = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione el vehículo en ruta:",
                "R13 - Registrar entregas",
                JOptionPane.QUESTION_MESSAGE,
                null,
                opcionesVehiculos,
                opcionesVehiculos[0]);
        if (opcionVehiculo == null) {
            return;
        }

        Vehiculo vehiculo = null;
        for (int i = 0; i < opcionesVehiculos.length; i++) {
            if (opcionVehiculo.equals(opcionesVehiculos[i])) {
                vehiculo = vehiculosEnRuta[i];
            }
        }
        if (vehiculo == null) {
            return;
        }

        Sede sedeBase = red.buscarSedePorCodigo(
                vehiculo.getCodigoSedeBase());
        if (sedeBase == null) {
            JOptionPane.showMessageDialog(
                    null,
                    "La sede base del vehículo no existe.",
                    "R13 - Registrar entregas",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        Paquete[] carga = r13ExtraerCarga(vehiculo);
        if (carga.length == 0) {
            JOptionPane.showMessageDialog(
                    null,
                    "El vehículo no tiene paquetes cargados.",
                    "R13 - Registrar entregas",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Sede destinoMasLejano = null;
        double distanciaMayor = -1;
        for (int i = 0; i < carga.length; i++) {
            Ruta rutaPaquete = red.rutaMasCorta(
                    sedeBase.getCodigo(),
                    carga[i].getCodigoSedeDestino());
            if (rutaPaquete != null
                    && rutaPaquete.getDistanciaEnKilometros() > distanciaMayor) {
                distanciaMayor = rutaPaquete.getDistanciaEnKilometros();
                destinoMasLejano = red.buscarSedePorCodigo(
                        carga[i].getCodigoSedeDestino());
            }
        }

        if (destinoMasLejano == null) {
            r13ReconstruirPila(vehiculo, carga);
            JOptionPane.showMessageDialog(
                    null,
                    "No se pudo calcular una ruta para la carga.",
                    "R13 - Registrar entregas",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        Ruta ruta = red.rutaMasCorta(
                sedeBase.getCodigo(), destinoMasLejano.getCodigo());
        if (ruta == null) {
            r13ReconstruirPila(vehiculo, carga);
            JOptionPane.showMessageDialog(
                    null,
                    "No existe una ruta habilitada.",
                    "R13 - Registrar entregas",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String[] codigosRuta = ruta.getSecuenciaSedes().split(" -> ");
        int entregados = 0;
        int devueltos = 0;
        int pendientes = carga.length;
        String resumen = "";
        boolean errorCorreos = false;

        for (int i = 1; i < codigosRuta.length; i++) {
            String codigoSede = codigosRuta[i].trim();
            Sede sede = red.buscarSedePorCodigo(codigoSede);
            if (sede == null) {
                continue;
            }

            boolean hayPaquetes = false;
            for (int j = 0; j < carga.length; j++) {
                if (carga[j] != null
                        && carga[j].getCodigoSedeDestino()
                                .equalsIgnoreCase(codigoSede)) {
                    hayPaquetes = true;
                }
            }
            if (!hayPaquetes) {
                continue;
            }

            int j = 0;
            while (j < carga.length) {
                if (carga[j] == null
                        || !carga[j].getCodigoSedeDestino()
                                .equalsIgnoreCase(codigoSede)) {
                    j++;
                    continue;
                }

                Paquete paquete = carga[j];
                r13ReconstruirPila(vehiculo, carga);
                int paquetesPorBajar = r13ContarPaquetesEncima(
                        vehiculo, paquete);
                String conteo = paquetesPorBajar == 0
                        ? "El paquete está en el tope."
                        : "Hay que bajar " + paquetesPorBajar
                                + " paquete(s) y volver a subirlos.";
                String[] acciones = {
                    "Entrega realizada",
                    "Paquete no entregado",
                    "Pendiente"
                };
                String accion = (String) JOptionPane.showInputDialog(
                        null,
                        conteo + "\n\nGuía: " + paquete.getNumeroDeGuia()
                                + "\nDestino: " + sede.getCodigo()
                                + "\nDestinatario: "
                                + paquete.getNombreDestinatario(),
                        "R13 - Llegada a " + sede.getCodigo(),
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        acciones,
                        acciones[0]);
                if (accion == null || accion.equals("Pendiente")) {
                    j++;
                    continue;
                }

                carga = r13EliminarDelArreglo(carga, j);
                r13ReconstruirPila(vehiculo, carga);

                String fechaHora = LocalDateTime.now().toString();
                if (accion.equals("Entrega realizada")) {
                    paquete.setEstado("Entregado");
                    paquete.agregarEventoRastreo(new EventoRastreo(
                            fechaHora,
                            codigoSede,
                            "Paquete entregado al destinatario",
                            vehiculo.getNombreConductor()));
                    entregados++;
                    pendientes--;

                    String mensajeConfirmacion =
                            "Tu paquete fue entregado.\n"
                            + "Guía: " + paquete.getNumeroDeGuia() + "\n"
                            + "Sede de entrega: " + codigoSede;
                    String errorDestinatario = correo.enviar(
                            paquete.getCorreoDestinatario(),
                            "Entrega confirmada - guía "
                                    + paquete.getNumeroDeGuia(),
                            mensajeConfirmacion);
                    if (!errorDestinatario.isEmpty()) {
                        errorCorreos = true;
                        resumen = resumen + "\nNo se pudo confirmar la entrega "
                                + "al destinatario de la guía "
                                + paquete.getNumeroDeGuia() + ": "
                                + errorDestinatario;
                    }

                    Node nodoCliente = clientes.buscarClientePorDocumento(
                            paquete.getDocumentoRemitente());
                    if (nodoCliente != null) {
                        Cliente remitente = (Cliente) nodoCliente.getData();
                        String errorRemitente = correo.enviar(
                                remitente.getCorreo(),
                                "Entrega confirmada - guía "
                                        + paquete.getNumeroDeGuia(),
                                mensajeConfirmacion);
                        if (!errorRemitente.isEmpty()) {
                            errorCorreos = true;
                            resumen = resumen + "\nNo se pudo confirmar la entrega "
                                    + "al remitente de la guía "
                                    + paquete.getNumeroDeGuia() + ": "
                                    + errorRemitente;
                        }
                    } else {
                        errorCorreos = true;
                        resumen = resumen + "\nNo se encontró el remitente registrado "
                                + "de la guía " + paquete.getNumeroDeGuia()
                                + "; no se pudo enviarle la confirmación.";
                    }
                    resumen = resumen + "\nGuía "
                            + paquete.getNumeroDeGuia()
                            + ": entregada en " + codigoSede;
                } else {
                    paquete.setEstado("Devuelto");
                    paquete.agregarEventoRastreo(new EventoRastreo(
                            fechaHora,
                            codigoSede,
                            "Paquete no entregado y marcado como devuelto",
                            vehiculo.getNombreConductor()));

                    Sede sedeOrigen = red.buscarSedePorCodigo(
                            paquete.getCodigoSedeOrigen());
                    if (sedeOrigen != null
                            && r13CabeEnBodega(sedeOrigen, paquete)) {
                        sedeOrigen.getPaquetesParaDespachar().Enqueue(paquete);
                        resumen = resumen + "\nGuía "
                                + paquete.getNumeroDeGuia()
                                + ": devuelta a " + sedeOrigen.getCodigo();
                    } else if (sedeOrigen != null) {
                        String resultadoCorreo = correo.enviar(
                                sedeOrigen.getCorreoCoordinador(),
                                "Alerta: bodega sin capacidad",
                                "El paquete " + paquete.getNumeroDeGuia()
                                        + " no pudo devolverse a la bodega de "
                                        + sedeOrigen.getCodigo()
                                        + " por falta de capacidad.");
                        resumen = resumen + "\nGuía "
                                + paquete.getNumeroDeGuia()
                                + ": devuelta sin cupo en "
                                + sedeOrigen.getCodigo();
                        if (!resultadoCorreo.isEmpty()) {
                            errorCorreos = true;
                            resumen = resumen
                                    + " (error de correo: "
                                    + resultadoCorreo + ")";
                        }
                    }
                    devueltos++;
                    pendientes--;
                }
            }
        }

        r13ReconstruirPila(vehiculo, carga);
        if (carga.length == 0) {
            vehiculo.setEstado("Disponible");
        }

        String errorPaquetes = "";
        try {
            archivoPaquetes.guardar(arbolPaquetes);
        } catch (java.io.IOException excepcion) {
            errorPaquetes = "No se pudo actualizar paquetes.txt: "
                    + excepcion.getMessage();
        }

        String resultado = "Entregas registradas.\n"
                + "Vehículo: " + vehiculo.getPlaca() + "\n"
                + "Estado: " + vehiculo.getEstado() + "\n"
                + "Entregados: " + entregados + "\n"
                + "Devueltos: " + devueltos + "\n"
                + "Pendientes: " + pendientes
                + resumen;
        if (!errorPaquetes.isEmpty()) {
            resultado = resultado + "\n\n" + errorPaquetes;
        }
        mostrarDialogoDesplazable(
                resultado,
                "R13 - Entregas registradas",
                errorPaquetes.isEmpty() && !errorCorreos
                        ? JOptionPane.INFORMATION_MESSAGE
                        : JOptionPane.WARNING_MESSAGE);
    }

    private static Paquete[] r13ExtraerCarga(Vehiculo vehiculo) {
        List listaCarga = new List();
        while (!vehiculo.getPilaDePaquetes().isEmpty()) {
            Paquete paquete = (Paquete) vehiculo.getPilaDePaquetes().Pop();
            listaCarga.AddLast(paquete);
        }

        Paquete[] carga = new Paquete[listaCarga.Size()];
        Node auxiliar = listaCarga.getHead();
        int posicion = 0;
        while (auxiliar != null) {
            carga[posicion] = (Paquete) auxiliar.getData();
            posicion++;
            auxiliar = auxiliar.getLink();
        }
        return carga;
    }

    private static void r13ReconstruirPila(
            Vehiculo vehiculo, Paquete[] carga) {
        vehiculo.setPilaDePaquetes(new Stack());
        for (int i = carga.length - 1; i >= 0; i--) {
            if (carga[i] != null) {
                vehiculo.getPilaDePaquetes().Push(carga[i]);
            }
        }
    }

    private static Paquete[] r13EliminarDelArreglo(
            Paquete[] carga, int posicionEliminar) {
        Paquete[] nuevaCarga = new Paquete[carga.length - 1];
        int posicionNueva = 0;
        for (int i = 0; i < carga.length; i++) {
            if (i != posicionEliminar) {
                nuevaCarga[posicionNueva] = carga[i];
                posicionNueva++;
            }
        }
        return nuevaCarga;
    }

    private static boolean r13CabeEnBodega(
            Sede sede, Paquete paquete) {
        double pesoActual = r4CalcularPesoEnBodega(sede);
        return pesoActual + paquete.getPesoEnKilogramos()
                <= sede.getCapacidadBodegaKg();
    }

    private static int r13ContarPaquetesEncima(
            Vehiculo vehiculo, Paquete paqueteBuscado) {
        int cantidad = 0;
        boolean encontrado = false;
        Stack pilaTemporal = new Stack();

        while (!vehiculo.getPilaDePaquetes().isEmpty()) {
            Paquete paquete = (Paquete) vehiculo
                    .getPilaDePaquetes().Pop();
            pilaTemporal.Push(paquete);
            if (!encontrado
                    && paquete == paqueteBuscado) {
                encontrado = true;
            } else if (!encontrado) {
                cantidad++;
            }
        }

        while (!pilaTemporal.isEmpty()) {
            vehiculo.getPilaDePaquetes().Push(
                    pilaTemporal.Pop());
        }
        return cantidad;
    }

    private static void r12DespacharVehiculo() {
        if (flota.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null,
                    "No hay vehículos registrados en la flota.",
                    "R12 - Despachar vehículo",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int cantidadCargados = 0;
        DoubleNode auxiliarVehiculo = flota.getHead();
        while (auxiliarVehiculo != null) {
            Vehiculo vehiculo = (Vehiculo) auxiliarVehiculo.getData();
            if (vehiculo.getEstado().equalsIgnoreCase("Disponible")
                    && !vehiculo.getPilaDePaquetes().isEmpty()) {
                cantidadCargados++;
            }
            auxiliarVehiculo = auxiliarVehiculo.getNext();
        }

        if (cantidadCargados == 0) {
            JOptionPane.showMessageDialog(
                    null,
                    "No hay vehículos disponibles con paquetes cargados.",
                    "R12 - Despachar vehículo",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Vehiculo[] vehiculosCargados = new Vehiculo[cantidadCargados];
        String[] opcionesVehiculos = new String[cantidadCargados];
        int posicionVehiculo = 0;
        auxiliarVehiculo = flota.getHead();
        while (auxiliarVehiculo != null) {
            Vehiculo vehiculo = (Vehiculo) auxiliarVehiculo.getData();
            if (vehiculo.getEstado().equalsIgnoreCase("Disponible")
                    && !vehiculo.getPilaDePaquetes().isEmpty()) {
                vehiculosCargados[posicionVehiculo] = vehiculo;
                opcionesVehiculos[posicionVehiculo] = vehiculo.getPlaca()
                        + " - " + vehiculo.getNombreConductor()
                        + " - Base " + vehiculo.getCodigoSedeBase();
                posicionVehiculo++;
            }
            auxiliarVehiculo = auxiliarVehiculo.getNext();
        }

        String opcionVehiculo = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione el vehículo cargado:",
                "R12 - Despachar vehículo",
                JOptionPane.QUESTION_MESSAGE,
                null,
                opcionesVehiculos,
                opcionesVehiculos[0]);
        if (opcionVehiculo == null) {
            return;
        }

        Vehiculo vehiculo = null;
        for (int i = 0; i < opcionesVehiculos.length; i++) {
            if (opcionVehiculo.equals(opcionesVehiculos[i])) {
                vehiculo = vehiculosCargados[i];
            }
        }
        if (vehiculo == null) {
            return;
        }

        Sede sedeBase = red.buscarSedePorCodigo(
                vehiculo.getCodigoSedeBase());
        if (sedeBase == null) {
            JOptionPane.showMessageDialog(
                    null,
                    "La sede base del vehículo no existe.",
                    "R12 - Despachar vehículo",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        List paquetesCargados = new List();
        while (!vehiculo.getPilaDePaquetes().isEmpty()) {
            Paquete paquete = (Paquete) vehiculo.getPilaDePaquetes().Pop();
            paquetesCargados.AddLast(paquete);
        }

        int cantidadPaquetes = paquetesCargados.Size();
        Paquete[] paquetes = new Paquete[cantidadPaquetes];
        Node paqueteAuxiliar = paquetesCargados.getHead();
        int indicePaquete = 0;
        while (paqueteAuxiliar != null) {
            paquetes[indicePaquete] = (Paquete) paqueteAuxiliar.getData();
            indicePaquete++;
            paqueteAuxiliar = paqueteAuxiliar.getLink();
        }

        Sede sedeDestinoFinal = null;
        double distanciaMayor = -1;
        for (int i = 0; i < paquetes.length; i++) {
            Ruta rutaPaquete = red.rutaMasCorta(
                    sedeBase.getCodigo(),
                    paquetes[i].getCodigoSedeDestino());
            if (rutaPaquete != null
                    && rutaPaquete.getDistanciaEnKilometros() > distanciaMayor) {
                distanciaMayor = rutaPaquete.getDistanciaEnKilometros();
                sedeDestinoFinal = red.buscarSedePorCodigo(
                        paquetes[i].getCodigoSedeDestino());
            }
        }

        if (sedeDestinoFinal == null) {
            JOptionPane.showMessageDialog(
                    null,
                    "No se pudo calcular una ruta entre la sede base y los destinos cargados.",
                    "R12 - Despachar vehículo",
                    JOptionPane.ERROR_MESSAGE);
            for (int i = paquetes.length - 1; i >= 0; i--) {
                vehiculo.getPilaDePaquetes().Push(paquetes[i]);
            }
            return;
        }

        Ruta ruta = red.rutaMasCorta(
                sedeBase.getCodigo(), sedeDestinoFinal.getCodigo());
        if (ruta == null) {
            JOptionPane.showMessageDialog(
                    null,
                    "No existe una ruta habilitada.",
                    "R12 - Despachar vehículo",
                    JOptionPane.ERROR_MESSAGE);
            for (int i = paquetes.length - 1; i >= 0; i--) {
                vehiculo.getPilaDePaquetes().Push(paquetes[i]);
            }
            return;
        }

        String precioTexto = (String) JOptionPane.showInputDialog(
                null,
                "Precio actual del galón:",
                "R12 - Despachar vehículo",
                JOptionPane.QUESTION_MESSAGE,
                null,
                null,
                "15800");
        if (precioTexto == null) {
            for (int i = paquetes.length - 1; i >= 0; i--) {
                vehiculo.getPilaDePaquetes().Push(paquetes[i]);
            }
            return;
        }

        double precioGalon = 15800;
        try {
            precioGalon = Double.parseDouble(precioTexto.trim());
            if (precioGalon < 0) {
                precioGalon = -1;
            }
        } catch (NumberFormatException excepcion) {
            precioGalon = -1;
        }
        if (precioGalon < 0) {
            JOptionPane.showMessageDialog(
                    null,
                    "El precio del galón debe ser un número válido.",
                    "R12 - Despachar vehículo",
                    JOptionPane.ERROR_MESSAGE);
            for (int i = paquetes.length - 1; i >= 0; i--) {
                vehiculo.getPilaDePaquetes().Push(paquetes[i]);
            }
            return;
        }

        double costoCombustible = 0;
        if (vehiculo.getRendimientoKilometrosPorGalon() > 0) {
            costoCombustible = (ruta.getDistanciaEnKilometros()
                    / vehiculo.getRendimientoKilometrosPorGalon())
                    * precioGalon;
        }

        String fechaHora = LocalDateTime.now().toString();
        vehiculo.setEstado("En ruta");
        String paquetesConductor = "";
        for (int i = 0; i < paquetes.length; i++) {
            Paquete paquete = paquetes[i];
            paquete.setEstado("En ruta");
            paquete.agregarEventoRastreo(new EventoRastreo(
                    fechaHora,
                    sedeBase.getCodigo(),
                    "Vehículo despachado",
                    vehiculo.getNombreConductor()));

            paquetesConductor = paquetesConductor
                    + "Guía " + paquete.getNumeroDeGuia()
                    + " - Destino " + paquete.getCodigoSedeDestino() + "\n";
        }

        for (int i = paquetes.length - 1; i >= 0; i--) {
            vehiculo.getPilaDePaquetes().Push(paquetes[i]);
        }

        vehiculo.setKilometrosRecorridos(
                vehiculo.getKilometrosRecorridos()
                        + ruta.getDistanciaEnKilometros());

        String errorPaquetes = "";
        try {
            archivoPaquetes.guardar(arbolPaquetes);
        } catch (java.io.IOException excepcion) {
            errorPaquetes = "No se pudo actualizar paquetes.txt: "
                    + excepcion.getMessage();
        }

        String mensajeConductor = "Vehículo despachado en RutaExpress.\n"
                + "Placa: " + vehiculo.getPlaca() + "\n"
                + "Conductor: " + vehiculo.getNombreConductor() + "\n"
                + "Hoja de ruta: " + ruta.getSecuenciaSedes() + "\n"
                + "Distancia: "
                + String.format("%.2f", ruta.getDistanciaEnKilometros())
                + " km\n"
                + "Tiempo: " + ruta.getTiempoEnMinutos() + " minutos\n"
                + "Peajes: $" + String.format("%.0f", ruta.getValorPeajes())
                + "\nCosto estimado de combustible: $"
                + String.format("%.0f", costoCombustible) + "\n\n"
                + "Paquetes:\n" + paquetesConductor;
        String errorConductor = correo.enviar(
                vehiculo.getCorreoConductor(),
                "Hoja de ruta - vehículo " + vehiculo.getPlaca(),
                mensajeConductor);

        int correosDestinatariosEnviados = 0;
        int correosDestinatariosConError = 0;
        String resumenErroresCorreo = "";
        for (int i = 0; i < paquetes.length; i++) {
            Paquete paquete = paquetes[i];
            String mensajeDestinatario =
                    "Tu paquete con guía " + paquete.getNumeroDeGuia()
                    + " va en camino.\n"
                    + "Origen: " + paquete.getCodigoSedeOrigen() + "\n"
                    + "Destino: " + paquete.getCodigoSedeDestino() + "\n"
                    + "Vehículo: " + vehiculo.getPlaca();
            String errorDestinatario = correo.enviar(
                    paquete.getCorreoDestinatario(),
                    "Paquete en ruta - guía " + paquete.getNumeroDeGuia(),
                    mensajeDestinatario);
            if (errorDestinatario.isEmpty()) {
                correosDestinatariosEnviados++;
            } else {
                correosDestinatariosConError++;
                resumenErroresCorreo = resumenErroresCorreo
                        + "\nGuía " + paquete.getNumeroDeGuia()
                        + ": " + errorDestinatario;
            }
        }

        String resultado = "Vehículo despachado correctamente.\n"
                + "Placa: " + vehiculo.getPlaca() + "\n"
                + "Estado: En ruta\n"
                + "Ruta: " + ruta.getSecuenciaSedes() + "\n"
                + "Distancia: "
                + String.format("%.2f", ruta.getDistanciaEnKilometros())
                + " km\n"
                + "Costo estimado de combustible: $"
                + String.format("%.0f", costoCombustible) + "\n"
                + "Paquetes despachados: " + paquetes.length + "\n"
                + "Correos enviados a destinatarios: "
                + correosDestinatariosEnviados;
        if (!errorConductor.isEmpty()) {
            resultado = resultado
                    + "\nNo se pudo enviar el correo al conductor: "
                    + errorConductor;
        }
        if (correosDestinatariosConError > 0) {
            resultado = resultado
                    + "\nCorreos con error a destinatarios: "
                    + correosDestinatariosConError
                    + resumenErroresCorreo;
        }
        if (!errorPaquetes.isEmpty()) {
            resultado = resultado + "\n\n" + errorPaquetes;
        }

        mostrarDialogoDesplazable(
                resultado,
                "R12 - Vehículo despachado",
                errorConductor.isEmpty()
                        && correosDestinatariosConError == 0
                        && errorPaquetes.isEmpty()
                        ? JOptionPane.INFORMATION_MESSAGE
                        : JOptionPane.WARNING_MESSAGE);
    }

    private static void r8VerBodegaSede() {
        if (red.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null,
                    "No hay sedes registradas.",
                    "R8 - Ver bodega",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int cantidadSedes = red.getVertices().Size();
        Sede[] sedes = new Sede[cantidadSedes];
        String[] opcionesSedes = new String[cantidadSedes];

        Node sedeAuxiliar = red.getVertices().getHead();
        int posicion = 0;
        while (sedeAuxiliar != null) {
            grafo.Vertex vertice = (grafo.Vertex) sedeAuxiliar.getData();
            Sede sedeDisponible = (Sede) vertice.getData();
            sedes[posicion] = sedeDisponible;
            opcionesSedes[posicion] = sedeDisponible.getCodigo()
                    + " - " + sedeDisponible.getNombre();
            posicion++;
            sedeAuxiliar = sedeAuxiliar.getLink();
        }

        String opcionSede = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione la sede:",
                "R8 - Ver bodega de una sede",
                JOptionPane.QUESTION_MESSAGE,
                null,
                opcionesSedes,
                opcionesSedes[0]);
        if (opcionSede == null) {
            return;
        }

        Sede sede = null;
        for (int i = 0; i < opcionesSedes.length; i++) {
            if (opcionSede.equals(opcionesSedes[i])) {
                sede = sedes[i];
            }
        }
        if (sede == null) {
            JOptionPane.showMessageDialog(
                    null,
                    "No se pudo seleccionar una sede.",
                    "R8 - Ver bodega",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        double pesoTotal = r4CalcularPesoEnBodega(sede);
        double porcentajeOcupacion = 0;
        if (sede.getCapacidadBodegaKg() > 0) {
            porcentajeOcupacion = (pesoTotal
                    / sede.getCapacidadBodegaKg()) * 100;
        }

        String texto = "Bodega de " + sede.getNombre() + "\n"
                + "Código: " + sede.getCodigo() + "\n"
                + "Municipio: " + sede.getMunicipio() + "\n"
                + "Capacidad: "
                + String.format("%.2f", sede.getCapacidadBodegaKg())
                + " kg\n"
                + "Peso almacenado: "
                + String.format("%.2f", pesoTotal) + " kg\n"
                + "Ocupación: "
                + String.format("%.2f", porcentajeOcupacion) + "%\n\n"
                + "Paquetes en espera (primeros en salir)\n";

        Node auxiliar = sede.getPaquetesParaDespachar().getFirst();
        int cantidad = 0;
        while (auxiliar != null) {
            Paquete paquete = (Paquete) auxiliar.getData();
            cantidad++;
            texto = texto
                    + cantidad + ". Guía " + paquete.getNumeroDeGuia()
                    + " - Destino " + paquete.getCodigoSedeDestino()
                    + " - " + String.format("%.2f", paquete.getPesoEnKilogramos())
                    + " kg\n";
            auxiliar = auxiliar.getLink();
        }

        if (cantidad == 0) {
            texto = texto + "No hay paquetes esperando despacho.";
        } else {
            texto = texto + "\nCantidad de paquetes: " + cantidad;
        }

        if (porcentajeOcupacion > 80) {
            texto = texto
                    + "\n\nALERTA: La bodega supera el 80 % de ocupación.";
        }

        JOptionPane.showMessageDialog(
                null,
                texto,
                "R8 - Ver bodega",
                porcentajeOcupacion > 80
                        ? JOptionPane.WARNING_MESSAGE
                        : JOptionPane.INFORMATION_MESSAGE);
    }

    private static void r5CargarPaquetes() {
        try {
            List paquetesGuardados = archivoPaquetes.leer();
            BinaryTree arbolTemporal = new BinaryTree();
            Node auxiliar = paquetesGuardados.getHead();

            while (auxiliar != null) {
                Paquete paquete = (Paquete) auxiliar.getData();
                if (!r5EsGuiaValida(paquete.getNumeroDeGuia())) {
                    throw new java.io.IOException(
                            "La guía " + paquete.getNumeroDeGuia()
                                    + " de paquetes.txt no tiene 9 dígitos.");
                }
                if (red.buscarSedePorCodigo(paquete.getCodigoSedeOrigen()) == null
                        || red.buscarSedePorCodigo(paquete.getCodigoSedeDestino()) == null) {
                    throw new java.io.IOException(
                            "La guía " + paquete.getNumeroDeGuia()
                                    + " contiene una sede que no existe en red.txt.");
                }
                if (clientes.buscarClientePorDocumento(
                        paquete.getDocumentoRemitente()) == null) {
                    throw new java.io.IOException(
                            "El remitente del paquete " + paquete.getNumeroDeGuia()
                                    + " no existe en clientes.txt.");
                }
                if (!arbolTemporal.agregarPaquete(paquete)) {
                    throw new java.io.IOException(
                            "La guía " + paquete.getNumeroDeGuia()
                                    + " está repetida en paquetes.txt.");
                }
                auxiliar = auxiliar.getLink();
            }

            boolean guiasDeClienteActualizadas = false;
            auxiliar = paquetesGuardados.getHead();
            while (auxiliar != null) {
                Paquete paquete = (Paquete) auxiliar.getData();
                if (!arbolPaquetes.agregarPaquete(paquete)) {
                    throw new java.io.IOException(
                            "No se pudo restaurar la guía " + paquete.getNumeroDeGuia()
                                    + " en el árbol de paquetes.");
                }

                Sede sedeOrigen = red.buscarSedePorCodigo(paquete.getCodigoSedeOrigen());
                sedeOrigen.getPaquetesParaDespachar().Enqueue(paquete);

                Node nodoCliente = clientes.buscarClientePorDocumento(
                        paquete.getDocumentoRemitente());
                Cliente cliente = (Cliente) nodoCliente.getData();
                if (!r5ClienteTieneGuia(cliente, paquete.getNumeroDeGuia())) {
                    cliente.agregarGuia(paquete.getNumeroDeGuia());
                    guiasDeClienteActualizadas = true;
                }
                auxiliar = auxiliar.getLink();
            }

            if (guiasDeClienteActualizadas) {
                try {
                    archivoClientes.guardar(clientes);
                } catch (java.io.IOException excepcion) {
                    JOptionPane.showMessageDialog(
                            null,
                            "Los paquetes se cargaron, pero no se pudieron actualizar "
                                    + "las guías en clientes.txt.\n" + excepcion.getMessage(),
                            "Error al actualizar clientes",
                            JOptionPane.WARNING_MESSAGE);
                }
            }
        } catch (java.io.IOException excepcion) {
            JOptionPane.showMessageDialog(
                    null,
                    "No se pudieron cargar los paquetes de paquetes.txt.\n"
                            + excepcion.getMessage(),
                    "Error al cargar paquetes",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static boolean r5ClienteTieneGuia(Cliente cliente, String numeroDeGuia) {
        Node auxiliar = cliente.getGuiaDePedidos().getHead();
        while (auxiliar != null) {
            if (numeroDeGuia.equals(auxiliar.getData())) {
                return true;
            }
            auxiliar = auxiliar.getLink();
        }
        return false;
    }

    private static boolean r5EsGuiaValida(String numeroDeGuia) {
        if (numeroDeGuia.length() != 9) {
            return false;
        }
        for (int i = 0; i < numeroDeGuia.length(); i++) {
            if (numeroDeGuia.charAt(i) < '0' || numeroDeGuia.charAt(i) > '9') {
                return false;
            }
        }
        return true;
    }

    private static void r4AdmitirPaquete() {
        String documentoRemitente = pedirTexto(
                "Documento del remitente:", "R4 - Admitir paquete");
        if (documentoRemitente == null) {
            return;
        }
        String nombreDestinatario = pedirTexto(
                "Nombre del destinatario:", "R4 - Admitir paquete");
        if (nombreDestinatario == null) {
            return;
        }
        String telefonoDestinatario = pedirTexto(
                "Teléfono del destinatario:", "R4 - Admitir paquete");
        if (telefonoDestinatario == null) {
            return;
        }
        String correoDestinatario = pedirTexto(
                "Correo del destinatario:", "R4 - Admitir paquete");
        if (correoDestinatario == null) {
            return;
        }
        String direccionEntrega = pedirTexto(
                "Dirección de entrega:", "R4 - Admitir paquete");
        if (direccionEntrega == null) {
            return;
        }
        String codigoOrigen = seleccionarCodigoSede(
                "Seleccione la sede de origen:", "R4 - Admitir paquete");
        if (codigoOrigen == null) {
            return;
        }
        String codigoDestino = seleccionarCodigoSede(
                "Seleccione la sede de destino:", "R4 - Admitir paquete");
        if (codigoDestino == null) {
            return;
        }
        String pesoTexto = pedirTexto(
                "Peso real en kilogramos:", "R4 - Admitir paquete");
        if (pesoTexto == null) {
            return;
        }
        String largoTexto = pedirTexto(
                "Largo en centímetros:", "R4 - Admitir paquete");
        if (largoTexto == null) {
            return;
        }
        String anchoTexto = pedirTexto(
                "Ancho en centímetros:", "R4 - Admitir paquete");
        if (anchoTexto == null) {
            return;
        }
        String altoTexto = pedirTexto(
                "Alto en centímetros:", "R4 - Admitir paquete");
        if (altoTexto == null) {
            return;
        }
        String valorDeclaradoTexto = pedirTexto(
                "Valor declarado:", "R4 - Admitir paquete");
        if (valorDeclaradoTexto == null) {
            return;
        }

        String[] servicios = {"Estándar", "Express", "Contra entrega"};
        String tipoServicio = (String) JOptionPane.showInputDialog(
                null,
                "Tipo de servicio:",
                "R4 - Admitir paquete",
                JOptionPane.QUESTION_MESSAGE,
                null,
                servicios,
                servicios[0]);
        if (tipoServicio == null) {
            return;
        }

        int respuestaFragil = JOptionPane.showConfirmDialog(
                null,
                "¿El paquete es frágil?",
                "R4 - Admitir paquete",
                JOptionPane.YES_NO_CANCEL_OPTION);
        if (respuestaFragil == JOptionPane.CANCEL_OPTION
                || respuestaFragil == JOptionPane.CLOSED_OPTION) {
            return;
        }
        boolean fragil = respuestaFragil == JOptionPane.YES_OPTION;

        if (documentoRemitente.isEmpty() || nombreDestinatario.isEmpty()
                || telefonoDestinatario.isEmpty() || correoDestinatario.indexOf('@') < 1
                || direccionEntrega.isEmpty() || codigoOrigen.isEmpty()
                || codigoDestino.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null, "Complete los datos e ingrese un correo válido.",
                    "R4 - Admitir paquete", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double peso;
        double largo;
        double ancho;
        double alto;
        double valorDeclarado;
        try {
            peso = Double.parseDouble(pesoTexto);
            largo = Double.parseDouble(largoTexto);
            ancho = Double.parseDouble(anchoTexto);
            alto = Double.parseDouble(altoTexto);
            valorDeclarado = Double.parseDouble(valorDeclaradoTexto);
        } catch (NumberFormatException excepcion) {
            JOptionPane.showMessageDialog(
                    null, "Peso, dimensiones y valor declarado deben ser números válidos.",
                    "R4 - Admitir paquete", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (peso <= 0 || largo <= 0 || ancho <= 0 || alto <= 0
                || valorDeclarado < 0) {
            JOptionPane.showMessageDialog(
                    null, "El peso y las dimensiones deben ser mayores que cero. "
                            + "El valor declarado no puede ser negativo.",
                    "R4 - Admitir paquete", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Node nodoCliente = clientes.buscarClientePorDocumento(documentoRemitente);
        if (nodoCliente == null) {
            JOptionPane.showMessageDialog(
                    null, "No existe un cliente remitente con ese documento.",
                    "R4 - Admitir paquete", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Sede sedeOrigen = red.buscarSedePorCodigo(codigoOrigen);
        Sede sedeDestino = red.buscarSedePorCodigo(codigoDestino);
        if (sedeOrigen == null || sedeDestino == null) {
            JOptionPane.showMessageDialog(
                    null, "La sede de origen o destino no existe en la red.",
                    "R4 - Admitir paquete", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Ruta ruta = red.rutaMasCorta(codigoOrigen, codigoDestino);
        if (ruta == null) {
            JOptionPane.showMessageDialog(
                    null, "No hay una ruta habilitada entre las sedes. "
                            + "El paquete no fue admitido.",
                    "R4 - Admitir paquete", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double pesoEnBodega = r4CalcularPesoEnBodega(sedeOrigen);
        if (pesoEnBodega + peso > sedeOrigen.getCapacidadBodegaKg()) {
            String resultadoCorreo = correo.enviar(
                    sedeOrigen.getCorreoCoordinador(),
                    "Alerta: bodega sin capacidad",
                    "Se rechazó un paquete porque la bodega de "
                            + sedeOrigen.getCodigo() + " no tiene capacidad suficiente.");
            String aviso = "El paquete fue rechazado porque la bodega de "
                    + sedeOrigen.getCodigo() + " no tiene capacidad suficiente.";
            if (!resultadoCorreo.isEmpty()) {
                aviso = aviso + "\nNo se pudo enviar la alerta al coordinador: "
                        + resultadoCorreo;
            } else {
                aviso = aviso + "\nSe envió una alerta al coordinador.";
            }
            JOptionPane.showMessageDialog(
                    null, aviso, "R4 - Admitir paquete",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Cliente remitente = (Cliente) nodoCliente.getData();
        String numeroDeGuia = r4GenerarNumeroDeGuia();
        String fechaAdmision = LocalDate.now().toString();
        double pesoVolumetrico = (largo * ancho * alto) / 5000;
        double pesoFacturable = Math.max(peso, pesoVolumetrico);
        double tarifaBase = r4ObtenerTarifaBase(tipoServicio, valorDeclarado);
        double cargoPorPeso = 1500 * pesoFacturable;
        double cargoPorDistancia = 120 * ruta.getDistanciaEnKilometros();
        double seguro = 0.01 * valorDeclarado;
        double subtotal = tarifaBase + cargoPorPeso + cargoPorDistancia + seguro;
        double recargoFragil = fragil ? subtotal * 0.10 : 0;
        double costoEnvio = subtotal + recargoFragil;

        Paquete paquete = new Paquete(
                numeroDeGuia,
                remitente.getDocumento(),
                nombreDestinatario,
                telefonoDestinatario,
                correoDestinatario,
                direccionEntrega,
                sedeOrigen.getCodigo(),
                sedeDestino.getCodigo(),
                peso,
                largo,
                ancho,
                alto,
                valorDeclarado,
                tipoServicio,
                fragil,
                fechaAdmision,
                "Admitido",
                costoEnvio);
        String fechaMaximaEntrega = paquete.getFechaMaximaEntrega().toString();
        paquete.agregarEventoRastreo(new EventoRastreo(
                LocalDateTime.now().toString(),
                sedeOrigen.getCodigo(),
                "Paquete admitido en sede",
                "Sistema"));

        if (!arbolPaquetes.agregarPaquete(paquete)) {
            JOptionPane.showMessageDialog(
                    null, "No se pudo guardar el paquete en el árbol.",
                    "R4 - Admitir paquete", JOptionPane.ERROR_MESSAGE);
            return;
        }
        sedeOrigen.getPaquetesParaDespachar().Enqueue(paquete);
        remitente.agregarGuia(numeroDeGuia);

        String errorClientes = "";
        try {
            archivoClientes.guardar(clientes);
        } catch (java.io.IOException excepcion) {
            errorClientes = "No se pudo actualizar clientes.txt: "
                    + excepcion.getMessage();
        }

        String errorPaquetes = "";
        try {
            archivoPaquetes.guardar(arbolPaquetes);
        } catch (java.io.IOException excepcion) {
            errorPaquetes = "No se pudo actualizar paquetes.txt: "
                    + excepcion.getMessage();
        }

        double cargoContraEntrega = tipoServicio.equals("Contra entrega")
                ? 0.02 * valorDeclarado : 0;
        String mensajeCorreo = "Tu paquete fue admitido en RutaExpress.\n"
                + "Guía: " + numeroDeGuia + "\n"
                + "Origen: " + sedeOrigen.getCodigo() + "\n"
                + "Destino: " + sedeDestino.getCodigo() + "\n"
                + "Fecha máxima de entrega: " + fechaMaximaEntrega + "\n\n"
                + "Detalle del costo:\n"
                + "Tarifa base: $" + String.format("%.0f", tarifaBase - cargoContraEntrega) + "\n"
                + "Recargo contra entrega: $" + String.format("%.0f", cargoContraEntrega) + "\n"
                + "Peso facturable (" + String.format("%.2f", pesoFacturable)
                + " kg): $" + String.format("%.0f", cargoPorPeso) + "\n"
                + "Distancia (" + String.format("%.1f", ruta.getDistanciaEnKilometros())
                + " km): $" + String.format("%.0f", cargoPorDistancia) + "\n"
                + "Seguro: $" + String.format("%.0f", seguro) + "\n"
                + "Recargo por fragilidad: $" + String.format("%.0f", recargoFragil) + "\n"
                + "Total: $" + String.format("%.0f", costoEnvio);
        String resultadoCorreo = correo.enviar(
                remitente.getCorreo(),
                "Paquete admitido - guía " + numeroDeGuia,
                mensajeCorreo);

        String resultado = "Paquete admitido correctamente.\n"
                + "Número de guía: " + numeroDeGuia + "\n"
                + "Ruta: " + ruta.getSecuenciaSedes() + "\n"
                + "Peso volumétrico: " + String.format("%.2f", pesoVolumetrico) + " kg\n"
                + "Peso facturable: " + String.format("%.2f", pesoFacturable) + " kg\n"
                + "Costo total: $" + String.format("%.0f", costoEnvio) + "\n"
                + "Fecha máxima de entrega: " + fechaMaximaEntrega;
        if (!errorClientes.isEmpty()) {
            resultado = resultado + "\n\n" + errorClientes;
        }
        if (!errorPaquetes.isEmpty()) {
            resultado = resultado + "\n\n" + errorPaquetes;
        }
        if (!resultadoCorreo.isEmpty()) {
            resultado = resultado + "\n\nNo se pudo enviar el correo: " + resultadoCorreo;
        }
        mostrarDialogoDesplazable(
                resultado, "R4 - Paquete admitido",
                errorClientes.isEmpty() && errorPaquetes.isEmpty()
                        && resultadoCorreo.isEmpty()
                        ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
    }

    private static double r4CalcularPesoEnBodega(Sede sede) {
        double pesoTotal = 0;
        Node auxiliar = sede.getPaquetesParaDespachar().getFirst();
        while (auxiliar != null) {
            Paquete paquete = (Paquete) auxiliar.getData();
            pesoTotal = pesoTotal + paquete.getPesoEnKilogramos();
            auxiliar = auxiliar.getLink();
        }
        return pesoTotal;
    }

    private static String r4GenerarNumeroDeGuia() {
        String numeroDeGuia;
        do {
            int numero = (int) (Math.random() * 900000000) + 100000000;
            numeroDeGuia = String.valueOf(numero);
        } while (arbolPaquetes.buscarPaquete(numeroDeGuia) != null);
        return numeroDeGuia;
    }

    private static double r4ObtenerTarifaBase(String tipoServicio, double valorDeclarado) {
        if (tipoServicio.equals("Express")) {
            return 15000;
        }
        if (tipoServicio.equals("Contra entrega")) {
            return 10000 + (valorDeclarado * 0.02);
        }
        return 8000;
    }

    private static void r15GestionarSedes() {
        String[] opciones = {"Registrar sede", "Registrar vía", "Listar red", "Volver"};
        String opcion = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione una acción:",
                "R15 - Registrar sedes y vías",
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]);

        if (opcion == null || opcion.equals("Volver")) {
            return;
        }

        if (opcion.equals("Registrar sede")) {
            r15RegistrarSede();
        } else if (opcion.equals("Registrar vía")) {
            r15RegistrarVia();
        } else {
            r17MostrarRed();
        }
    }

    private static void r15RegistrarSede() {
        String codigo = pedirTexto("Código de la sede:", "R15 - Registrar sede");
        String nombre = pedirTexto("Nombre de la sede:", "R15 - Registrar sede");
        String municipio = pedirTexto("Municipio:", "R15 - Registrar sede");
        String direccion = pedirTexto("Dirección:", "R15 - Registrar sede");
        String[] tipos = {"PRINCIPAL", "SATELITE"};
        String tipo = (String) JOptionPane.showInputDialog(
                null, "Tipo de sede:", "R15 - Registrar sede",
                JOptionPane.QUESTION_MESSAGE, null, tipos, tipos[1]);
        String capacidadTexto = pedirTexto(
                "Capacidad de bodega en kilogramos:", "R15 - Registrar sede");
        String telefono = pedirTexto("Teléfono:", "R15 - Registrar sede");
        String correoCoordinador = pedirTexto(
                "Correo del coordinador:", "R15 - Registrar sede");

        if (codigo == null || nombre == null || municipio == null
                || direccion == null || tipo == null || capacidadTexto == null
                || telefono == null || correoCoordinador == null) {
            return;
        }
        if (codigo.isEmpty() || nombre.isEmpty() || municipio.isEmpty()
                || direccion.isEmpty() || capacidadTexto.isEmpty()
                || telefono.isEmpty() || correoCoordinador.indexOf('@') < 1) {
            JOptionPane.showMessageDialog(
                    null, "Complete los datos e ingrese un correo válido.",
                    "R15 - Registrar sede", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double capacidad;
        try {
            capacidad = Double.parseDouble(capacidadTexto);
        } catch (NumberFormatException excepcion) {
            JOptionPane.showMessageDialog(
                    null, "La capacidad debe ser un número.",
                    "R15 - Registrar sede", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (capacidad <= 0) {
            JOptionPane.showMessageDialog(
                    null, "La capacidad debe ser mayor que cero.",
                    "R15 - Registrar sede", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Sede sede = new Sede(
                codigo, nombre, municipio, direccion, tipo,
                capacidad, telefono, correoCoordinador);
        if (red.agregarSede(sede)) {
            JOptionPane.showMessageDialog(
                    null, "Sede registrada correctamente.",
                    "R15 - Registrar sede", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(
                    null, "No se pudo registrar la sede. Verifique que el código no esté repetido.",
                    "R15 - Registrar sede", JOptionPane.WARNING_MESSAGE);
        }
    }

    private static void r15RegistrarVia() {
        String codigoOrigen = seleccionarCodigoSede(
                "Seleccione la sede de origen:", "R15 - Registrar vía");
        String codigoDestino = seleccionarCodigoSede(
                "Seleccione la sede de destino:", "R15 - Registrar vía");
        String distanciaTexto = pedirTexto("Distancia en kilómetros:", "R15 - Registrar vía");
        String tiempoTexto = pedirTexto("Tiempo en minutos:", "R15 - Registrar vía");
        String peajesTexto = pedirTexto("Valor de los peajes:", "R15 - Registrar vía");
        String[] tipos = {"PAVIMENTADA", "DESTAPADA"};
        String tipo = (String) JOptionPane.showInputDialog(
                null, "Tipo de vía:", "R15 - Registrar vía",
                JOptionPane.QUESTION_MESSAGE, null, tipos, tipos[0]);
        String[] estados = {"HABILITADA", "CERRADA"};
        String estado = (String) JOptionPane.showInputDialog(
                null, "Estado de la vía:", "R15 - Registrar vía",
                JOptionPane.QUESTION_MESSAGE, null, estados, estados[0]);

        if (codigoOrigen == null || codigoDestino == null || distanciaTexto == null
                || tiempoTexto == null || peajesTexto == null || tipo == null
                || estado == null) {
            return;
        }

        double distancia;
        int tiempo;
        double peajes;
        try {
            distancia = Double.parseDouble(distanciaTexto);
            tiempo = Integer.parseInt(tiempoTexto);
            peajes = Double.parseDouble(peajesTexto);
        } catch (NumberFormatException excepcion) {
            JOptionPane.showMessageDialog(
                    null, "Distancia, tiempo y peajes deben tener valores numéricos válidos.",
                    "R15 - Registrar vía", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (distancia <= 0 || tiempo <= 0 || peajes < 0) {
            JOptionPane.showMessageDialog(
                    null, "La distancia y el tiempo deben ser mayores que cero; los peajes no pueden ser negativos.",
                    "R15 - Registrar vía", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Via via = new Via(
                codigoOrigen, codigoDestino, distancia, tiempo, peajes, tipo, estado);
        if (red.agregarVia(via)) {
            JOptionPane.showMessageDialog(
                    null, "Vía registrada correctamente.",
                    "R15 - Registrar vía", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(
                    null,
                    "No se pudo registrar la vía. Verifique las sedes y que la conexión no esté duplicada.",
                    "R15 - Registrar vía", JOptionPane.WARNING_MESSAGE);
        }
    }

    private static void r16CambiarEstadoVia() {
        String codigoOrigen = seleccionarCodigoSede(
                "Seleccione la primera sede:", "R16 - Cambiar estado");
        String codigoDestino = seleccionarCodigoSede(
                "Seleccione la segunda sede:", "R16 - Cambiar estado");
        if (codigoOrigen == null || codigoDestino == null) {
            return;
        }

        Via via = red.buscarVia(codigoOrigen, codigoDestino);
        if (via == null) {
            JOptionPane.showMessageDialog(
                    null, "No se encontró una vía entre esas sedes.",
                    "R16 - Cambiar estado", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String[] estados = {"HABILITADA", "CERRADA"};
        String estado = (String) JOptionPane.showInputDialog(
                null, "Nuevo estado:", "R16 - Cambiar estado",
                JOptionPane.QUESTION_MESSAGE, null, estados, estados[0]);
        if (estado == null) {
            return;
        }
        via.setEstado(estado);

        List aisladas = red.sedesAisladasDePrincipal();
        if (aisladas.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null, "Estado actualizado. No hay sedes aisladas de la sede principal.",
                    "R16 - Cambiar estado", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String aviso = "Estado actualizado. Sedes aisladas de la principal:\n";
        Node auxiliar = aisladas.getHead();
        while (auxiliar != null) {
            Sede sede = (Sede) auxiliar.getData();
            aviso = aviso + sede.getCodigo() + " - " + sede.getMunicipio() + "\n";
            String resultadoCorreo = correo.enviar(
                    sede.getCorreoCoordinador(),
                    "Alerta: sede aislada",
                    "La sede " + sede.getCodigo()
                            + " quedó aislada de la red habilitada.");
            if (!resultadoCorreo.isEmpty()) {
                aviso = aviso + "No se pudo notificar a " + sede.getCodigo()
                        + ": " + resultadoCorreo + "\n";
            }
            auxiliar = auxiliar.getLink();
        }
        mostrarDialogoDesplazable(
                aviso, "R16 - Cambiar estado", JOptionPane.WARNING_MESSAGE);
    }

    private static void r17MostrarRed() {
        if (red.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null, "La red no tiene sedes cargadas.",
                    "R17 - Mostrar red", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        mostrarDialogoDesplazable(
                red.mostrarRed(), "R17 - Mostrar red", JOptionPane.INFORMATION_MESSAGE);
    }

    private static void r18ConsultarMejorRuta() {
        String origen = seleccionarCodigoSede(
                "Seleccione la sede de origen:", "R18 - Mejor ruta");
        String destino = seleccionarCodigoSede(
                "Seleccione la sede de destino:", "R18 - Mejor ruta");
        if (origen == null || destino == null) {
            return;
        }

        Ruta ruta = red.rutaMasCorta(origen, destino);
        if (ruta == null) {
            JOptionPane.showMessageDialog(
                    null, "No existe una ruta habilitada entre esas sedes.",
                    "R18 - Mejor ruta", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String texto = "Ruta: " + ruta.getSecuenciaSedes() + "\n"
                + "Distancia total: " + ruta.getDistanciaEnKilometros() + " km\n"
                + "Tiempo total: " + ruta.getTiempoEnMinutos() + " minutos\n"
                + "Peajes: $" + String.format("%.0f", ruta.getValorPeajes());
        mostrarDialogoDesplazable(
                texto, "R18 - Mejor ruta", JOptionPane.INFORMATION_MESSAGE);
    }

    private static void r19RadicarPqr() {
        String documento = pedirTexto(
                "Documento del cliente:",
                "R19 - Radicar PQR");
        if (documento == null) {
            return;
        }

        Node nodoCliente = clientes.buscarClientePorDocumento(documento);
        if (nodoCliente == null) {
            JOptionPane.showMessageDialog(
                    null,
                    "El cliente no está registrado.",
                    "R19 - Radicar PQR",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        Cliente cliente = (Cliente) nodoCliente.getData();

        String[] tipos = {
            "Petición",
            "Queja",
            "Reclamo",
            "Sugerencia"
        };
        String tipo = (String) JOptionPane.showInputDialog(
                null,
                "Tipo de PQR:",
                "R19 - Radicar PQR",
                JOptionPane.QUESTION_MESSAGE,
                null,
                tipos,
                tipos[0]);
        if (tipo == null) {
            return;
        }

        String guia = pedirTexto(
                "Número de guía relacionada (puede quedar vacío):",
                "R19 - Radicar PQR");
        if (guia == null) {
            return;
        }

        String descripcion = pedirTexto(
                "Descripción:",
                "R19 - Radicar PQR");
        if (descripcion == null || descripcion.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null,
                    "La descripción no puede quedar vacía.",
                    "R19 - Radicar PQR",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int radicado = r19GenerarRadicado();
        PQR pqr = new PQR(
                radicado,
                cliente.getDocumento(),
                guia.trim(),
                tipo,
                descripcion,
                LocalDate.now().toString(),
                "Abierta");
        pqrPendientes.Enqueue(pqr);
        pqrHistorico.AddLast(pqr);

        String mensajeCorreo = "Tu PQR fue radicada en RutaExpress.\n"
                + "Radicado: " + radicado + "\n"
                + "Tipo: " + tipo + "\n"
                + "Fecha: " + pqr.getFechaRadicacion();
        String errorCorreo = correo.enviar(
                cliente.getCorreo(),
                "PQR radicada - " + radicado,
                mensajeCorreo);

        String resultado = "PQR radicada correctamente.\n"
                + "Radicado: " + radicado + "\n"
                + "Cliente: " + cliente.getNombre() + "\n"
                + "Tipo: " + tipo + "\n"
                + "Estado: Abierta";
        if (!errorCorreo.isEmpty()) {
            resultado = resultado
                    + "\nNo se pudo enviar el correo: " + errorCorreo;
        }
        mostrarDialogoDesplazable(
                resultado,
                "R19 - PQR radicada",
                errorCorreo.isEmpty()
                        ? JOptionPane.INFORMATION_MESSAGE
                        : JOptionPane.WARNING_MESSAGE);
    }

    private static int r19GenerarRadicado() {
        int radicado = 100000;
        Node auxiliar = pqrPendientes.getFirst();
        while (auxiliar != null) {
            PQR pqr = (PQR) auxiliar.getData();
            if (pqr.getNumeroDePeticion() >= radicado) {
                radicado = pqr.getNumeroDePeticion() + 1;
            }
            auxiliar = auxiliar.getLink();
        }
        return radicado;
    }

    private static void r20AtenderPqr() {
        if (pqrPendientes.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null,
                    "No hay PQR pendientes de atención.",
                    "R20 - Atender PQR",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        PQR pqr = (PQR) pqrPendientes.Dequeue();
        pqr.setEstado("En trámite");

        String funcionario = pedirTexto(
                "Nombre del funcionario:",
                "R20 - Atender PQR");
        if (funcionario == null) {
            pqrPendientes.Enqueue(pqr);
            return;
        }

        String anotacion = pedirTexto(
                "Anotación de seguimiento:",
                "R20 - Atender PQR");
        if (anotacion == null || anotacion.isEmpty()) {
            pqrPendientes.Enqueue(pqr);
            JOptionPane.showMessageDialog(
                    null,
                    "La PQR volvió al final porque no se agregó una anotación.",
                    "R20 - Atender PQR",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        pqr.getSeguimiento().AddLast(new SeguimientoPQR(
                LocalDateTime.now().toString(),
                funcionario.trim(),
                anotacion));

        String[] acciones = {
            "Cerrar PQR",
            "Dejar en trámite"
        };
        String accion = (String) JOptionPane.showInputDialog(
                null,
                "¿Cómo desea finalizar la atención?",
                "R20 - Atender PQR",
                JOptionPane.QUESTION_MESSAGE,
                null,
                acciones,
                acciones[0]);

        if (accion == null || accion.equals("Dejar en trámite")) {
            pqrPendientes.Enqueue(pqr);
            JOptionPane.showMessageDialog(
                    null,
                    "La PQR quedó en trámite y volvió al final de la cola.",
                    "R20 - Atender PQR",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        pqr.setEstado("Cerrada");
        String historial = r20CrearHistorial(pqr);
        Node nodoCliente = clientes.buscarClientePorDocumento(
                pqr.getDocumentoCliente());
        String errorCorreo = "";
        if (nodoCliente != null) {
            Cliente cliente = (Cliente) nodoCliente.getData();
            errorCorreo = correo.enviar(
                    cliente.getCorreo(),
                    "PQR cerrada - " + pqr.getNumeroDePeticion(),
                    "Tu PQR fue cerrada.\n"
                            + "Radicado: " + pqr.getNumeroDePeticion()
                            + "\n\nHistorial del trámite:\n"
                            + historial);
        } else {
            errorCorreo = "No se encontró el cliente asociado a la PQR.";
        }

        String resultado = "PQR atendida y cerrada.\n"
                + "Radicado: " + pqr.getNumeroDePeticion() + "\n"
                + "Estado: Cerrada\n\n"
                + "Historial:\n" + historial;
        if (!errorCorreo.isEmpty()) {
            resultado = resultado
                    + "\n\nNo se pudo enviar el correo al cliente: "
                    + errorCorreo;
        }
        mostrarDialogoDesplazable(
                resultado,
                "R20 - PQR cerrada",
                errorCorreo.isEmpty()
                        ? JOptionPane.INFORMATION_MESSAGE
                        : JOptionPane.WARNING_MESSAGE);
    }

    private static String r20CrearHistorial(PQR pqr) {
        String texto = "";
        Node auxiliar = pqr.getSeguimiento().getHead();
        while (auxiliar != null) {
            SeguimientoPQR seguimiento =
                    (SeguimientoPQR) auxiliar.getData();
            texto = texto + seguimiento.toString() + "\n";
            auxiliar = auxiliar.getLink();
        }
        if (texto.isEmpty()) {
            texto = "No hay anotaciones registradas.";
        }
        return texto;
    }

    private static void r21GenerarInforme() {
        List paquetes = arbolPaquetes.paquetesEnOrden();
        double pesoTotal = 0;
        int cantidadPaquetes = paquetes.Size();
        double pesoMayor = -1;
        String guiaPesoMayor = "";
        double ingresosEstandar = 0;
        double ingresosExpress = 0;
        double ingresosContraEntrega = 0;
        int vencidos = 0;
        Node auxiliar = paquetes.getHead();

        while (auxiliar != null) {
            Paquete paquete = (Paquete) auxiliar.getData();
            pesoTotal = pesoTotal + paquete.getPesoEnKilogramos();
            if (paquete.getPesoEnKilogramos() > pesoMayor) {
                pesoMayor = paquete.getPesoEnKilogramos();
                guiaPesoMayor = paquete.getNumeroDeGuia();
            }
            if (paquete.getTipoDeServicio().equalsIgnoreCase("Estándar")) {
                ingresosEstandar = ingresosEstandar + paquete.getCostoEnvio();
            } else if (paquete.getTipoDeServicio().equalsIgnoreCase("Express")) {
                ingresosExpress = ingresosExpress + paquete.getCostoEnvio();
            } else if (paquete.getTipoDeServicio().equalsIgnoreCase("Contra entrega")) {
                ingresosContraEntrega = ingresosContraEntrega
                        + paquete.getCostoEnvio();
            }
            if (paquete.estaVencido(LocalDate.now())) {
                vencidos++;
            }
            auxiliar = auxiliar.getLink();
        }

        double pesoPromedio = cantidadPaquetes == 0
                ? 0 : pesoTotal / cantidadPaquetes;

        double[] ingresosPorSede = new double[red.getVertices().Size()];
        Sede[] sedes = new Sede[red.getVertices().Size()];
        Node nodoSede = red.getVertices().getHead();
        int indiceSede = 0;
        while (nodoSede != null) {
            grafo.Vertex vertice = (grafo.Vertex) nodoSede.getData();
            sedes[indiceSede] = (Sede) vertice.getData();
            ingresosPorSede[indiceSede] = 0;
            indiceSede++;
            nodoSede = nodoSede.getLink();
        }

        auxiliar = paquetes.getHead();
        while (auxiliar != null) {
            Paquete paquete = (Paquete) auxiliar.getData();
            for (int i = 0; i < sedes.length; i++) {
                if (sedes[i].getCodigo().equalsIgnoreCase(
                        paquete.getCodigoSedeOrigen())) {
                    ingresosPorSede[i] = ingresosPorSede[i]
                            + paquete.getCostoEnvio();
                }
            }
            auxiliar = auxiliar.getLink();
        }

        String clienteMasEnvios = r21ClienteMasEnvios();
        String vehiculoMasKilometros = r21VehiculoMasKilometros();
        String ingresosPorSedeTexto = "";
        for (int i = 0; i < sedes.length; i++) {
            ingresosPorSedeTexto = ingresosPorSedeTexto
                    + sedes[i].getCodigo()
                    + " - " + sedes[i].getNombre()
                    + ": $" + String.format("%.0f", ingresosPorSede[i])
                    + "\n";
        }

        int pqrAbiertas = r21ContarPqrPorEstado("Abierta");
        int pqrTramite = r21ContarPqrPorEstado("En trámite");
        int pqrCerradas = r21ContarPqrPorEstado("Cerrada");
        int[] pqrPorTipo = r21ContarPqrPorTipo();

        String informe = "INFORME DE OPERACIÓN - RutaExpress\n"
                + "Fecha: " + LocalDate.now() + "\n\n"
                + "Ingresos por sede:\n"
                + (ingresosPorSedeTexto.isEmpty()
                        ? "No hay sedes registradas.\n"
                        : ingresosPorSedeTexto)
                + "\nIngresos por tipo de servicio:\n"
                + "Estándar: $" + String.format("%.0f", ingresosEstandar) + "\n"
                + "Express: $" + String.format("%.0f", ingresosExpress) + "\n"
                + "Contra entrega: $" + String.format("%.0f", ingresosContraEntrega)
                + "\n\nPaquete más pesado: "
                + (guiaPesoMayor.isEmpty() ? "No hay paquetes." : guiaPesoMayor)
                + " - " + String.format("%.2f", pesoMayor) + " kg\n"
                + "Peso promedio por paquete: "
                + String.format("%.2f", pesoPromedio) + " kg\n"
                + "Cliente con más envíos: " + clienteMasEnvios + "\n"
                + "Vehículo con más kilómetros: " + vehiculoMasKilometros + "\n"
                + "Paquetes vencidos: " + vencidos + "\n\n"
                + "PQR abiertas: " + pqrAbiertas + "\n"
                + "PQR en trámite: " + pqrTramite + "\n"
                + "PQR cerradas: " + pqrCerradas + "\n"
                + "PQR por tipo - Petición: " + pqrPorTipo[0] + "\n"
                + "PQR por tipo - Queja: " + pqrPorTipo[1] + "\n"
                + "PQR por tipo - Reclamo: " + pqrPorTipo[2] + "\n"
                + "PQR por tipo - Sugerencia: " + pqrPorTipo[3];

        String nombreArchivo = "informe_" + LocalDate.now() + ".txt";
        String errorArchivo = "";
        try {
            java.io.BufferedWriter escritor =
                    new java.io.BufferedWriter(
                            new java.io.FileWriter(nombreArchivo));
            escritor.write(informe);
            escritor.close();
        } catch (java.io.IOException excepcion) {
            errorArchivo = "No se pudo guardar " + nombreArchivo
                    + ": " + excepcion.getMessage();
        }

        String resultado = informe;
        if (!errorArchivo.isEmpty()) {
            resultado = resultado + "\n\n" + errorArchivo;
        } else {
            resultado = resultado + "\n\nInforme guardado en "
                    + nombreArchivo;
        }
        mostrarDialogoDesplazable(
                resultado,
                "R21 - Informe de operación",
                errorArchivo.isEmpty()
                        ? JOptionPane.INFORMATION_MESSAGE
                        : JOptionPane.WARNING_MESSAGE);
    }

    private static String r21ClienteMasEnvios() {
        if (clientes.isEmpty()) {
            return "No hay clientes.";
        }

        String documentoMayor = "";
        String nombreMayor = "";
        int cantidadMayor = -1;
        Node auxiliarCliente = clientes.getHead();
        while (auxiliarCliente != null) {
            Cliente cliente = (Cliente) auxiliarCliente.getData();
            int cantidad = cliente.getGuiaDePedidos().Size();
            if (cantidad > cantidadMayor) {
                cantidadMayor = cantidad;
                documentoMayor = cliente.getDocumento();
                nombreMayor = cliente.getNombre();
            }
            auxiliarCliente = auxiliarCliente.getLink();
        }
        if (cantidadMayor <= 0) {
            return "Ningún cliente tiene envíos.";
        }
        return nombreMayor + " (" + documentoMayor
                + ") - " + cantidadMayor + " envíos";
    }

    private static String r21VehiculoMasKilometros() {
        if (flota.isEmpty()) {
            return "No hay vehículos.";
        }

        Vehiculo vehiculoMayor = null;
        DoubleNode auxiliar = flota.getHead();
        while (auxiliar != null) {
            Vehiculo vehiculo = (Vehiculo) auxiliar.getData();
            if (vehiculoMayor == null
                    || vehiculo.getKilometrosRecorridos()
                            > vehiculoMayor.getKilometrosRecorridos()) {
                vehiculoMayor = vehiculo;
            }
            auxiliar = auxiliar.getNext();
        }
        if (vehiculoMayor == null) {
            return "No hay vehículos.";
        }
        return vehiculoMayor.getPlaca()
                + " - " + String.format("%.2f",
                        vehiculoMayor.getKilometrosRecorridos())
                + " km";
    }

    private static int r21ContarPqrPorEstado(String estado) {
        int cantidad = 0;
        Node auxiliar = pqrHistorico.getHead();
        while (auxiliar != null) {
            PQR pqr = (PQR) auxiliar.getData();
            if (pqr.getEstado().equalsIgnoreCase(estado)) {
                cantidad++;
            }
            auxiliar = auxiliar.getLink();
        }
        return cantidad;
    }

    private static int[] r21ContarPqrPorTipo() {
        int[] cantidades = new int[4];
        Node auxiliar = pqrHistorico.getHead();
        while (auxiliar != null) {
            PQR pqr = (PQR) auxiliar.getData();
            if (pqr.getEstado().equalsIgnoreCase("Cerrada")) {
                auxiliar = auxiliar.getLink();
                continue;
            }
            if (pqr.getTipo().equalsIgnoreCase("Petición")) {
                cantidades[0]++;
            } else if (pqr.getTipo().equalsIgnoreCase("Queja")) {
                cantidades[1]++;
            } else if (pqr.getTipo().equalsIgnoreCase("Reclamo")) {
                cantidades[2]++;
            } else if (pqr.getTipo().equalsIgnoreCase("Sugerencia")) {
                cantidades[3]++;
            }
            auxiliar = auxiliar.getLink();
        }
        return cantidades;
    }

    private static void mostrarDialogoDesplazable(
            String texto, String titulo, int tipoMensaje) {
        JTextArea areaTexto = new JTextArea(texto, 20, 60);
        areaTexto.setEditable(false);
        areaTexto.setLineWrap(true);
        areaTexto.setWrapStyleWord(true);
        areaTexto.setCaretPosition(0);

        JScrollPane panelDesplazable = new JScrollPane(areaTexto);
        panelDesplazable.setPreferredSize(new Dimension(600, 400));
        JOptionPane.showMessageDialog(
                null, panelDesplazable, titulo, tipoMensaje);
    }

    private static String pedirTexto(String pregunta, String titulo) {
        String texto = JOptionPane.showInputDialog(
                null, pregunta, titulo, JOptionPane.QUESTION_MESSAGE);
        if (texto == null) {
            return null;
        }
        return texto.trim();
    }

    private static String seleccionarCodigoSede(String pregunta, String titulo) {
        int cantidadSedes = red.getVertices().Size();
        if (cantidadSedes == 0) {
            JOptionPane.showMessageDialog(
                    null,
                    "No hay sedes registradas para seleccionar.",
                    titulo,
                    JOptionPane.WARNING_MESSAGE);
            return null;
        }

        String[] codigos = new String[cantidadSedes];
        String[] opciones = new String[cantidadSedes];
        Node auxiliar = red.getVertices().getHead();
        int posicion = 0;
        while (auxiliar != null) {
            grafo.Vertex vertice = (grafo.Vertex) auxiliar.getData();
            Sede sede = (Sede) vertice.getData();
            codigos[posicion] = sede.getCodigo();
            opciones[posicion] = sede.getCodigo() + " - " + sede.getNombre();
            posicion++;
            auxiliar = auxiliar.getLink();
        }

        String opcion = (String) JOptionPane.showInputDialog(
                null,
                pregunta,
                titulo,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]);
        if (opcion == null) {
            return null;
        }

        for (int i = 0; i < opciones.length; i++) {
            if (opcion.equals(opciones[i])) {
                return codigos[i];
            }
        }
        return null;
    }

    private static void r14CargarRedInicial(boolean mostrarConfirmacion) {
        try {
            red = archivoRed.cargar("red.txt");
            if (mostrarConfirmacion) {
                JOptionPane.showMessageDialog(
                        null,
                        "Red cargada: " + red.SizeVertex() + " sedes y "
                                + red.SizeEdge() + " vías.",
                        "R14 - Cargar red", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (java.io.IOException excepcion) {
            JOptionPane.showMessageDialog(
                    null,
                    "No se pudo cargar red.txt.\n" + excepcion.getMessage(),
                    "R14 - Cargar red", JOptionPane.ERROR_MESSAGE);
        }
    }
}
