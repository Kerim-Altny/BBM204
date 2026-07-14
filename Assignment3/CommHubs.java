import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Stack;

public class CommHubs {

    public static void findHighInteractionZones(Digraph g, String[] labels) {
        System.out.println("=== Part C: Secure Communication Hubs ===");
        int V = g.V();
        boolean[] visited = new boolean[V];
        Stack<Integer> st = new Stack<>();
        for (int i = V - 1; i >= 0; i--) {
            if (!visited[i]) {
                dfs1(g, i, visited, st);
            }
        }
        Digraph dg = g.reverse();
        boolean[] visited2 = new boolean[V];
        List<List<Integer>> sccList = new ArrayList<>();
        while (!st.isEmpty()) {
            int v = st.pop();
            if (!visited2[v]) {
                List<Integer> scc = new ArrayList<>();
                dfs2(dg, v, visited2, scc);
                Collections.sort(scc);
                sccList.add(scc);
            }
        }
        Collections.reverse(sccList);
        System.out.println("Total SCCs found: " + sccList.size());
        int count = 0;
        for (int i = 0; i < sccList.size(); i++) {
            List<Integer> scc = sccList.get(i);
            System.out.print("  SCC-" + i);
            if (scc.size() >= 2) {
                System.out.print(" [HIGH-INTERACTION ZONE]");
                count++;
            }
            System.out.print(": {");
            for (int j = 0; j < scc.size(); j++) {
                if (j > 0) {
                    System.out.print(", ");
                }
                System.out.print(labels[scc.get(j)]);
            }
            System.out.println("}");
        }
        System.out.println("High-Interaction Zones: " + count);
    }

    private static void dfs1(Digraph g, int v, boolean[] visited, Stack<Integer> st) {
        visited[v] = true;
        for (int u : g.adj(v)) {
            if (!visited[u]) {
                dfs1(g, u, visited, st);
            }
        }
        st.push(v);
    }

    private static void dfs2(Digraph dg, int v, boolean[] visited, List<Integer> scc) {
        visited[v] = true;
        scc.add(v);
        for (int u : dg.adj(v)) {
            if (!visited[u]) {
                dfs2(dg, u, visited, scc);
            }
        }
    }
}
