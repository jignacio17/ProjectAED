package Graph.graphTDA.ChinesePostmanProblem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

import Graph.graphTDA.Edge;
import Graph.graphTDA.Graph;
import Graph.graphTDA.Vertex;
import Graph.graphTDA.shortestpath.CostPathPair;
import Graph.graphTDA.shortestpath.Dijkstra;

/*
 * Implementa logica de obtencion del grafo G euleriano, 
 * si en el caso tenga un ciclo euleriano,
 * sino pues genera un grago G* que sea euleriano
 */
public class ChinesePostman<T extends Comparable<T>> {
    private Graph<T> graph;

    public ChinesePostman(Graph<T> graph) {
        this.graph = new Graph<>(graph);
    }

    public void solve() {
        /*
         * 1. Veificar si es conexo
         * 2. Obtener Lista de vertices impares
         * 3. Si la lista esta vacia, paso 6
         * 3.1 Construir una matriz de los vertices de grado impar.
         * 3.2 Donde se verificar las distancias entre cada par de vertics.
         * 3.3 Duplicar las aristas con menor costo.
         * 3.4 Generar el grafo G* uleriano
         * 4. Buscar el camino euleriano.
         */
        if (!isConnected())
            throw new IllegalStateException("Grafo no conexo");

        List<Vertex<T>> odd = getOddDegreeVertices();

        // si NO es euleriano → convertirlo en euleriano
        if (!odd.isEmpty()) {
            makeEulerian(odd);
        }

        // obtener circuito final
        List<Vertex<T>> circuito = getEulerCircuit();

        System.out.println("Circuito Euleriano:");
        for (Vertex<T> v : circuito)
            System.out.print(v.getValue() + " -> ");

        System.out.println("FIN");
    }

    // Buscamos los caminos menos costosos entre los vertices de grado impar.
    public void makeEulerian(List<Vertex<T>> odd) {

        // 1) Construir la matriz de distancias entre impares
        int[][] dist = buildOddMatrix(graph, odd);

        // 2) Resolver emparejamiento mínimo con Hungarian
        for (int i = 0; i < dist.length; i++) {
            dist[i][i] = Integer.MAX_VALUE / 4; // para evitar overflow
        }

        HungarianAssignment hungarian = new HungarianAssignment(dist);
        int[][] pairs = hungarian.getPairs();

        // 3) Duplicar caminos más cortos
        duplicateOddPairs(odd, pairs);

        // (Opcional) mostrar emparejamientos encontrados
        System.out.println("Pares impares emparejados:");
        for (int i = 0; i < pairs.length; i++) {
            if (pairs[i][1] != -1)
                System.out.println("Odd[" + i + "] ↔ Odd[" + pairs[i][1] + "]");
        }
    }

    private void duplicateOddPairs(List<Vertex<T>> odds, int[][] pairs) {

        Dijkstra<T> dij = new Dijkstra<>();

        for (int[] p : pairs) {

            int i = p[0];
            int j = p[1];

            if (j < 0)
                continue; // algún placeholder, ignorar

            Vertex<T> a = odds.get(i);
            Vertex<T> b = odds.get(j);

            // Obtener camino más corto entre A y B
            Map<Vertex<T>, CostPathPair<T>> map = dij.getShortestPaths(graph, a);
            List<Edge<T>> path = map.get(b).getPath();

            // Duplicar cada arista del camino
            for (Edge<T> e : path) {

                Vertex<T> from = e.getFromVertex();
                Vertex<T> to = e.getToVertex();
                int cost = e.getCost();

                // arista directa
                Edge<T> e1 = new Edge<>(cost, from, to);
                from.addEdge(e1);
                graph.getAllEdges().add(e1);

                // arista inversa (porque es no dirigido)
                Edge<T> e2 = new Edge<>(cost, to, from);
                to.addEdge(e2);
                graph.getAllEdges().add(e2);
            }
        }
    }

