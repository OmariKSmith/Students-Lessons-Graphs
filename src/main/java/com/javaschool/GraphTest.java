package com.javaschool;

/**
 * Main test class for AdjacencyMatrixGraph and Dijkstra.
 *
 * Covers:
 *   - addVertex / containsVertex / vertexCount
 *   - addEdge / hasEdge / getEdgeWeight / edgeCount
 *   - removeEdge
 *   - removeVertex
 *   - degree / neighbors
 *   - bfs / dfs
 *   - isEmpty / clear
 *   - Dijkstra shortestPath
 *   - Dijkstra shortestDistance
 *   - Dijkstra unreachable vertex
 *   - Dijkstra single vertex (source == target)
 *   - Dijkstra weight beats hop count
 */
public class GraphTest {

    static int passed = 0;
    static int failed = 0;

    public static void main(String[] args) {

        testAddVertex();
        testDuplicateVertex();
        testContainsVertex();
        testAddEdge();
        testDuplicateEdge();
        testEdgeSymmetry();
        testGetEdgeWeight();
        testHasEdge();
        testEdgeCount();
        testRemoveEdge();
        testRemoveVertex();
        testDegree();
        testNeighbors();
        testBFS();
        testDFS();
        testIsEmptyAndClear();
        testDijkstraShortestPath();
        testDijkstraShortestDistance();
        testDijkstraUnreachable();
        testDijkstraSourceEqualsTarget();
        testDijkstraWeightBeatsHopCount();

        System.out.println();
        System.out.println("==============================");
        System.out.printf("  %d passed   %d failed%n", passed, failed);
        System.out.println("==============================");
    }

    // ------------------------------------------------------------------ //
    //  AdjacencyMatrixGraph tests
    // ------------------------------------------------------------------ //

    static void testAddVertex() {
        section("addVertex");
        AdjacencyMatrixGraph<String> g = new AdjacencyMatrixGraph<>();
        assertTrue("add Alice",         g.addVertex("Alice"));
        assertTrue("add Bob",           g.addVertex("Bob"));
        assertEqual("vertexCount = 2",  2, g.vertexCount());
    }

    static void testDuplicateVertex() {
        section("duplicate vertex");
        AdjacencyMatrixGraph<String> g = new AdjacencyMatrixGraph<>();
        g.addVertex("Alice");
        assertFalse("duplicate add returns false", g.addVertex("Alice"));
        assertEqual("vertexCount still 1", 1, g.vertexCount());
    }

    static void testContainsVertex() {
        section("containsVertex");
        AdjacencyMatrixGraph<String> g = new AdjacencyMatrixGraph<>();
        g.addVertex("Alice");
        assertTrue("contains Alice",       g.containsVertex("Alice"));
        assertFalse("not contains Nobody", g.containsVertex("Nobody"));
    }

    static void testAddEdge() {
        section("addEdge");
        AdjacencyMatrixGraph<String> g = buildTriangle();
        assertTrue("A-B edge exists",  g.hasEdge("Alice", "Bob"));
        assertTrue("B-C edge exists",  g.hasEdge("Bob",   "Carol"));
        assertTrue("A-C edge exists",  g.hasEdge("Alice", "Carol"));
    }

    static void testDuplicateEdge() {
        section("duplicate edge");
        AdjacencyMatrixGraph<String> g = buildTriangle();
        int before = g.edgeCount();
        assertFalse("duplicate edge returns false", g.addEdge("Alice", "Bob", 9.9));
        assertEqual("edgeCount unchanged", before, g.edgeCount());
    }

    static void testEdgeSymmetry() {
        section("undirected symmetry");
        AdjacencyMatrixGraph<String> g = buildTriangle();
        assertTrue("A->B", g.hasEdge("Alice", "Bob"));
        assertTrue("B->A", g.hasEdge("Bob", "Alice"));
    }

    static void testGetEdgeWeight() {
        section("getEdgeWeight");
        AdjacencyMatrixGraph<String> g = buildTriangle();
        assertDouble("Alice-Bob weight",   0.5, g.getEdgeWeight("Alice", "Bob"));
        assertDouble("Bob-Carol weight",   1.2, g.getEdgeWeight("Bob",   "Carol"));
        assertDouble("Alice-Carol weight", 0.8, g.getEdgeWeight("Alice", "Carol"));
    }

