package grafo;

import estructuras.List;
import estructuras.Node;
import modelos.Ruta;
import modelos.Sede;
import modelos.Via;

public class Graph {
    private List vertexs;
    private List vias;

    public Graph() {
        vertexs = new List();
        vias = new List();
    }
    
    public boolean isEmpty()
    {
        return vertexs.isEmpty();
    }
    
    public boolean AddVertex(Object obj)
    {
        Vertex v = vertexs.SearchV(obj);
        if(v==null)
        {
            vertexs.AddLast(new Vertex(obj));
            return true;
        }
        return false;
    }

    public boolean agregarSede(Sede sede) {
            if (sede == null || sede.getCodigo().trim().isEmpty()
                    || buscarSedePorCodigo(sede.getCodigo()) != null) {
                return false;
            }
            vertexs.AddLast(new Vertex(sede));
            return true;
        }

        public Sede buscarSedePorCodigo(String codigo) {
            Node auxiliar = vertexs.getHead();
            while (auxiliar != null) {
                Vertex vertex = (Vertex) auxiliar.getData();
                Sede sede = (Sede) vertex.getData();
                if (sede.getCodigo().equalsIgnoreCase(codigo.trim())) {
                    return sede;
                }
                auxiliar = auxiliar.getLink();
            }
            return null;
        }

        public boolean agregarVia(Via via) {
            if (via == null
                    || via.getDistanciaEnKilometros() < 0
                    || via.getTiempo() < 0
                    || via.getPeajes() < 0
                    || buscarSedePorCodigo(via.getCodigoOrigen()) == null
                    || buscarSedePorCodigo(via.getCodigoDestino()) == null
                    || buscarVia(via.getCodigoOrigen(), via.getCodigoDestino()) != null) {
                return false;
            }

            Sede origen = buscarSedePorCodigo(via.getCodigoOrigen());
            Sede destino = buscarSedePorCodigo(via.getCodigoDestino());
            if (!AddEdge(origen, destino)) {
                return false;
            }
            vias.AddLast(via);
            return true;
        }

        public Via buscarVia(String codigoOrigen, String codigoDestino) {
            Node auxiliar = vias.getHead();
            while (auxiliar != null) {
                Via via = (Via) auxiliar.getData();
                boolean mismaDireccion = via.getCodigoOrigen().equalsIgnoreCase(codigoOrigen)
                        && via.getCodigoDestino().equalsIgnoreCase(codigoDestino);
                boolean direccionInversa = via.getCodigoOrigen().equalsIgnoreCase(codigoDestino)
                        && via.getCodigoDestino().equalsIgnoreCase(codigoOrigen);
                if (mismaDireccion || direccionInversa) {
                    return via;
                }
                auxiliar = auxiliar.getLink();
            }
            return null;
        }

        public List getVertices() {
            return vertexs;
        }

        public List getVias() {
            return vias;
        }

