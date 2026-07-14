import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import java.io.File;
import java.util.List;

/**
 * AetheriaCity – Main entry point.
 *
 * Parse AetheriaCity.xml, build the required graphs, and call your
 * implementations in sequence.
 *
 * Usage:
 * javac *.java -d .
 * java AetheriaCity <AetheriaCity>
 */
public class AetheriaCity {

    public static void main(String[] args) throws Exception {

        if (args.length == 0) {
            System.err.println("Usage: java AetheriaCity <xml-file>");
            return;
        }
        Document doc = parseXML(args[0]);

        // TODO: Parse <districts>, build Graph, call PowerGrid
        // TODO: Parse <bootDependencies>, build Digraph, call BootSequence
        // TODO: Parse <fiberLinks>, build Digraph, call CommHubs
        // TODO: Parse <leakScenarios>, call BioLeakContainment

        printBanner("AETHERIA CITY – Full System Boot Report");

        printBanner("PART A  |  Power Grid");
        callPowerGrid(doc);

        printBanner("PART B  |  Master Boot Sequence (valid order)");
        callBootSequence(doc);

        printBanner("PART C  |  Secure Communication Hubs (SCCs)");
        callCommHubs(doc);

        printBanner("PART D  |  Bio-Leak Containment Protocol");
        callBioLeakContainment(doc);
    }

    private static void callPowerGrid(Document doc) {
        NodeList districts = doc.getElementsByTagName("district");
        int V = districts.getLength();

        String[] names = new String[V];
        for (int i = 0; i < V; i++) {
            Element d = (Element) districts.item(i);
            int id = parseId(getText(d, "id"));
            names[id] = getText(d, "name");
        }

        Graph g = new Graph(V);
        for (int i = 0; i < V; i++) {
            Element d = (Element) districts.item(i);
            int from = parseId(getText(d, "id"));
            NodeList links = d.getElementsByTagName("link");
            for (int j = 0; j < links.getLength(); j++) {
                Element link = (Element) links.item(j);
                int target = parseId(getText(link, "target"));
                int cost = Integer.parseInt(getText(link, "cableCost"));
                g.addEdge(new Edge(from, target, cost));
            }
        }
        if (PowerGrid.isConnected(g)) {
            System.out.println("City fully connected? YES ");
        } else {
            System.out.println("City fully connected? NO ");
        }
        System.out.println();

        List<Edge> mst = PowerGrid.kruskalMST(g);
        System.out.println("Minimum Spanning Tree (" + mst.size() + " cables):");
        int total = 0;
        for (Edge e : mst) {
            int v = e.either();
            int w = e.other(v);
            int cost = (int) e.weight();
            total += cost;
            System.out.printf("  %-23s↔ %-23s cost: %d%n", names[v], names[w], cost);
        }
        System.out.println("Total minimum cable cost: " + total + " units");
    }

    private static void callBootSequence(Document doc) {
        NodeList systems = doc.getElementsByTagName("s");
        int V = systems.getLength();

        String[] names = new String[V];
        for (int i = 0; i < V; i++) {
            Element s = (Element) systems.item(i);
            int id = parseId(getText(s, "id"));
            names[id] = getText(s, "name");
        }

        Digraph g = new Digraph(V);
        for (int i = 0; i < V; i++) {
            Element s = (Element) systems.item(i);
            int id = parseId(getText(s, "id"));
            NodeList reqs = s.getElementsByTagName("req");
            for (int j = 0; j < reqs.getLength(); j++) {
                int reqId = parseId(reqs.item(j).getTextContent().trim());
                g.addEdge(id, reqId);
            }
        }
        BootSequence.computeBootSequence(g, names);
    }

    private static void callCommHubs(Document doc) {
        NodeList stations = doc.getElementsByTagName("station");
        int V = stations.getLength();

        String[] names = new String[V];
        Digraph g = new Digraph(V);
        for (int i = 0; i < V; i++) {
            Element st = (Element) stations.item(i);
            int id = parseId(getText(st, "id"));
            names[id] = getText(st, "name");
            NodeList links = st.getElementsByTagName("link");
            for (int j = 0; j < links.getLength(); j++) {
                Element link = (Element) links.item(j);
                int to = parseId(getText(link, "target"));
                g.addEdge(id, to);
            }
        }

        CommHubs.findHighInteractionZones(g, names);
    }

    private static void callBioLeakContainment(Document doc) {
        NodeList stations = doc.getElementsByTagName("station");
        int V = stations.getLength();

        String[] names = new String[V];
        Digraph g = new Digraph(V);
        for (int i = 0; i < V; i++) {
            Element st = (Element) stations.item(i);
            int id = parseId(getText(st, "id"));
            names[id] = getText(st, "name");
            NodeList links = st.getElementsByTagName("link");
            for (int j = 0; j < links.getLength(); j++) {
                Element link = (Element) links.item(j);
                int target = parseId(getText(link, "target"));
                g.addEdge(id, target);
            }
        }

        NodeList scenarios = doc.getElementsByTagName("scenario");
        for (int i = 0; i < scenarios.getLength(); i++) {
            Element sc = (Element) scenarios.item(i);
            int source = parseId(getText(sc, "sourceId"));
            System.out.println("Leak origin: " + names[source] + " (id=" + source + ")");
            System.out.println();
            BioLeakContainment.dfsReachable(g, source, names);
            System.out.println();
            BioLeakContainment.bfsLayers(g, source, names);
        }
    }

    private static int parseId(String id) {
        return Integer.parseInt(id.substring(1));
    }

    // ── XML helpers ──────────────────────────────────────────────────

    private static Document parseXML(String filename) throws Exception {
        File file = new File(filename + ".xml");
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(file);
        doc.getDocumentElement().normalize();
        return doc;
    }

    private static String getText(Element parent, String tag) {
        NodeList nl = parent.getElementsByTagName(tag);
        if (nl.getLength() == 0)
            return "";
        return nl.item(0).getTextContent().trim();
    }

    static void printBanner(String title) {
        String line = "═".repeat(60);
        System.out.println("\n" + line);
        System.out.println("  " + title);
        System.out.println(line);
    }
}