    static void testHasEdge() {
        section("hasEdge");
        AdjacencyMatrixGraph<String> g = buildTriangle();
        assertTrue("existing edge",        g.hasEdge("Alice", "Bob"));
        assertFalse("non-existing edge",   g.hasEdge("Alice", "Nobody"));
        assertFalse("unknown vertex from", g.hasEdge("Nobody", "Alice"));
    }

    static void testEdgeCount() {
        section("edgeCount");
        AdjacencyMatrixGraph<String> g = new AdjacencyMatrixGraph<>();
        g.addVertex("A"); g.addVertex("B"); g.addVertex("C");
        assertEqual("0 edges initially", 0, g.edgeCount());
        g.addEdge("A", "B", 1.0);
        assertEqual("1 edge after add",  1, g.edgeCount());
        g.addEdge("B", "C", 1.0);
        assertEqual("2 edges after add", 2, g.edgeCount());
    }

    static void testRemoveEdge() {
        section("removeEdge");
        AdjacencyMatrixGraph<String> g = buildTriangle();
        int before = g.edgeCount();
        assertTrue("removeEdge returns true",    g.removeEdge("Alice", "Bob"));
        assertFalse("edge no longer exists",     g.hasEdge("Alice", "Bob"));
        assertFalse("reverse also gone",         g.hasEdge("Bob", "Alice"));
        assertEqual("edgeCount decremented",     before - 1, g.edgeCount());
        assertFalse("remove missing edge false", g.removeEdge("Alice", "Bob"));
    }

    static void testRemoveVertex() {
        section("removeVertex");
        AdjacencyMatrixGraph<String> g = buildTriangle();
        // Triangle: Alice-Bob(0.5), Bob-Carol(1.2), Alice-Carol(0.8)
        assertTrue("remove Bob",                  g.removeVertex("Bob"));
        assertFalse("Bob no longer contained",    g.containsVertex("Bob"));
        assertEqual("vertexCount after remove",   2, g.vertexCount());
        assertEqual("edgeCount after remove",     1, g.edgeCount());
        assertFalse("Alice-Bob edge gone",        g.hasEdge("Alice", "Bob"));
        assertTrue("Alice-Carol still intact",    g.hasEdge("Alice", "Carol"));
        assertFalse("remove again returns false", g.removeVertex("Bob"));
    }

    static void testDegree() {
        section("degree");
        AdjacencyMatrixGraph<String> g = buildTriangle();
        assertEqual("Alice degree 2", 2, g.degree("Alice"));
        assertEqual("Bob degree 2",   2, g.degree("Bob"));
        assertEqual("Carol degree 2", 2, g.degree("Carol"));
        g.removeEdge("Alice", "Bob");
        assertEqual("Alice degree 1 after remove", 1, g.degree("Alice"));
    }

    static void testNeighbors() {
        section("neighbors");
        AdjacencyMatrixGraph<String> g = buildTriangle();
        // Alice connects to Bob and Carol
        assertTrue("Alice neighbor Bob",   g.neighbors("Alice").contains("Bob"));
        assertTrue("Alice neighbor Carol", g.neighbors("Alice").contains("Carol"));
        assertEqual("Alice neighbor count", 2, g.neighbors("Alice").size());
    }

    static void testBFS() {
        section("BFS");
        AdjacencyMatrixGraph<String> g = buildChain();
        // Chain: A-B-C-D
        DynamicArray<String> result = new DynamicArray<>();
        for (String v : g.bfs("A")) result.add(v);
        assertEqual("BFS size",    4, result.size());
        assertEqual("BFS start A", "A", result.get(0));
        assertEqual("BFS next B",  "B", result.get(1));
        assertEqual("BFS next C",  "C", result.get(2));
        assertEqual("BFS end D",   "D", result.get(3));
    }

