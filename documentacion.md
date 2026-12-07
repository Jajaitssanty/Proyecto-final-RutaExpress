# Documentación del proyecto

## Estructuras principales

- `List` y `Node`: lista simple para clientes, guías e históricos.
- `DoubleList` y `DoubleNode`: flota ordenada por placa.
- `Queue`: cola FIFO de despacho y PQR.
- `Stack`: pila LIFO de paquetes cargados.
- `Graph` y `Vertex`: red de sedes y vías.
- `BinaryTree` y `BinaryNode`: paquetes ordenados por guía.
- `ArbolTernario` y `NodoTernario`: búsqueda de nombres por prefijo.

## Reglas especiales

- Un paquete admitido es la misma instancia en el árbol y en la cola de la sede.
- Las cargas de vehículos usan una pila.
- R12 marca los paquetes como “En ruta”.
- R13 registra entregas y devoluciones.
- R19-R20 usan una cola FIFO para las PQR.
- R21 crea el informe diario.

## Correos

La cuenta y el estado de envío se leen de `correo.properties`. Gmail API usa OAuth de escritorio con el alcance `gmail.send`; las credenciales descargadas y los tokens se mantienen localmente en `credentials.json` y `tokens/`, excluidos de Git. Los correos aceptados por la API se agregan a `evidencias.txt` con fecha, destinatario, asunto y contenido. Los errores se muestran en la interfaz y no impiden que la operación quede registrada.
