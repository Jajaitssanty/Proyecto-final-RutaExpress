# Contexto del proyecto

## Objetivo

RutaExpress necesita un sistema de consola o interfaz grafica para administrar sedes, vias, clientes, paquetes, vehiculos y PQR en el departamento de Antioquia.

El sistema debe permitir que la operacion continúe aunque un correo electronico no pueda enviarse. Un error de correo debe mostrarse al usuario y quedar registrado.

## Reglas del proyecto

- Los estudiantes deben implementar las estructuras de datos manualmente.
- No se pueden usar `java.util` ni estructuras de Java como `ArrayList`, `LinkedList`, `HashMap`, `Stack`, `Queue` o `TreeMap` sin aprobacion previa.
- El desarrollo se hará requerimiento por requerimiento. No se busca optimizar el número de cambios ni avanzar por bloques enormes.
- Cada cambio debe hacerse de forma clara y fácil de explicar.
- Los datos de correo deben leerse desde un archivo de configuracion y no escribirse dentro del codigo Java.
- La red inicial debe cargarse desde un archivo de texto.
- El informe de la operacion debe guardarse en un archivo de texto.
- Los cambios deben ser faciles de explicar por el estudiante y mantener una logica similar a `src/List.java`.
- Se trabaja en Java; toda la interfaz visual se construye con cuadros de dialogo `JOptionPane`.
- La pantalla principal organiza los 21 requerimientos en dos menus desplegables: grupo funcional y accion. Los grupos corresponden a Clientes, Paquetes, Flota, Red de sedes, PQR y Reportes.
- R14-R18 ya permiten cargar y consultar la red de sedes y vias.
- Los requerimientos que aun no tienen logica muestran una ventana informativa hasta su implementacion.

## Estructuras necesarias

- Grafo ponderado para sedes y vias.
- Cola propia dentro de cada sede para los paquetes pendientes.
- Lista simple propia para clientes.
- Lista simple dentro de cada cliente para sus guias.
- Arbol ternario para buscar nombres de clientes por las primeras letras.
- Arbol binario de busqueda propio para paquetes ordenados por numero de guia.
- Lista simple dentro de cada paquete para el historial de rastreo.
- Lista doblemente enlazada propia y ordenada por placa para la flota.
- Pila propia dentro de cada vehiculo para los paquetes cargados.
- Cola propia para atender PQR en orden de llegada.
- Lista propia dentro de cada PQR para las anotaciones de seguimiento.

## Clases principales actuales

- `src/main/Main.java`: punto de inicio, bienvenida, menu principal y logica visual actual.
- `src/estructuras/List.java` y `src/estructuras/Node.java`: lista simple y nodo enlazado.
- `src/estructuras/DoubleList.java` y `src/estructuras/DoubleNode.java`: lista doblemente enlazada.
- `src/estructuras/Queue.java`: cola FIFO implementada manualmente.
- `src/estructuras/Stack.java`: pila LIFO implementada manualmente.
- `src/grafo/Graph.java` y `src/grafo/Vertex.java`: grafo de sedes y vias.
- `src/modelos/Via.java`: datos de una via.
- `src/modelos/Sede.java`: datos de sede, capacidad de bodega y cola de paquetes.
- `src/archivos/ArchivoRed.java`: lectura del archivo de la red inicial.
- `src/modelos/Cliente.java`: datos del cliente y lista de guias.
- `src/modelos/Paquete.java`: datos completos de admision, guia, estado, costo e historial.
- `src/modelos/EventoRastreo.java`: fecha y hora, sede, descripcion y responsable de un evento.
- `src/archivos/ArchivoPaquetes.java`: lectura y escritura de paquetes en `paquetes.txt`.
- `src/modelos/Vehiculo.java`: datos del conductor y pila de paquetes.
- `src/modelos/PQR.java`: peticion y lista de seguimiento.
- `src/arbolbinario/BinaryTree.java` y `src/arbolbinario/BinaryNode.java`: arbol binario de busqueda.
- `src/arbolternario/ArbolTernario.java` y `src/arbolternario/NodoTernario.java`: arbol ternario.

