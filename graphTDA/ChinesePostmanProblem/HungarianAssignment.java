package Graph.graphTDA.ChinesePostmanProblem;

import java.util.*;

public class HungarianAssignment {

    private int n; // tamaño del problema
    private int[][] weight; // matriz de pesos
    private int[] fu, fw; // etiquetas (labels) de U y W
    private int[] matchU, matchW; // parejas
    private boolean[] S, T; // conjuntos S y T

    public HungarianAssignment(int[][] weight) {
        this.n = weight.length;
        this.weight = weight;

        fu = new int[n];
        fw = new int[n];

        matchU = new int[n];
        matchW = new int[n];
        Arrays.fill(matchU, -1);
        Arrays.fill(matchW, -1);

        S = new boolean[n];
        T = new boolean[n];

        initLabels();
        solve();
    }

    // ===== Inicialización de etiquetas =====
    private void initLabels() {
        // f(u) = min weight[u][*]
        for (int u = 0; u < n; u++) {
            int min = Integer.MAX_VALUE;
            for (int w = 0; w < n; w++) {
                min = Math.min(min, weight[u][w]);
            }
            fu[u] = min;
        }
        // f(w) = 0
        Arrays.fill(fw, 0);
    }

    // ===== Condición de igualdad =====
    private boolean equalityEdge(int u, int w) {
        return fu[u] + fw[w] == weight[u][w];
    }

    // ===== Resolver el emparejamiento óptimo =====
    private void solve() {

        for (int u0 = 0; u0 < n; u0++) {

            if (matchU[u0] != -1)
                continue; // ya emparejado

            Arrays.fill(S, false);
            Arrays.fill(T, false);

            S[u0] = true; // S empieza con el vértice libre u₀

            int w;

            while (true) {

                // Construir Γ(S)
                boolean expanded = false;
                for (int u = 0; u < n; u++) {
                    if (S[u]) {
                        for (w = 0; w < n; w++) {
                            if (!T[w] && equalityEdge(u, w)) {

                                // Caso 1: w no está emparejado → camino aumentante encontrado
                                if (matchW[w] == -1) {
                                    augment(u0, w);
                                    expanded = true;
                                    break;
                                }

                                // Caso 2: w emparejado → expandimos el árbol
                                T[w] = true;
                                int u2 = matchW[w];
                                S[u2] = true;
                            }
                        }
                        if (expanded)
                            break;
                    }
                }
                if (expanded)
                    break;

                // Si Γ(S) == T → ajustar etiquetas
                adjustLabels();
            }
        }
    }

    // ===== Ajuste de etiquetas f =====
    private void adjustLabels() {
        int d = Integer.MAX_VALUE;

        // d = min ( f(u) + f(w) - weight[u][w] ) para u ∈ S, w ∉ T
        for (int u = 0; u < n; u++) {
            if (S[u]) {
                for (int w = 0; w < n; w++) {
                    if (!T[w]) {
                        d = Math.min(d, fu[u] + fw[w] - weight[u][w]);
                    }
                }
            }
        }

        // Actualizar etiquetas
        for (int u = 0; u < n; u++) {
            if (S[u])
                fu[u] -= d;
        }
        for (int w = 0; w < n; w++) {
            if (T[w])
                fw[w] += d;
        }
    }

    // ===== Camino aumentante =====
    private void augment(int startU, int w) {
        int u = startU;
        while (true) {
            int wNext = matchU[u];
            matchU[u] = w;
            matchW[w] = u;

            if (wNext == -1)
                break;

            // invertimos el camino
            u = matchW[wNext];
            w = wNext;
        }
    }

    // ===== Obtener resultado final =====
    public int[][] getPairs() {
        int[][] pairs = new int[n][2];
        for (int u = 0; u < n; u++) {
            pairs[u][0] = u;
            pairs[u][1] = matchU[u]; // índice en W
        }
        return pairs;
    }
}