        public Ruta rutaMasCorta(String codigoOrigen, String codigoDestino) {
            int cantidadVertices = vertexs.Size();
            Vertex[] vertices = new Vertex[cantidadVertices];
            double[] distancias = new double[cantidadVertices];
            boolean[] procesados = new boolean[cantidadVertices];
            int[] anteriores = new int[cantidadVertices];

            Node auxiliar = vertexs.getHead();
            int posicion = 0;
            int indiceOrigen = -1;
            int indiceDestino = -1;
            while (auxiliar != null) {
                Vertex vertex = (Vertex) auxiliar.getData();
                vertices[posicion] = vertex;
                Sede sede = (Sede) vertex.getData();
                if (sede.getCodigo().equalsIgnoreCase(codigoOrigen)) {
                    indiceOrigen = posicion;
                }
                if (sede.getCodigo().equalsIgnoreCase(codigoDestino)) {
                    indiceDestino = posicion;
                }
                distancias[posicion] = Double.MAX_VALUE;
                anteriores[posicion] = -1;
                posicion++;
                auxiliar = auxiliar.getLink();
            }

            if (indiceOrigen == -1 || indiceDestino == -1) {
                return null;
            }

            distancias[indiceOrigen] = 0;
            for (int paso = 0; paso < cantidadVertices; paso++) {
                int indiceActual = obtenerIndiceMenor(distancias, procesados);
                if (indiceActual == -1) {
                    break;
                }
                if (indiceActual == indiceDestino) {
                    break;
                }

                procesados[indiceActual] = true;
                Node vecinoAuxiliar = vertices[indiceActual].getAdjacency().getHead();
                while (vecinoAuxiliar != null) {
                    Vertex vecino = (Vertex) vecinoAuxiliar.getData();
                    Sede sedeActual = (Sede) vertices[indiceActual].getData();
                    Sede sedeVecina = (Sede) vecino.getData();
                    int indiceVecino = buscarIndice(vertices, sedeVecina.getCodigo());
                    Via via = buscarVia(sedeActual.getCodigo(), sedeVecina.getCodigo());

                    if (indiceVecino >= 0 && via != null
                            && via.getEstado().equalsIgnoreCase("HABILITADA")
                            && !procesados[indiceVecino]) {
                        double nuevaDistancia = distancias[indiceActual]
                                + via.getDistanciaEnKilometros();
                        if (nuevaDistancia < distancias[indiceVecino]) {
                            distancias[indiceVecino] = nuevaDistancia;
                            anteriores[indiceVecino] = indiceActual;
                        }
                    }
                    vecinoAuxiliar = vecinoAuxiliar.getLink();
                }
            }

            if (distancias[indiceDestino] == Double.MAX_VALUE) {
                return null;
            }

            List camino = new List();
            int indiceCamino = indiceDestino;
            int pasosCamino = 0;
            while (indiceCamino != -1 && pasosCamino < cantidadVertices) {
                camino.AddFirst(Integer.valueOf(indiceCamino));
                indiceCamino = anteriores[indiceCamino];
                pasosCamino++;
            }

            Node sedeAuxiliar = camino.getHead();
            String secuencia = "";
            String codigoAnterior = "";
            int tiempoTotal = 0;
            double peajesTotales = 0;
            while (sedeAuxiliar != null) {
                int indiceSede = ((Integer) sedeAuxiliar.getData()).intValue();
                Sede sede = (Sede) vertices[indiceSede].getData();
                if (!secuencia.isEmpty()) {
                    Via via = buscarVia(codigoAnterior, sede.getCodigo());
                    tiempoTotal = tiempoTotal + via.getTiempo();
                    peajesTotales = peajesTotales + via.getPeajes();
                    secuencia = secuencia + " -> ";
                }
                secuencia = secuencia + sede.getCodigo();
                codigoAnterior = sede.getCodigo();
                sedeAuxiliar = sedeAuxiliar.getLink();
            }

            return new Ruta(secuencia, distancias[indiceDestino], tiempoTotal, peajesTotales);
        }

        private int obtenerIndiceMenor(double[] distancias, boolean[] procesados) {
            int indiceMenor = -1;
            for (int i = 0; i < distancias.length; i++) {
                if (!procesados[i]
                        && distancias[i] != Double.MAX_VALUE
                        && (indiceMenor == -1 || distancias[i] < distancias[indiceMenor])) {
                    indiceMenor = i;
                }
            }
            return indiceMenor;
        }

        private int buscarIndice(Vertex[] vertices, String codigo) {
            for (int i = 0; i < vertices.length; i++) {
                Sede sede = (Sede) vertices[i].getData();
                if (sede.getCodigo().equalsIgnoreCase(codigo)) {
                    return i;
                }
            }
            return -1;
        }

        public List sedesAisladasDePrincipal() {
            List aisladas = new List();
            Sede principal = buscarSedePrincipal();
            if (principal == null) {
                return aisladas;
            }

            Node auxiliar = vertexs.getHead();
            while (auxiliar != null) {
                Vertex vertex = (Vertex) auxiliar.getData();
                Sede sede = (Sede) vertex.getData();
                if (!sede.getCodigo().equalsIgnoreCase(principal.getCodigo())
                        && rutaMasCorta(principal.getCodigo(), sede.getCodigo()) == null) {
                    aisladas.AddLast(sede);
                }
                auxiliar = auxiliar.getLink();
            }
            return aisladas;
        }

