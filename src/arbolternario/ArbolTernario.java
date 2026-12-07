package arbolternario;

import estructuras.List;
import modelos.Cliente;

public class ArbolTernario {
    private NodoTernario raiz;

    public ArbolTernario() {
    }
    private boolean estaVacio() {
        return raiz == null;
    }

    public void agregarCliente(Cliente cliente) {
        if (estaVacio()) {
            raiz = new NodoTernario(cliente);
        } else {
            agregarCliente(cliente, raiz);
        }
    }

    private void agregarCliente(Cliente cliente, NodoTernario auxiliar) {
        if (auxiliar != null) {
            Cliente clienteDelNodo = (Cliente) auxiliar.getData();
            int comparacion = clienteDelNodo.getNombre().compareToIgnoreCase(cliente.getNombre());

            if (comparacion > 0) {
                if (auxiliar.getIzquierda() == null) {
                    auxiliar.setIzquierda(new NodoTernario(cliente));
                } else {
                    agregarCliente(cliente, auxiliar.getIzquierda());
                }
            } else if (comparacion < 0) {
                if (auxiliar.getDerecha() == null) {
                    auxiliar.setDerecha(new NodoTernario(cliente));
                } else {
                    agregarCliente(cliente, auxiliar.getDerecha());
                }
            } else {
                if (auxiliar.getCentro() == null) {
                    auxiliar.setCentro(new NodoTernario(cliente));
                } else {
                    agregarCliente(cliente, auxiliar.getCentro());
                }
            }
        }
    }

    public List buscarPorPrefijo(String prefijo) {
        List clientesEncontrados = new List();
        if (prefijo != null && !prefijo.trim().isEmpty()) {
            buscarPorPrefijo(raiz, prefijo.trim(), clientesEncontrados);
        }
        return clientesEncontrados;
    }

    private void buscarPorPrefijo(NodoTernario auxiliar,String prefijo,List clientesEncontrados) {
        if (auxiliar != null) {
            Cliente cliente = (Cliente) auxiliar.getData();
            String nombre = cliente.getNombre();
            boolean empiezaConPrefijo = nombre.length() >= prefijo.length()
                    && nombre.substring(0, prefijo.length()).equalsIgnoreCase(prefijo);

            if (empiezaConPrefijo) {
                buscarPorPrefijo(auxiliar.getIzquierda(), prefijo, clientesEncontrados);
                clientesEncontrados.AddLast(cliente);
                buscarPorPrefijo(auxiliar.getCentro(), prefijo, clientesEncontrados);
                buscarPorPrefijo(auxiliar.getDerecha(), prefijo, clientesEncontrados);
            } else if (prefijo.compareToIgnoreCase(nombre) < 0) {
                buscarPorPrefijo(auxiliar.getIzquierda(), prefijo, clientesEncontrados);
            } else {
                buscarPorPrefijo(auxiliar.getDerecha(), prefijo, clientesEncontrados);
            }
        }
    }

}
