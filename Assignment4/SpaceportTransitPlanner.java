import java.util.*;

public class SpaceportTransitPlanner {

    Map<Station, Station> prev = new HashMap<>();
    Map<String, Double> cost = new HashMap<>();

    double dist(Station a, Station b) {
        double dx = a.p.x - b.p.x;
        double dy = a.p.y - b.p.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    void addUndirected(Station a, Station b, double speed) {
        // TODO: Add bidirectional walking edge
        double time = dist(a, b) / speed;
        a.edges.add(new Edge(b, time));
        b.edges.add(new Edge(a, time));
    }

    void addDirected(Station a, Station b, double speed) {
        // TODO: Add directed shuttle edge
        double time = dist(a, b) / speed;
        a.edges.add(new Edge(b, time));
    }

    public List<RouteInstruction> solve(SpaceportTransitNetwork net) {
        List<RouteInstruction> route = new ArrayList<>();

        // TODO:
        // 1. Build graph
        // 2. Add walking edges
        // 3. Add directed shuttle edges
        // 4. Run Dijkstra
        // 5. Reconstruct path

        List<Station> stations = new ArrayList<>();
        stations.add(net.start);
        stations.add(net.end);
        for (ShuttleCorridor corridor : net.corridors) {
            stations.addAll(corridor.stations);
        }
        for (Station s1 : stations) {
            for (Station s2 : stations) {
                if (s1 != s2) {
                    addUndirected(s1, s2, net.walkSpeed);
                }
            }
        }
        for (ShuttleCorridor corridor : net.corridors) {
            for (int i = 0; i < corridor.stations.size() - 1; i++) {
                addDirected(corridor.stations.get(i), corridor.stations.get(i + 1), net.shuttleSpeed);
            }
        }
        for (Station s : stations) {
            cost.put(s.name, Double.MAX_VALUE);
        }
        cost.put(net.start.name, 0.0);
        PriorityQueue<Edge> pq = new PriorityQueue<>();
        pq.add(new Edge(net.start, 0.0));

        while (!pq.isEmpty()) {
            Edge cur = pq.poll();
            Station u = cur.to;
            if (cur.w <= cost.get(u.name)) {
                for (Edge e : u.edges) {
                    double newCost = cost.get(u.name) + e.w;
                    if (newCost < cost.get(e.to.name)) {
                        cost.put(e.to.name, newCost);
                        prev.put(e.to, u);
                        pq.add(new Edge(e.to, newCost));
                    }
                }
            }

        }
        List<Station> path = new ArrayList<>();
        Station current = net.end;
        while (current != null) {
            path.add(0, current);
            current = prev.get(current);
        }
        for (int i = 0; i < path.size() - 1; i++) {
            Station a = path.get(i);
            Station b = path.get(i + 1);
            boolean isShuttle = false;
            for (ShuttleCorridor c : net.corridors) {
                for (int j = 0; j < c.stations.size() - 1; j++) {
                    if (c.stations.get(j) == a && c.stations.get(j + 1) == b) {
                        isShuttle = true;
                        break;
                    }
                }
                if (isShuttle) {
                    break;
                }
            }

            if (isShuttle) {
                route.add(new RouteInstruction(a.name, b.name, dist(a, b) / net.shuttleSpeed, true));
            } else {
                route.add(new RouteInstruction(a.name, b.name, dist(a, b) / net.walkSpeed, false));
            }
        }
        return route;
    }

    public void print(List<RouteInstruction> r) {
        double total = 0;
        for (RouteInstruction ri : r)
            total += ri.t;

        System.out.println("Fastest route takes " + (int) Math.round(total) + " minute(s).");
        System.out.println("Route Instructions");
        System.out.println("------------------");

        for (int i = 0; i < r.size(); i++) {
            RouteInstruction ri = r.get(i);
            if (ri.shuttle) {
                System.out.printf("%d. Take the shuttle from \"%s\" to \"%s\" for %.2f minutes.\n",
                        i + 1, ri.a, ri.b, ri.t);
            } else {
                System.out.printf("%d. Walk from \"%s\" to \"%s\" for %.2f minutes.\n",
                        i + 1, ri.a, ri.b, ri.t);
            }

        }
    }
}