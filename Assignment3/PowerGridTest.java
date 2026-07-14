import java.util.List;

/**
 * PowerGrid Test Suite — Test Engineer Perspective
 * 
 * Tests edge cases and problematic inputs for:
 *   - isConnected(Graph g)
 *   - kruskalMST(Graph g)
 */
public class PowerGridTest {

    static int passed = 0;
    static int failed = 0;

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║       PowerGrid.java — Edge Case Test Suite         ║");
        System.out.println("╚══════════════════════════════════════════════════════╝\n");

        // ── isConnected Tests ──────────────────────────────────
        testEmptyGraph();
        testSingleVertex();
        testTwoVerticesConnected();
        testTwoVerticesDisconnected();
        testFullyConnectedTriangle();
        testDisconnectedComponents();
        testLinearChain();
        testStarTopology();

        // ── kruskalMST Tests ───────────────────────────────────
        testMST_SingleVertex();
        testMST_SimpleTriangle();
        testMST_EqualWeights();
        testMST_NegativeWeights();
        testMST_ZeroWeights();
        testMST_DisconnectedGraph();
        testMST_DuplicateEdges();
        testMST_LargeGraph();
        testMST_CompleteGraph_K4();
        testMST_FloatingPointWeights();
        testMST_SingleEdge();

        // ── Stress / Boundary Tests ────────────────────────────
        testStackOverflow_DeepChain();
        testMST_CorrectTotalCost();