## Estado de implementacion

Existe una base manual de estructuras y modelos. `Main` ya permite crear sedes y mostrarlas en una ventana de dialogo.
R1 esta implementado con dialogos `JOptionPane`. La lista simple guarda el objeto cliente, el
documento se valida sin repetir y el objeto cliente se agrega al arbol ternario.
Los clientes se guardan y cargan desde `clientes.txt` mediante `src/archivos/ArchivoClientes.java`;
cada linea almacena sus campos separados por punto y coma y las guias separadas por `|`.
El archivo de ejemplo contiene 20 clientes ficticios para probar la carga y consulta; sus guias
estan vacias inicialmente.
El correo de bienvenida usa SMTP y la configuracion se lee de `correo.properties`; si no puede
enviarse, el registro queda guardado y la interfaz muestra el error sin detener la operacion.
La interfaz visual esta reunida en `src/main/Main.java` y usa unicamente `JOptionPane`: contiene
la bienvenida, el menu con los grupos y acciones de requerimientos, y los dialogos de R1 y R15.
Los metodos que ejecutan requerimientos llevan el codigo al inicio del nombre, por ejemplo
`r1RegistrarCliente`, `r3ConsultarHistorialCliente` y `r18ConsultarMejorRuta`, para que sus llamadas
desde el menu sean faciles de relacionar con el enunciado.
Los resultados que pueden ocupar varias lineas (busqueda de clientes, historial, red y rutas)
se muestran en un `JOptionPane` con un area de texto desplazable. En los listados, cada cliente
y cada sede se separan con una linea en blanco para distinguir los objetos.
R2 permite escribir un prefijo y muestra los clientes coincidentes en orden alfabetico mediante
una busqueda recursiva en el arbol ternario. Si varios clientes comparten nombre, se muestran
todos sus objetos.
R3 esta implementado. Consulta por documento los datos del cliente y recorre con un ciclo `for`
la lista simple de guias registradas. Por cada guia busca su paquete y muestra el estado y costo;
al finalizar suma los costos pagados y muestra el total del cliente.
R4 esta implementado. Solicita los datos del remitente, destinatario y paquete; valida que el
cliente y las sedes existan y que haya una ruta habilitada. Genera una guia unica de 9 digitos,
calcula peso volumetrico, peso facturable, costo y fecha maxima de entrega. Rechaza el envio si la
bodega de origen no tiene capacidad e intenta alertar a su coordinador por correo. Si lo admite,
crea el evento inicial de rastreo y guarda la misma instancia del paquete en el arbol binario y en
la cola de despacho de la sede de origen; tambien agrega la guia al cliente y actualiza
`clientes.txt` y `paquetes.txt`. El remitente recibe por correo la guia y el detalle del costo;
los errores de correo o de guardado se muestran sin detener la operacion.
La compilacion y una prueba de humo verificaron la carga de 12 sedes y 18 vias, una ruta de
`MED01` a `ENV01` de 12.5 km, y que arbol y cola conservan la misma instancia del paquete.
R5 esta implementado. Carga los paquetes de `paquetes.txt` al iniciar y reconstruye el arbol,
las colas de origen y las guias de cada cliente. Busca por guia en el arbol binario y muestra
todos los datos y eventos de rastreo, cada evento en una linea y en orden cronologico. Compara
la fecha actual con el plazo del servicio y muestra el estado como vencido si el paquete no ha
sido entregado y ya supero su fecha maxima; un paquete entregado no se marca vencido. El archivo
incluye tres registros ficticios para probar los estados admitido, vencido y entregado.
R6 esta implementado. Recibe el estado que se desea consultar y usa
`BinaryTree.paquetesEnOrden()` para recorrer el arbol binario en orden recursivo y obtener los
paquetes de menor a mayor numero de guia. Permite consultar todos los paquetes o filtrar por
Admitido, En ruta, Entregado, Devuelto y Vencido. Los paquetes vencidos se identifican con la
misma regla de R5: no estan entregados y ya superaron su fecha maxima.
R7 esta implementado. Usa metodos recursivos en `BinaryTree` para contar los paquetes,
calcular la altura y contar las hojas del arbol binario. Las guias menor y mayor se encuentran
recorriendo la rama izquierda y la rama derecha, porque el arbol esta ordenado por numero de guia.
El resultado se muestra en una ventana `JOptionPane`.
R8 esta implementado. Solicita el codigo de una sede, busca su objeto dentro del grafo y recorre
la cola propia de paquetes desde el primero que debe salir. Muestra cada guia en ese orden, el
peso total almacenado, la capacidad y el porcentaje de ocupacion. Si la ocupacion supera el 80 %
el resultado se muestra como alerta.
En R8 la sede se selecciona mediante un menu desplegable de `JOptionPane`. Las opciones muestran
el codigo y el nombre de cada sede, construidas a partir de los vertices que existen en el grafo.
R9 esta implementado. Solicita los datos del vehiculo y del conductor con cuadros `JOptionPane`,
incluye menus desplegables para el tipo de vehiculo, el estado y la sede base. Valida que la
placa no se repita y guarda el objeto en una `DoubleList` llamada flota, insertandolo ordenado
por placa. Cada vehiculo conserva una `Stack` para su carga de paquetes. Los datos de conductor
quedan almacenados dentro del objeto `Vehiculo` junto con sus capacidades y kilometros recorridos.
R10 esta implementado. Permite recorrer la flota en una lista doblemente enlazada y navegar hacia
adelante o hacia atras. Primero ofrece un filtro general, por sede base o por estado. La sede y el
estado se seleccionan con menus desplegables de `JOptionPane`. Al mostrar cada vehiculo se presentan
sus datos, capacidades, estado, kilometros y datos del conductor.
R11 esta implementado. Permite seleccionar solo un vehiculo disponible y carga paquetes desde la
bodega de su sede base para una ruta habilitada hasta una sede destino. Conserva en su posicion
original los paquetes fuera de la ruta, los que exceden peso o volumen y los paquetes que una moto
no puede transportar por peso mayor a 10 kg o por ser fragiles. La carga usa la pila del vehiculo
de modo que el ultimo en subir sea el primer paquete de la primera sede que aparece en la ruta.
R12 esta implementado. Permite despachar solo un vehiculo disponible que tenga paquetes cargados,
cambia su estado a En ruta y actualiza cada paquete y su historial con el evento de despacho.
Calcula la ruta entre la sede base y el destino mas lejano cargado, permite indicar el precio del
galon y estima el costo de combustible. Envia la hoja de ruta al conductor y un aviso a cada
destinatario. Los errores de correo y de guardado se muestran sin impedir el despacho.
R13 esta implementado. Permite seleccionar un vehiculo en ruta y registrar entregas por cada sede
de su recorrido. Extrae temporalmente la pila de paquetes, informa cuantos paquetes hay encima del
paquete solicitado y permite reconstruirla. Una entrega exitosa cambia el estado a Entregado,
crea el evento de rastreo y envia confirmacion al remitente y destinatario. Un paquete no entregado
cambia a Devuelto y intenta regresar a la cola de su sede origen si la bodega tiene capacidad.
Si no hay capacidad, notifica al coordinador de esa sede.
R14-R18 estan implementados como base para admitir paquetes:

