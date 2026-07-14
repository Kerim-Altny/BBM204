import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Queue;
import java.util.LinkedList;

public class BioLeakContainment {

    public static List<Integer> dfsReachable(Digraph g, int source, String[] labels) {
        System.out.println("=== Part D, Task 1 " + labels[source] + "(" + source + ") ===");
        int V = g.V();
        boolean[] visited = new boolean[V];
        List<Integer> reachable = new ArrayList<>();
        dfs(g, source, visited, reachable);
        System.out.println("Stations at risk (" + reachable.size() + "):");
        for (int v : reachable) {
            System.out.println("  " + labels[v] + "(" + v + ")");
        }
        return reachable;
    }

    private static void dfs(Digraph g, int v, boolean[] visited, List<Integer> reachable) {
        visited[v] = true;
        reachable.add(v);
        for (int u : g.adj(v)) {
            if (!visited[u]) {
                dfs(g, u, visited, reachable);
            }
        }
    }

    public static List<List<Integer>> bfsLayers(Digraph g, int source, String[] labels) {
        System.out.println("=== Part D, Task 2 " + labels[source] + "(" + source + ") ===");
        int V = g.V();
        boolean[] visited = new boolean[V];
        Queue<Integer> q = new LinkedList<>();
        q.add(source);
        visited[source] = true;
        List<List<Integer>> layers = new ArrayList<>();
        while (!q.isEmpty()) {
            int size = q.size();
            List<Integer> layer = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                int curr = q.poll();
                layer.add(curr);
                for (int u : g.adj(curr)) {
                    if (!visited[u]) {
                        visited[u] = true;
                        q.add(u);
                    }
                }
            }
            Collections.sort(layer);
            layers.add(layer);
        }
        System.out.println("Evacuation priority layers:");
        for (int i = 0; i < layers.size(); i++) {
            List<Integer> layer = layers.get(i);
            if (i == 0) {
                System.out.print("  Layer 0 (source)     : ");
            } else {
                System.out.print("  Layer " + i + " (priority " + i + "): ");
            }
            for (int j = 0; j < layer.size(); j++) {
                int v = layer.get(j);
                if (j > 0) {
                    System.out.print(", ");
                }
                System.out.print(labels[v] + "(" + v + ")");
            }
            System.out.println();
        }
        return layers;
    }
}
