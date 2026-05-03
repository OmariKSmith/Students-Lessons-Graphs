package com.javaschool;

import java.util.List;
import java.util.ArrayList;

/**
 * Adjacency-list implementation of {@link ListGraph} backed entirely by
 * custom data structures — {@link HashTable} and {@link DynamicArray}.
 *
 * <p>The graph is undirected and weighted. Every logical edge A–B is stored
 * in both A's neighbor table and B's neighbor table, but counted once.
 *
 * <p>Because {@link HashTable} has no iterator, each vertex's neighbor
 * table is paired with a {@link DynamicArray} of its keys. The two are
 * kept in sync on every add and remove so that iteration is always possible
 * without modifying HashTable.
 *
 * <pre>
 * Complexity
 *   addVertex        O(1) amortized
 *   removeVertex     O(V + E)
 *   addEdge          O(1) amortized
 *   removeEdge       O(1) amortized
 *   hasEdge          O(1) average
 *   getEdgeWeight    O(1) average
 *   neighbors        O(1)
 *   degree           O(1)
 *   bfs / dfs        O(V + E)
 * </pre>
 *
 * @param <T> vertex value type
 */
public class AdjacencyListGraph<T> implements ListGraph<T> {

    // ------------------------------------------------------------------ //
    //  AdjEntry — pairs a neighbor HashTable with an ordered key list
    //  so that the neighbor set is both O(1) lookups and iterable.
    // ------------------------------------------------------------------ //

    private static class AdjEntry<T> {
        /** neighbor → weight */
        final HashTable<T, Double> table = new HashTable<>(4);
        /** insertion-ordered list of neighbor keys — used for iteration */
        final DynamicArray<T> keys  = new DynamicArray<>();

        /** Adds neighbor with weight. Returns false if already present. */
        boolean put(T neighbor, double weight) {
            if (table.get(neighbor) != null) return false;   // already exists
            table.put(neighbor, weight);
            keys.add(neighbor);
            return true;
        }

        /** Removes neighbor. Returns true if it was present. */
        boolean remove(T neighbor) {
            if (table.remove(neighbor) == null) return false;
            keys.remove(neighbor);                            // O(N) scan in DynamicArray
            return true;
        }

        /** Returns the weight for neighbor, or null if absent. */
        Double get(T neighbor) { return table.get(neighbor); }

        /** Returns true if neighbor is present. */
        boolean contains(T neighbor) { return table.get(neighbor) != null; }

        /** Number of neighbors. */
        int size() { return keys.size(); }
    }

    // ------------------------------------------------------------------ //
    //  Fields
    // ------------------------------------------------------------------ //

    /** vertex → its AdjEntry (neighbor table + key list) */
    private final HashTable<T, AdjEntry<T>> adjList = new HashTable<>(16);

    /** insertion-ordered list of all vertices — required for iteration */
    private final DynamicArray<T> vertexKeys = new DynamicArray<>();

    private int edgeCount = 0;

    // ------------------------------------------------------------------ //
    //  Vertex operations
    // ------------------------------------------------------------------ //

    @Override
    public boolean addVertex(T value) {
        if (adjList.get(value) != null) return false;
        adjList.put(value, new AdjEntry<>());
        vertexKeys.add(value);
        return true;
    }

    @Override
    public boolean removeVertex(T value) {
        AdjEntry<T> entry = adjList.get(value);
        if (entry == null) return false;

        // Subtract outgoing edges — each was counted as one logical edge
        edgeCount -= entry.size();

        // Scrub all reverse entries pointing at this vertex
        for (int i = 0; i < vertexKeys.size(); i++) {
            T other = vertexKeys.get(i);
            if (!other.equals(value)) {
                adjList.get(other).remove(value);
            }
        }

        adjList.remove(value);
        vertexKeys.remove(value);
        return true;
    }

    @Override
    public boolean containsVertex(T value) {
        return adjList.get(value) != null;
    }

    /** Returns an unmodifiable view of all vertices in insertion order. */
    public DynamicArray<T> vertices() {
        return vertexKeys.copy();
    }

    @Override
    public int vertexCount() { return vertexKeys.size(); }

    // ------------------------------------------------------------------ //
    //  Edge operations
    // ------------------------------------------------------------------ //

    @Override
    public boolean addEdge(T from, T to) { return addEdge(from, to, 1.0); }

