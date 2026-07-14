import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

public class BootSequence {

    public static List<Integer> computeBootSequence(Digraph g, String[] labels) {
        System.out.println("=== Part B: Master Boot Sequence ===");
        int V = g.V();
        int[] state = new int[V]; // 0=unvisited, 1=in-stack, 2=done
        List<Integer> postOrder = new ArrayList<>();
        for (int i = 0; i < V; i++) {
            if (state[i] == 0 && !dfs(g, i, state, postOrder)) {
                System.out.println("SYSTEM INFEASIBLE: Circular reference (deadlock) detected!");
                return null;
            }
        }
        Collections.reverse(postOrder);
        System.out.println("Valid boot sequence found:");
        for (int i = 0; i < postOrder.size(); i++) {
            int id = postOrder.get(i);
            System.out.printf("  Step %2d: %s (id=%d)%n", i + 1, labels[id], id);
        }
        return postOrder;
    }

    private static boolean dfs(Digraph g, int v, int[] state, List<Integer> postOrder) {
        state[v] = 1;
        for (int u : g.adj(v)) {
            if (state[u] == 1) {
                System.out.println("  [Cycle detected] Edge " + v + " → " + u + " creates a circular dependency.");
                return false;
            }
            if (state[u] == 0) {
                if (!dfs(g, u, state, postOrder)) {
                    return false;
                }
            }
        }
        state[v] = 2;
        postOrder.add(v);
        return true;
    }
}