        // ── Summary ────────────────────────────────────────────
        System.out.println("\n══════════════════════════════════════════════════════");
        System.out.printf("  Results: %d PASSED, %d FAILED, %d TOTAL%n", passed, failed, passed + failed);
        System.out.println("══════════════════════════════════════════════════════");
        if (failed > 0) {
            System.out.println("  ⚠ SOME TESTS FAILED — see details above.");
        } else {
            System.out.println("  ✅ ALL TESTS PASSED!");
        }
    }

    // ═══════════════════════════════════════════════════════════
    //  isConnected Tests
    // ═══════════════════════════════════════════════════════════

    /** TEST 1: Boş graf (V=0) — bağlı kabul edilmeli */
    static void testEmptyGraph() {
        Graph g = new Graph(0);
        assertTest("isConnected — Empty graph (V=0)",
                   PowerGrid.isConnected(g), true);
    }

    /** TEST 2: Tek düğüm, kenar yok — bağlı */
    static void testSingleVertex() {
        Graph g = new Graph(1);
        assertTest("isConnected — Single vertex (V=1)",
                   PowerGrid.isConnected(g), true);
    }

    /** TEST 3: İki düğüm, bir kenar — bağlı */
    static void testTwoVerticesConnected() {
        Graph g = new Graph(2);
        g.addEdge(new Edge(0, 1, 5));
        assertTest("isConnected — Two vertices connected",
                   PowerGrid.isConnected(g), true);
    }

    /** TEST 4: İki düğüm, kenar yok — bağlı DEĞİL */
    static void testTwoVerticesDisconnected() {
        Graph g = new Graph(2);
        assertTest("isConnected — Two vertices, NO edge",
                   PowerGrid.isConnected(g), false);
    }

    /** TEST 5: Üçgen — tam bağlı */
    static void testFullyConnectedTriangle() {
        Graph g = new Graph(3);
        g.addEdge(new Edge(0, 1, 1));
        g.addEdge(new Edge(1, 2, 2));
        g.addEdge(new Edge(0, 2, 3));
        assertTest("isConnected — Triangle (3 nodes)",
                   PowerGrid.isConnected(g), true);
    }

    /** TEST 6: İki ayrı bileşen {0,1} ve {2,3} — bağlı DEĞİL */
    static void testDisconnectedComponents() {
        Graph g = new Graph(4);
        g.addEdge(new Edge(0, 1, 1));
        g.addEdge(new Edge(2, 3, 2));
        assertTest("isConnected — Two components {0,1} {2,3}",
                   PowerGrid.isConnected(g), false);
    }

    /** TEST 7: Doğrusal zincir 0-1-2-3-4 */
    static void testLinearChain() {
        Graph g = new Graph(5);
        g.addEdge(new Edge(0, 1, 1));
        g.addEdge(new Edge(1, 2, 1));
        g.addEdge(new Edge(2, 3, 1));
        g.addEdge(new Edge(3, 4, 1));
        assertTest("isConnected — Linear chain 0-1-2-3-4",
                   PowerGrid.isConnected(g), true);
    }

    /** TEST 8: Yıldız topolojisi — merkez=0 */
    static void testStarTopology() {
        Graph g = new Graph(5);
        g.addEdge(new Edge(0, 1, 1));
        g.addEdge(new Edge(0, 2, 1));
        g.addEdge(new Edge(0, 3, 1));
        g.addEdge(new Edge(0, 4, 1));
        assertTest("isConnected — Star topology (center=0)",
                   PowerGrid.isConnected(g), true);
    }

    // ═══════════════════════════════════════════════════════════
    //  kruskalMST Tests
    // ═══════════════════════════════════════════════════════════

    /** TEST 9: MST — Tek düğüm, kenar yok → MST boş liste */
    static void testMST_SingleVertex() {
        Graph g = new Graph(1);
        List<Edge> mst = PowerGrid.kruskalMST(g);
        assertTest("kruskalMST — Single vertex → empty MST",
                   mst.size(), 0);
    }

    /** TEST 10: Üçgen → MST 2 kenardan oluşmalı */
    static void testMST_SimpleTriangle() {
        Graph g = new Graph(3);
        g.addEdge(new Edge(0, 1, 1));
        g.addEdge(new Edge(1, 2, 2));
        g.addEdge(new Edge(0, 2, 3));
        List<Edge> mst = PowerGrid.kruskalMST(g);
        assertTest("kruskalMST — Triangle → 2 edges",
                   mst.size(), 2);
        double totalWeight = mst.stream().mapToDouble(Edge::weight).sum();
        assertTest("kruskalMST — Triangle → total cost = 3",
                   (int) totalWeight, 3);
    }

    /**
     * TEST 11: Eşit ağırlıklı kenarlar
     * Tüm kenarlar aynı ağırlıkta olduğunda algoritma çökmemeli,
     * V-1 kenar seçmeli.
     */
    static void testMST_EqualWeights() {
        Graph g = new Graph(4);
        g.addEdge(new Edge(0, 1, 5));
        g.addEdge(new Edge(1, 2, 5));
        g.addEdge(new Edge(2, 3, 5));
        g.addEdge(new Edge(0, 3, 5));
        g.addEdge(new Edge(0, 2, 5));
        g.addEdge(new Edge(1, 3, 5));
        List<Edge> mst = PowerGrid.kruskalMST(g);
        assertTest("kruskalMST — All equal weights → 3 edges",
                   mst.size(), 3);
        double totalWeight = mst.stream().mapToDouble(Edge::weight).sum();
        assertTest("kruskalMST — All equal weights → cost = 15",
                   (int) totalWeight, 15);
    }

    /**
     * TEST 12: Negatif ağırlıklar
     * Kruskal negatif ağırlıklarla da çalışmalı (greedy sıralama).
     * Ancak bu durumda MST toplam maliyeti negatif olabilir.
     */
    static void testMST_NegativeWeights() {
        Graph g = new Graph(3);
        g.addEdge(new Edge(0, 1, -5));
        g.addEdge(new Edge(1, 2, -3));
        g.addEdge(new Edge(0, 2, 10));
        List<Edge> mst = PowerGrid.kruskalMST(g);
        assertTest("kruskalMST — Negative weights → 2 edges",
                   mst.size(), 2);
        double totalWeight = mst.stream().mapToDouble(Edge::weight).sum();
        assertTest("kruskalMST — Negative weights → cost = -8",
                   (int) totalWeight, -8);
    }

    /** TEST 13: Sıfır ağırlıklı kenarlar */
    static void testMST_ZeroWeights() {
        Graph g = new Graph(3);
        g.addEdge(new Edge(0, 1, 0));
        g.addEdge(new Edge(1, 2, 0));
        g.addEdge(new Edge(0, 2, 1));
        List<Edge> mst = PowerGrid.kruskalMST(g);
        assertTest("kruskalMST — Zero weights → 2 edges",
                   mst.size(), 2);
        double totalWeight = mst.stream().mapToDouble(Edge::weight).sum();
        assertTest("kruskalMST — Zero weights → cost = 0",
                   (int) totalWeight, 0);
    }

    /**
     * TEST 14: Bağlı olmayan graf için MST
     * Kruskal bağlantısız grafta V-1 kenar üretemez.
     * Minimum spanning FOREST döner (< V-1 kenar).
     */
    static void testMST_DisconnectedGraph() {
        Graph g = new Graph(4);
        g.addEdge(new Edge(0, 1, 1));
        g.addEdge(new Edge(2, 3, 2));
        List<Edge> mst = PowerGrid.kruskalMST(g);
        // 2 ayrı bileşen → MST forest = 2 kenar (V-1 = 3 değil!)
        assertTest("kruskalMST — Disconnected → forest (2 edges, not 3)",
                   mst.size(), 2);
    }

    /**
     * TEST 15: Tekrarlayan (duplicate) kenarlar
     * Aynı düğüm çifti arasında birden fazla kenar varsa,
     * undirected graph her edge'i iki kere depolar.
     * Kruskal'da i < u filtresi ile tekrar önlenir,
     * ama aynı çiftten iki farklı Edge nesnesi eklenirse
     * her ikisi de edges listesine girer.
     */
    static void testMST_DuplicateEdges() {
        Graph g = new Graph(3);
        g.addEdge(new Edge(0, 1, 10));
        g.addEdge(new Edge(0, 1, 1));  // aynı çift, farklı ağırlık
        g.addEdge(new Edge(1, 2, 5));
        List<Edge> mst = PowerGrid.kruskalMST(g);
        assertTest("kruskalMST — Duplicate edges → still 2 MST edges",
                   mst.size(), 2);
        double totalWeight = mst.stream().mapToDouble(Edge::weight).sum();
        // Ucuz olan (1) seçilmeli: 1 + 5 = 6
        assertTest("kruskalMST — Duplicate edges → picks cheaper (cost=6)",
                   (int) totalWeight, 6);
    }

    /** TEST 16: Büyük graf (100 düğüm, zincir) */
    static void testMST_LargeGraph() {
        int N = 100;
        Graph g = new Graph(N);
        for (int i = 0; i < N - 1; i++) {
            g.addEdge(new Edge(i, i + 1, i + 1));
        }
        assertTest("isConnected — 100-node chain", PowerGrid.isConnected(g), true);
        List<Edge> mst = PowerGrid.kruskalMST(g);
        assertTest("kruskalMST — 100-node chain → 99 edges", mst.size(), 99);
    }

    /**
     * TEST 17: Tam graf K4 (4 düğüm, 6 kenar)
     *     0
     *    /|\
     *   1-+-3
     *    \|/
     *     2
     */
    static void testMST_CompleteGraph_K4() {
        Graph g = new Graph(4);
        g.addEdge(new Edge(0, 1, 1));
        g.addEdge(new Edge(0, 2, 4));
        g.addEdge(new Edge(0, 3, 3));
        g.addEdge(new Edge(1, 2, 2));
        g.addEdge(new Edge(1, 3, 5));
        g.addEdge(new Edge(2, 3, 6));
        List<Edge> mst = PowerGrid.kruskalMST(g);
        assertTest("kruskalMST — K4 → 3 edges", mst.size(), 3);
        double totalWeight = mst.stream().mapToDouble(Edge::weight).sum();
        // MST: (0-1,1) + (1-2,2) + (0-3,3) = 6
        assertTest("kruskalMST — K4 → cost = 6", (int) totalWeight, 6);
    }

    /**
     * TEST 18: Ondalıklı (floating-point) ağırlıklar
     * Double karşılaştırma hassasiyeti sorun çıkarabilir mi?
     */
    static void testMST_FloatingPointWeights() {
        Graph g = new Graph(3);
        g.addEdge(new Edge(0, 1, 0.1 + 0.2));   // ≈ 0.30000000000000004
        g.addEdge(new Edge(1, 2, 0.3));          // tam 0.3
        g.addEdge(new Edge(0, 2, 1.0));
        List<Edge> mst = PowerGrid.kruskalMST(g);
        assertTest("kruskalMST — Floating-point weights → 2 edges",
                   mst.size(), 2);
        // İkisi de ~0.3 ağırlıkta, birinin önce seçilmesi önemli değil
        // Ama toplam ≈ 0.6 olmalı
        double totalWeight = mst.stream().mapToDouble(Edge::weight).sum();
        boolean approx = Math.abs(totalWeight - 0.6) < 0.001;
        assertTest("kruskalMST — Floating-point → total ≈ 0.6", approx, true);
    }

    /** TEST 19: Tek kenarlı graf */
    static void testMST_SingleEdge() {
        Graph g = new Graph(2);
        g.addEdge(new Edge(0, 1, 42));
        List<Edge> mst = PowerGrid.kruskalMST(g);
        assertTest("kruskalMST — Single edge → 1 edge", mst.size(), 1);
        assertTest("kruskalMST — Single edge → cost = 42",
                   (int) mst.get(0).weight(), 42);
    }

    // ═══════════════════════════════════════════════════════════
    //  Stress / Boundary Tests
    // ═══════════════════════════════════════════════════════════

    /**
     * TEST 20: Derin zincir — StackOverflow riski
     * DFS recursive olduğu için çok derin graflarda
     * StackOverflowError fırlatabilir.
     * (Java varsayılan stack boyutu ~512KB–1MB → ~5000-10000 frame)
     */
    static void testStackOverflow_DeepChain() {
        int N = 8000; // Potansiyel StackOverflow sınırı
        Graph g = new Graph(N);
        for (int i = 0; i < N - 1; i++) {
            g.addEdge(new Edge(i, i + 1, 1));
        }
        try {
            boolean connected = PowerGrid.isConnected(g);
            assertTest("isConnected — Deep chain (N=" + N + ") [StackOverflow riski]",
                       connected, true);
        } catch (StackOverflowError e) {
            System.out.printf("  ❌ FAIL: isConnected — Deep chain (N=%d) → StackOverflowError!%n", N);
            System.out.println("     ⚠ DFS recursive implementasyon derin graflar için yetersiz.");
            System.out.println("     💡 Çözüm: Iteratif DFS kullanılmalı (explicit stack ile).");
            failed++;
        }
    }

    /**
     * TEST 21: XML'deki gerçek graf yapısına benzer bir grafta
     * MST toplam maliyetinin doğruluğu.
     * 13 düğüm, expected_output'ta toplam maliyet = 44
     */
    static void testMST_CorrectTotalCost() {
        // expected_output.txt'deki graf yapısını simüle edelim
        // 13 düğüm (0-12)
        Graph g = new Graph(13);
        // Kenarları XML parsing sırasına göre ekleme
        // (Bu bir yaklaşımdır, tam XML verisi olmadan)
        // Expected MST cost = 44 ise, doğru kenar ağırlıkları ile test edelim
        // Basit bir 5 düğümlü örnek ile toplam doğruluğu test edelim
        Graph g2 = new Graph(5);
        g2.addEdge(new Edge(0, 1, 2));
        g2.addEdge(new Edge(0, 2, 3));
        g2.addEdge(new Edge(1, 2, 1));
        g2.addEdge(new Edge(1, 3, 4));
        g2.addEdge(new Edge(2, 3, 5));
        g2.addEdge(new Edge(3, 4, 6));
        g2.addEdge(new Edge(2, 4, 7));
        List<Edge> mst = PowerGrid.kruskalMST(g2);
        double total = mst.stream().mapToDouble(Edge::weight).sum();
        // MST: (1-2,1) + (0-1,2) + (1-3,4) + (3-4,6) = 13
        assertTest("kruskalMST — 5-node graph → cost = 13", (int) total, 13);
        assertTest("kruskalMST — 5-node graph → 4 edges", mst.size(), 4);
    }

    // ═══════════════════════════════════════════════════════════
    //  Helper
    // ═══════════════════════════════════════════════════════════

    static <T> void assertTest(String name, T actual, T expected) {
        if (actual.equals(expected)) {
            System.out.printf("  ✅ PASS: %s%n", name);
            passed++;
        } else {
            System.out.printf("  ❌ FAIL: %s — expected: %s, got: %s%n", name, expected, actual);
            failed++;
        }
    }
}