    @Override
    public boolean addEdge(T from, T to, double weight) {
        requireVertex(from);
        requireVertex(to);

        if (!adjList.get(from).put(to, weight)) return false;  // already exists
        edgeCount++;
        adjList.get(to).put(from, weight);  // mirror for undirected
        return true;
    }

    @Override
    public boolean removeEdge(T from, T to) {
        if (!containsVertex(from) || !containsVertex(to)) return false;
        if (!adjList.get(from).remove(to)) return false;       // not present
        edgeCount--;
        adjList.get(to).remove(from);                          // remove mirror
        return true;
    }

    @Override
    public boolean hasEdge(T from, T to) {
        AdjEntry<T> entry = adjList.get(from);
        return entry != null && entry.contains(to);
    }

    @Override
    public double getEdgeWeight(T from, T to) {
        requireVertex(from);
        requireVertex(to);
        Double weight = adjList.get(from).get(to);
        if (weight == null)
            throw new IllegalArgumentException("No edge from " + from + " to " + to);
        return weight;
    }

    @Override public int edgeCount() { return edgeCount; }

    // ------------------------------------------------------------------ //
    //  Adjacency
    // ------------------------------------------------------------------ //

    /**
     * Returns a copy of the neighbor key list for {@code vertex}.
     * Backed by DynamicArray — safe to iterate without affecting the graph.
     */
    @Override
    public DynamicArray<T> neighbors(T vertex) {
        requireVertex(vertex);
        return adjList.get(vertex).keys.copy();
    }

    @Override
    public int degree(T vertex) {
        requireVertex(vertex);
        return adjList.get(vertex).size();
    }

    // ------------------------------------------------------------------ //
    //  Traversal
    // ------------------------------------------------------------------ //

    @Override
    public DynamicArray<T> bfs(T start) {
        requireVertex(start);

        DynamicArray<T> result  = new DynamicArray<>();
        java.util.HashSet<T> visited = new java.util.HashSet<>();
        java.util.ArrayDeque<T> queue = new java.util.ArrayDeque<>();

        visited.add(start);
        queue.offer(start);

        while (!queue.isEmpty()) {
            T current = queue.poll();
            result.add(current);
            DynamicArray<T> neighborKeys = adjList.get(current).keys;
            for (int i = 0; i < neighborKeys.size(); i++) {
                T neighbor = neighborKeys.get(i);
                if (visited.add(neighbor)) queue.offer(neighbor);
            }
        }
        return result;
    }

    @Override
    public DynamicArray<T> dfs(T start) {
        requireVertex(start);
        DynamicArray<T> result = new DynamicArray<>();
        java.util.HashSet<T> visited = new java.util.HashSet<>();
        dfsRecurse(start, visited, result);
        return result;
    }

    private void dfsRecurse(T vertex, java.util.HashSet<T> visited, DynamicArray<T> result) {
        visited.add(vertex);
        result.add(vertex);
        DynamicArray<T> neighborKeys = adjList.get(vertex).keys;
        for (int i = 0; i < neighborKeys.size(); i++) {
            T neighbor = neighborKeys.get(i);
            if (!visited.contains(neighbor)) dfsRecurse(neighbor, visited, result);
        }
    }

    // ------------------------------------------------------------------ //
    //  Graph properties
    // ------------------------------------------------------------------ //

    @Override public boolean isEmpty() { return vertexKeys.isEmpty(); }

    @Override
    public void clear() {
        adjList.rehash(1);
        vertexKeys.clear();
        edgeCount = 0;
    }

    // ------------------------------------------------------------------ //
    //  Helpers
    // ------------------------------------------------------------------ //

    private void requireVertex(T value) {
        if (adjList.get(value) == null)
            throw new IllegalArgumentException("Vertex not found: " + value);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("AdjacencyListGraph (V=").append(vertexCount())
                .append(", E=").append(edgeCount).append(")\n");
        for (int i = 0; i < vertexKeys.size(); i++) {
            T v = vertexKeys.get(i);
            AdjEntry<T> entry = adjList.get(v);
            sb.append("  ").append(v).append(" -> {");
            for (int j = 0; j < entry.keys.size(); j++) {
                T neighbor = entry.keys.get(j);
                sb.append(neighbor).append(":").append(entry.get(neighbor));
                if (j < entry.keys.size() - 1) sb.append(", ");
            }
            sb.append("}\n");
        }
        return sb.toString();
    }
}