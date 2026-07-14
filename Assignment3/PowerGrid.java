import java.util.List;
import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Collections;

public class PowerGrid {

    public static boolean isConnected(Graph g) {
        int V = g.V();
        if (V == 0) {
            return true;
        }
        boolean[] visited = new boolean[V];
        Deque<Integer> stack = new ArrayDeque<>();
        stack.push(0);
        visited[0] = true;
        int count = 1;
        while (!stack.isEmpty()) {
            int v = stack.pop();
            for (Edge e : g.adj(v)) {
                int u = e.other(v);
                if (!visited[u]) {
                    visited[u] = true;
                    count++;
                    stack.push(u);
                }
            }
        }
        return count == V;
    }

    private static int find(int[] parent, int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    private static void union(int[] parent, int a, int b) {
        int rootA = find(parent, a);
        int rootB = find(parent, b);
        if (rootA != rootB) {
            parent[rootA] = rootB;
        }
    }

    public static List<Edge> kruskalMST(Graph g) {
        int V = g.V();
        List<Edge> edges = new ArrayList<>();
        for (int i = 0; i < V; i++) {
            for (Edge e : g.adj(i)) {
                int u = e.other(i);
                if (i < u) {
                    edges.add(e);
                }
            }
        }
        Collections.sort(edges);

        int[] parent = new int[V];
        for (int i = 0; i < V; i++) {
            parent[i] = i;
        }
        List<Edge> mst = new ArrayList<>();
        for (Edge e : edges) {
            int v = e.either();
            int u = e.other(v);
            if (find(parent, v) != find(parent, u)) {
                mst.add(e);
                union(parent, v, u);
            }
        }
        return mst;
    }
}