    static void testDFS() {
        section("DFS");
        AdjacencyMatrixGraph<String> g = buildChain();
        // Chain: A-B-C-D
        DynamicArray<String> result = new DynamicArray<>();
        for (String v : g.dfs("A")) result.add(v);
        assertEqual("DFS size",    4, result.size());
        assertEqual("DFS start A", "A", result.get(0));
        assertEqual("DFS end D",   "D", result.get(result.size() - 1));
    }

    static void testIsEmptyAndClear() {
        section("isEmpty / clear");
        AdjacencyMatrixGraph<String> g = new AdjacencyMatrixGraph<>();
        assertTrue("empty on creation", g.isEmpty());
        g.addVertex("Alice");
        assertFalse("not empty after add", g.isEmpty());
        g.clear();
        assertTrue("empty after clear",         g.isEmpty());
        assertEqual("vertexCount 0 after clear", 0, g.vertexCount());
        assertEqual("edgeCount 0 after clear",   0, g.edgeCount());
        // Can still add after clear
        g.addVertex("Bob");
        assertEqual("can add after clear", 1, g.vertexCount());
    }

    // ------------------------------------------------------------------ //
    //  Dijkstra tests
    // ------------------------------------------------------------------ //

    static void testDijkstraShortestPath() {
        section("Dijkstra shortestPath");
        AdjacencyMatrixGraph<String> g = buildSocialGraph();
        Dijkstra<String> d = new Dijkstra<>(g);

        DynamicArray<String> path = d.shortestPath("Alice", "Frank");
        assertEqual("path not empty",  2, path.size() - 1);  // 2 hops
        assertEqual("path starts Alice", "Alice", path.get(0));
        assertEqual("path ends Frank",    "Frank",  path.get(path.size() - 1));
        System.out.println("        Alice->Frank: " + path);
    }

    static void testDijkstraShortestDistance() {
        section("Dijkstra shortestDistance");
        AdjacencyMatrixGraph<String> g = buildSocialGraph();
        Dijkstra<String> d = new Dijkstra<>(g);

        assertDouble("Alice->Frank cost",  1.30, d.shortestDistance("Alice", "Frank"));
        assertDouble("Bob->Ivy cost",     1.40, d.shortestDistance("Bob",   "Ivy"));
        assertDouble("Alice->Carol cost", 0.90, d.shortestDistance("Alice", "Carol"));
    }

    static void testDijkstraUnreachable() {
        section("Dijkstra unreachable");
        AdjacencyMatrixGraph<String> g = new AdjacencyMatrixGraph<>();
        g.addVertex("Alice");
        g.addVertex("Bob");
        // No edge between them
        Dijkstra<String> d = new Dijkstra<>(g);

        DynamicArray<String> path = d.shortestPath("Alice", "Bob");
        assertTrue("empty path when unreachable", path.isEmpty());
        assertDouble("infinite distance",
            Double.POSITIVE_INFINITY, d.shortestDistance("Alice", "Bob"));
    }

    static void testDijkstraSourceEqualsTarget() {
        section("Dijkstra source == target");
        AdjacencyMatrixGraph<String> g = buildTriangle();
        Dijkstra<String> d = new Dijkstra<>(g);

        DynamicArray<String> path = d.shortestPath("Alice", "Alice");
        assertEqual("path size 1",       1,       path.size());
        assertEqual("only Alice in path","Alice",  path.get(0));
        assertDouble("distance is 0",    0.0,     d.shortestDistance("Alice", "Alice"));
    }

    static void testDijkstraWeightBeatsHopCount() {
        section("Dijkstra weight beats hop count");
        // Graph:
        //   A --5.0-- B
        //   A --1.0-- C --1.0-- B   (2 hops but cost 2.0)
        // Dijkstra should prefer A->C->B (cost 2.0) over A->B (cost 5.0)
        AdjacencyMatrixGraph<String> g = new AdjacencyMatrixGraph<>();
        g.addVertex("A"); g.addVertex("B"); g.addVertex("C");
        g.addEdge("A", "B", 5.0);
        g.addEdge("A", "C", 1.0);
        g.addEdge("C", "B", 1.0);

        Dijkstra<String> d = new Dijkstra<>(g);
        DynamicArray<String> path = d.shortestPath("A", "B");

        assertDouble("cost is 2.0 not 5.0", 2.0, d.shortestDistance("A", "B"));
        assertEqual("path has 3 vertices",  3,    path.size());
        assertEqual("path goes via C",      "C",  path.get(1));
        System.out.println("        A->B via weight: " + path);
    }