- R14 carga `red.txt` al iniciar y permite volver a cargarlo desde el menu. El archivo incluido
  tiene 12 sedes y 18 vias.
- R15 permite agregar sedes con su codigo, datos y capacidad de bodega, y agregar vias sin repetir
  la conexion entre dos sedes existentes.
- R16 permite habilitar o cerrar una via, identifica las sedes que ya no tienen ruta desde la
  sede principal e intenta notificar a sus coordinadores por correo.
- R17 muestra sedes, vecinas, distancia, tiempo, peajes y estado de las vias.
- R18 calcula la ruta de menor distancia usando unicamente vias habilitadas; muestra sedes,
  kilometros, minutos y peajes.
Las sedes y vias agregadas o modificadas desde R15 y R16 se conservan solo durante la ejecucion;
la persistencia de esos cambios en `red.txt` queda pendiente.

R19 esta implementado. Valida que el cliente exista, registra documento, guia relacionada opcional,
tipo, descripcion, fecha, estado y seguimientos. La PQR se agrega a una cola FIFO y recibe un numero
de radicado generado sin repetir. Si el correo falla, la PQR conserva su registro y el usuario recibe
el error sin detener la operacion.

R20 esta implementado. Atiende la PQR mas antigua de la cola, permite agregar fecha, funcionario y
anotacion. Una PQR cerrada se elimina de la cola y envia al cliente el historial completo. Una PQR
que no se cierra conserva su estado En tramite y vuelve al final de la cola.

