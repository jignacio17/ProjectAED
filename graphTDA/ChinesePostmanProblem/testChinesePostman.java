package Graph.graphTDA.ChinesePostmanProblem;

import java.util.ArrayList;
import java.util.List;

import Graph.graphTDA.Edge;
import Graph.graphTDA.Graph;
import Graph.graphTDA.Vertex;

public class testChinesePostman {
    public static void main(String[] args) {
        Vertex<Integer> v1 = new Vertex<>(1);
        Vertex<Integer> v2 = new Vertex<>(2);
        Vertex<Integer> v3 = new Vertex<>(3);
        Vertex<Integer> v4 = new Vertex<>(4);
        Vertex<Integer> v5 = new Vertex<>(5);

        List<Vertex<Integer>> vertices = new ArrayList<>();
        {
            vertices.add(v1);
            vertices.add(v2);
            vertices.add(v3);
            vertices.add(v4);
            vertices.add(v5);
        }
        List<Edge<Integer>> aristas = new ArrayList<>();
        {
            aristas.add(new Edge<>(1, v1, v2));
            aristas.add(new Edge<>(2, v2, v3));
            aristas.add(new Edge<>(3, v2, v4));
            aristas.add(new Edge<>(4, v3, v4));
            aristas.add(new Edge<>(5, v4, v5));
            aristas.add(new Edge<Integer>(6, v3, v5));

        }

        Graph<Integer> graph = new Graph<Integer>(vertices, aristas);
        ChinesePostman<Integer> chinesePostman = new ChinesePostman<>(graph);

        for (Vertex<Integer> v : vertices) {
            System.out.println("gr(v" + v.getValue().toString() + ")" + chinesePostman.getDegree(v));
        }
        System.out.println("Lista de vertices de grado impar: ");
        for (Vertex<Integer> v : chinesePostman.getOddDegreeVertices()) {
            System.out.println("v" + v.getValue() + ": " + v.getEdges().toString());
        }
        System.out.println("Es conexo: " + chinesePostman.isConnected());
        System.out.println(String.valueOf("-").repeat(30));

        chinesePostman.distanceMatrix();
        chinesePostman.solve();
    }
}
