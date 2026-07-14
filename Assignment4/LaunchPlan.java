import java.util.*;

public class LaunchPlan {

    String name;
    List<Operation> ops;

    public LaunchPlan(String n, List<Operation> o) {
        name = n;
        ops = o;
    }

    /**
     * Computes the earliest possible start times for all operations.
     * You should consider dependency constraints between operations.
     */
    public int[] earliest() {
        // TODO: Implement topological sorting + scheduling
        int n = ops.size();
        int[] indegree = new int[n];
        int[] begin = new int[n];
        int[] finish = new int[n];
        Queue<Integer> q = new LinkedList<>();
        List<List<Integer>> adj = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            adj.add(new ArrayList<>());
        }
        for (Operation op : ops) {
            for (int prereq : op.prereq) {
                adj.get(prereq).add(op.code);
                indegree[op.code]++;
            }
        }
        for (int i = 0; i < n; i++) {
            if (indegree[i] == 0) {
                q.add(i);
            }
        }
        while (!q.isEmpty()) {
            int current = q.poll();
            int beginTime = 0;
            for (int prereq : ops.get(current).prereq) {
                beginTime = Math.max(beginTime, finish[prereq]);
            }
            begin[current] = beginTime;
            finish[current] = beginTime + ops.get(current).time;
            for (int neighbor : adj.get(current)) {
                indegree[neighbor]--;
                if (indegree[neighbor] == 0) {
                    q.add(neighbor);
                }
            }
        }
        return begin;
    }

    /**
     * Computes total time required to complete all operations.
     */
    public int total(int[] schedule) {
        // TODO: Compute maximum finish time
        int maxFinish = 0;
        for (Operation op : ops) {
            maxFinish = Math.max(maxFinish, schedule[op.code] + op.time);
        }
        return maxFinish;
    }

    /**
     * Helper function to print separator line
     */
    public static void printLine(int n) {
        for (int i = 0; i < n; i++)
            System.out.print("-");
        System.out.println();
    }

    /**
     * Prints the launch plan timeline in required format.
     */
    public void print() {

        int[] schedule = earliest();

        int width = 65;

        printLine(width);
        System.out.println("Launch Plan: " + name);
        printLine(width);

        // Header
        System.out.printf("%-8s%-35s%-8s%-8s\n", "Code", "Operation", "Begin", "Finish");

        printLine(width);

        // TODO:
        // Print each operation with:
        // code, label, start time, finish time
        for (Operation op : ops) {
            System.out.printf("%-8d%-35s%-8d%-8d\n", op.code, op.label, schedule[op.code], schedule[op.code] + op.time);
        }

        printLine(width);

        // TODO:
        // Print total duration in format:
        // Launch-ready in X hour(s).
        System.out.println("Launch-ready in " + total(schedule) + " hour(s).");

        printLine(width);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof LaunchPlan))
            return false;

        LaunchPlan other = (LaunchPlan) o;

        return name.equals(other.name) && ops.equals(other.ops);
    }
}