    public List<Vertex<T>> getEulerCircuit() {

        // Copia local de listas de aristas
        Map<Vertex<T>, List<Edge<T>>> adj = new HashMap<>();
        for (Vertex<T> vertex : graph.getAllVertices()) {
            adj.put(vertex, new ArrayList<>(vertex.getEdges()));
        }

        // Elegir vértice inicial con grado > 0
        Vertex<T> start = null;
        for (Vertex<T> vertex : graph.getAllVertices()) {
            if (getDegree(vertex) > 0) {
                start = vertex;
                break;
            }
        }

        if (start == null) {
            return Collections.emptyList();
        }

        // Usamos ArrayList como pila
        List<Vertex<T>> stack = new ArrayList<>();
        List<Vertex<T>> circuit = new ArrayList<>();

        stack.add(start);

        while (!stack.isEmpty()) {

            Vertex<T> current = stack.get(stack.size() - 1); // peek
            List<Edge<T>> edges = adj.get(current);

            if (edges.isEmpty()) {
                // No hay más aristas desde current → forma parte del circuito final
                circuit.add(current);
                stack.remove(stack.size() - 1); // pop
            } else {
                // Todavía hay aristas → seguir explorando
                Edge<T> e = edges.remove(0);

                Vertex<T> from = e.getFromVertex();
                Vertex<T> to = e.getToVertex();
                Vertex<T> next = current.equals(from) ? to : from;

                // Eliminar también la arista "inversa" en la copia
                List<Edge<T>> edgesNext = adj.get(next);
                if (edgesNext != null) {
                    edgesNext.removeIf(ed -> (ed.getFromVertex().equals(next) && ed.getToVertex().equals(current)) ||
                            (ed.getFromVertex().equals(current) && ed.getToVertex().equals(next)));
                }

                stack.add(next);
            }
        }

        Collections.reverse(circuit);
        return circuit;
    }

    // Retorna una lista con los vertices de grado impar, solo para grafos no
    // dirigidos.
    public List<Vertex<T>> getOddDegreeVertices() {
        List<Vertex<T>> listOddDregree = new ArrayList<>();
        for (Vertex<T> v : graph.getAllVertices()) {
            if (getDegree(v) % 2 != 0) {
                listOddDregree.add(v);
            }
        }
        return listOddDregree;
    }

    public boolean isConnected() {
        List<Vertex<T>> vertices = graph.getAllVertices();
        if (vertices.isEmpty()) {
            return true;
        }

        Vertex<T> start = null;
        for (Vertex<T> v : vertices) {
            if (getDegree(v) > 0) {
                start = v;
                break;
            }
        }

        Queue<Vertex<T>> queue = new LinkedList<>();
        List<Vertex<T>> visited = new ArrayList<>();

        queue.offer(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            Vertex<T> v = queue.poll();
            for (Edge<T> e : v.getEdges()) {
                Vertex<T> neighbor = e.getToVertex();
                if (!visited.contains(neighbor)) {
                    queue.offer(neighbor);
                    visited.add(neighbor);
                }
            }
        }
        for (Vertex<T> v : vertices) {
            if (getDegree(v) > 0 && !visited.contains(v)) {
                return false;
            }
        }

        return true;
    }

    public int getDegree(Vertex<T> v) {
        return v.getEdges().size();
    }

    // Opcional
    public void distanceMatrix() {
        List<Vertex<T>> odds = getOddDegreeVertices();
        Dijkstra<T> algorithm = new Dijkstra<>();
        for (Vertex<T> v : odds) {
            Map<Vertex<T>, CostPathPair<T>> rutas = algorithm.getShortestPaths(graph, v);
            for (Vertex<T> e : rutas.keySet()) {
                if (odds.contains(e)) {
                    CostPathPair<T> ruta = rutas.get(e);
                    System.out.print(ruta.getCost() + "   ");
                }
            }
            System.out.println("\n");
        }
    }

    // Matriz de distancias.
    public int[][] buildOddMatrix(Graph<T> graph, List<Vertex<T>> odds) {
        int n = odds.size();
        int[][] dist = new int[n][n];
        Dijkstra<T> algorithm = new Dijkstra<>();

        for (int i = 0; i < n; i++) {
            Map<Vertex<T>, CostPathPair<T>> map = algorithm.getShortestPaths(graph, odds.get(i));
            for (int j = 0; j < n; j++) {
                dist[i][j] = map.get(odds.get(j)).getCost();
            }
        }
        return dist;
    }

}

/*
 * 1. Graph
 * 2. Vertex
 * 3. Edges
 * 4. Dijkstra
 */