R21 esta implementado. Muestra y guarda informe_AAAA-MM-DD.txt con ingresos por sede, ingresos por
tipo de servicio, paquete mas pesado, peso promedio, cliente con mas envios, vehiculo con mas
kilometros, paquetes vencidos y cantidades de PQR abiertas por tipo y estado.

Todos los requerimientos funcionales R1-R21 tienen una ruta desde el menu principal.

La entrega exige tambien:

- proyecto completo sustentado funcionando;
- codigo fuente con cada estructura propia en su propia clase;
- `red.txt` con minimo 12 sedes y 18 vias entre municipios reales de Antioquia;
- diagrama de clases que muestre estructuras contenidas en sus nodos;
- sustentacion con envio de correos reales.

## Reglas clave detectadas

- El grafo debe conservar el objeto completo de cada sede en sus vertices.
- Los vertices se comunican con las vias y usan solo vias habilitadas para calcular rutas.
- Un paquete admitido debe ser el mismo objeto en el arbol de paquetes y en la cola de despacho.
- El arbol ternario debe guardar nombres de clientes y permitir busqueda por prefijo en orden alfabetico.
- El arbol binario debe usar el numero de guia como clave de 9 digitos.
- La lista doble de vehiculos debe recorrer hacia adelante y hacia atras y ordenarse por placa.
- La pila de paquetes de un vehiculo debe usar el ultimo cargado como primero bajado.
- La cola de PQR atiende la mas antigua y devuelve al final las PQR que no se cierran.

## Costos y configuracion

- Tarifa base estandar: $8.000.
- Tarifa base express: $15.000.
- Tarifa base contra entrega: $10.000 mas el 2 % del valor declarado.
- Recargo fragil: 10 % del subtotal.
- Precio inicial del galon: $15.800.
- Plazo estandar: 3 dias.
- Plazo express: 1 dia.
- Peso volumetrico: largo x ancho x alto / 5000.
- Peso facturable: mayor entre peso real y peso volumetrico.
- Contra entrega conserva el costo base de $10.000 y agrega el 2 % del valor declarado.
- Costo combustible: kilometros de ruta / rendimiento del vehiculo x precio del galon.

## Archivos requeridos

- `red.txt`: red inicial y sedes/vias.
- `clientes.txt`: registros persistentes de clientes.
- `paquetes.txt`: paquetes admitidos y sus eventos de rastreo.
- Archivo de configuracion de correo: cuenta, servidor y contrasena fuera del codigo fuente.
- `informe_AAAA-MM-DD.txt`: informe generado por R21.
- Si existe un archivo no encontrado al iniciar, debe informarse al usuario y permitirse la carga posterior.

## Decisiones pendientes

No se han definido por el enunciado:

- nombre final de los campos adicionales de interfaz;
- formato exacto de persistencia de paquetes y PQR aparte de `red.txt`;
- proveedor SMTP y puerto que usara el equipo;
- persistencia en `red.txt` de las sedes y vias nuevas o modificadas desde la interfaz;
- asignacion inicial de vehiculos y conductores.
