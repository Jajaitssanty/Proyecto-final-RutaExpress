package arbolbinario;

import estructuras.List;
import modelos.Paquete;

public class BinaryTree {
    private BinaryNode root;

    public BinaryTree() {
    }
    
    public boolean isEmpty()
    {
        return root==null;
    }

    public boolean agregarPaquete(Paquete paquete) {
        if (paquete == null || paquete.getNumeroDeGuia() == null) {
            return false;
        }
        if (isEmpty()) {
            root = new BinaryNode(paquete);
            return true;
        }
        return agregarPaquete(root, paquete);
    }

    private boolean agregarPaquete(BinaryNode auxiliar, Paquete paquete) {
        Paquete paqueteDelNodo = (Paquete) auxiliar.getData();
        int comparacion = paquete.getNumeroDeGuia()
                .compareTo(paqueteDelNodo.getNumeroDeGuia());

        if (comparacion == 0) {
            return false;
        }
        if (comparacion < 0) {
            if (auxiliar.getLeft() == null) {
                auxiliar.setLeft(new BinaryNode(paquete));
                return true;
            }
            return agregarPaquete(auxiliar.getLeft(), paquete);
        }
        if (auxiliar.getRight() == null) {
            auxiliar.setRight(new BinaryNode(paquete));
            return true;
        }
        return agregarPaquete(auxiliar.getRight(), paquete);
    }

    public Paquete buscarPaquete(String numeroDeGuia) {
        BinaryNode nodo = buscarPaquete(root, numeroDeGuia);
        if (nodo == null) {
            return null;
        }
        return (Paquete) nodo.getData();
    }

    private BinaryNode buscarPaquete(BinaryNode auxiliar, String numeroDeGuia) {
        if (auxiliar == null) {
            return null;
        }

        Paquete paquete = (Paquete) auxiliar.getData();
        int comparacion = numeroDeGuia.compareTo(paquete.getNumeroDeGuia());
        if (comparacion == 0) {
            return auxiliar;
        }
        if (comparacion < 0) {
            return buscarPaquete(auxiliar.getLeft(), numeroDeGuia);
        }
        return buscarPaquete(auxiliar.getRight(), numeroDeGuia);
    }

    public List paquetesEnOrden() {
        List paquetes = new List();
        paquetesEnOrden(root, paquetes);
        return paquetes;
    }

    private void paquetesEnOrden(BinaryNode auxiliar, List paquetes) {
        if (auxiliar != null) {
            paquetesEnOrden(auxiliar.getLeft(), paquetes);
            paquetes.AddLast(auxiliar.getData());
            paquetesEnOrden(auxiliar.getRight(), paquetes);
        }
    }

    public int cantidadPaquetes() {
        return cantidadPaquetes(root);
    }

    private int cantidadPaquetes(BinaryNode auxiliar) {
        if (auxiliar == null) {
            return 0;
        }
        return 1 + cantidadPaquetes(auxiliar.getLeft())
                + cantidadPaquetes(auxiliar.getRight());
    }

    public int alturaArbol() {
        return alturaArbol(root);
    }

    private int alturaArbol(BinaryNode auxiliar) {
        if (auxiliar == null) {
            return 0;
        }
        int alturaIzquierda = alturaArbol(auxiliar.getLeft());
        int alturaDerecha = alturaArbol(auxiliar.getRight());
        if (alturaIzquierda > alturaDerecha) {
            return 1 + alturaIzquierda;
        }
        return 1 + alturaDerecha;
    }

    public String guiaMenor() {
        if (root == null) {
            return "";
        }
        return guiaMenor(root);
    }

    private String guiaMenor(BinaryNode auxiliar) {
        if (auxiliar.getLeft() == null) {
            Paquete paquete = (Paquete) auxiliar.getData();
            return paquete.getNumeroDeGuia();
        }
        return guiaMenor(auxiliar.getLeft());
    }

    public String guiaMayor() {
        if (root == null) {
            return "";
        }
        return guiaMayor(root);
    }

    private String guiaMayor(BinaryNode auxiliar) {
        if (auxiliar.getRight() == null) {
            Paquete paquete = (Paquete) auxiliar.getData();
            return paquete.getNumeroDeGuia();
        }
        return guiaMayor(auxiliar.getRight());
    }

    public int cantidadHojas() {
        return cantidadHojas(root);
    }

    private int cantidadHojas(BinaryNode auxiliar) {
        if (auxiliar == null) {
            return 0;
        }
        if (auxiliar.getLeft() == null && auxiliar.getRight() == null) {
            return 1;
        }
        return cantidadHojas(auxiliar.getLeft())
                + cantidadHojas(auxiliar.getRight());
    }
}