        private Sede buscarSedePrincipal() {
            Node auxiliar = vertexs.getHead();
            while (auxiliar != null) {
                Vertex vertex = (Vertex) auxiliar.getData();
                Sede sede = (Sede) vertex.getData();
                if (sede.getTipoDeSede().equalsIgnoreCase("PRINCIPAL")) {
                    return sede;
                }
                auxiliar = auxiliar.getLink();
            }
            return null;
        }

        public String mostrarRed() {
            String texto = "";
            Node auxiliar = vertexs.getHead();
            while (auxiliar != null) {
                Vertex vertex = (Vertex) auxiliar.getData();
                Sede sede = (Sede) vertex.getData();
                texto = texto + sede.getCodigo() + " - " + sede.getMunicipio() + "\n";

                Node vecinoAuxiliar = vertex.getAdjacency().getHead();
                while (vecinoAuxiliar != null) {
                    Vertex vecino = (Vertex) vecinoAuxiliar.getData();
                    Sede sedeVecina = (Sede) vecino.getData();
                    Via via = buscarVia(sede.getCodigo(), sedeVecina.getCodigo());
                    if (via != null) {
                        texto = texto + "  " + sedeVecina.getCodigo() + ": "
                                + via.getDistanciaEnKilometros() + " km, "
                                + via.getTiempo() + " min, peajes $"
                                + via.getPeajes() + ", " + via.getEstado() + "\n";
                    }
                    vecinoAuxiliar = vecinoAuxiliar.getLink();
                }
                texto = texto + "\n";
                auxiliar = auxiliar.getLink();
            }
            return texto;
    }
    
    public boolean AddEdge(Object source, Object target)
    {
        Vertex vs = vertexs.SearchV(source);
        Vertex vt = vertexs.SearchV(target);
        if(vs!=null && vt!=null)
        {
            if(vs.getAdjacency().SearchV(target)==null && 
                    vt.getAdjacency().SearchV(source)==null)
            {
                vs.getAdjacency().AddLast(vt);
                vt.getAdjacency().AddLast(vs);
                return true;
            }                
        }
        return false;
    }
    
    @Override
    public String toString()
    {
        String text="";
        Node aux = vertexs.getHead();
        while(aux!=null)
        {
            Vertex v = (Vertex)aux.getData();
            text = text + v.getData()+ "->" + v.getAdjacency().toString()+"\n";
            aux=aux.getLink();
        }
        return text;
    }
    
    public int SizeVertex()
    {
        return vertexs.Size();
    }
    
    public int SizeEdge()
    {
        int count = 0;
        Node aux = vertexs.getHead();
        while(aux!=null)
        {
            count += ((Vertex)aux.getData()).getAdjacency().Size();
            aux=aux.getLink();
        }
        return count/2;
    }
    
    public boolean DeleteEdge(Object source, Object target)
    {
        Vertex vs = vertexs.SearchV(source);
        Vertex vt = vertexs.SearchV(target);
        if(vs!=null && vt!=null)
        {
            if(vs.getAdjacency().SearchV(target)!=null &&
                    vt.getAdjacency().SearchV(source)!=null)
            {
                vs.getAdjacency().DeleteV(target);
                vt.getAdjacency().DeleteV(source);
                return true;
            }
        }        
        return false;
    }
    
    public boolean DeleteVertex(Object obj)
    {
        Vertex vd = vertexs.SearchV(obj);
        if(vd!=null)
        {
            Node aux = vd.getAdjacency().getHead();
            while(aux!=null)
            {
                Vertex v = (Vertex)aux.getData();
                v.getAdjacency().DeleteV(obj);
                aux=aux.getLink();                        
            }
            vertexs.DeleteV(obj);
            return true;
        }
        return false;
    }
    
    public List DFS(Object obj)
    {
        Vertex vi = vertexs.SearchV(obj);
        if(vi!=null)
        {
            List visited = new List();
            return DFS(vi,visited);
        }
        return null;
    }
    
    private List DFS(Vertex vcurrent, List visited)
    {
        if(vcurrent!=null)
        {
            visited.AddLast(vcurrent);
            Node aux = vcurrent.getAdjacency().getHead();
            while(aux!=null)
            {
                Vertex v=(Vertex)aux.getData();
                if(visited.SearchV(v.getData())==null)
                    return DFS(v,visited);
                aux=aux.getLink();
            }
        }
        return visited;
    }
}