    // ------------------------------------------------------------------ //
    //  Graph builders
    // ------------------------------------------------------------------ //

    /** Triangle: Alice-Bob(0.5), Bob-Carol(1.2), Alice-Carol(0.8) */
    static AdjacencyMatrixGraph<String> buildTriangle() {
        AdjacencyMatrixGraph<String> g = new AdjacencyMatrixGraph<>();
        g.addVertex("Alice"); g.addVertex("Bob"); g.addVertex("Carol");
        g.addEdge("Alice", "Bob",   0.5);
        g.addEdge("Bob",   "Carol", 1.2);
        g.addEdge("Alice", "Carol", 0.8);
        return g;
    }

    /** Chain: A-B-C-D (each weight 1.0) */
    static AdjacencyMatrixGraph<String> buildChain() {
        AdjacencyMatrixGraph<String> g = new AdjacencyMatrixGraph<>();
        g.addVertex("A"); g.addVertex("B"); g.addVertex("C"); g.addVertex("D");
        g.addEdge("A", "B", 1.0);
        g.addEdge("B", "C", 1.0);
        g.addEdge("C", "D", 1.0);
        return g;
    }

    /** Full 11-person social graph from network.csv */
    static AdjacencyMatrixGraph<String> buildSocialGraph() {
        AdjacencyMatrixGraph<String> g = new AdjacencyMatrixGraph<>();
        String[] people = {"Alice","Bob","Carol","Dave","Eve",
                           "Frank","Grace","Henry","Ivy","Jack","Kate"};
        for (String p : people) g.addVertex(p);

        g.addEdge("Alice", "Bob",   0.2); g.addEdge("Alice", "Carol", 0.9);
        g.addEdge("Bob",   "Dave",  0.3); g.addEdge("Bob",   "Eve",   0.7);
        g.addEdge("Carol", "Frank", 0.4); g.addEdge("Dave",  "Grace", 0.5);
        g.addEdge("Eve",   "Henry", 0.6); g.addEdge("Frank", "Ivy",   0.2);
        g.addEdge("Grace", "Jack",  0.8); g.addEdge("Henry", "Kate",  0.3);
        g.addEdge("Alice", "Dave",  1.5); g.addEdge("Carol", "Eve",   0.8);
        g.addEdge("Bob",   "Frank", 1.2); g.addEdge("Dave",  "Henry", 0.4);
        g.addEdge("Grace", "Kate",  0.2); g.addEdge("Ivy",   "Jack",  0.6);
        g.addEdge("Jack",  "Kate",  0.1); g.addEdge("Kate",  "Alice", 2.0);
        g.addEdge("Frank", "Grace", 0.9); g.addEdge("Henry", "Ivy",   0.7);
        return g;
    }

    // ------------------------------------------------------------------ //
    //  Assertion helpers
    // ------------------------------------------------------------------ //

    static void section(String name) {
        System.out.println("\n  [ " + name + " ]");
    }

    static <T> void assertEqual(String label, T expected, T actual) {
        if (expected == null ? actual == null : expected.equals(actual)) {
            System.out.println("    PASS  " + label);
            passed++;
        } else {
            System.out.println("    FAIL  " + label
                + "  expected=" + expected + "  actual=" + actual);
            failed++;
        }
    }

    static void assertDouble(String label, double expected, double actual) {
        boolean pass = (Double.isInfinite(expected) && Double.isInfinite(actual)) || Math.abs(expected - actual) < 0.001;
        if (pass) {
            System.out.println("    PASS  " + label);
            passed++;
        } else {
            System.out.println("    FAIL  " + label
                + "  expected=" + expected + "  actual=" + actual);
            failed++;
        }
    }

    static void assertTrue(String label, boolean condition) {
        assertEqual(label, true, condition);
    }

    static void assertFalse(String label, boolean condition) {
        assertEqual(label, false, condition);
    }
}