package com.javaschool;

/**
 * Dijkstra's shortest-path algorithm over an {@link AdjacencyListGraph}.
 *
 * <p>Finds the minimum-cost path between two vertices where cost is the
 * sum of edge weights along the path — not the number of hops.
 *
 * <p>Because the list graph stores only actual edges, the relaxation step
 * visits only real neighbors rather than scanning a full matrix row.
 * This makes it faster than the matrix version for sparse graphs.
 *
 * <p>Uses the custom {@link PriorityQueue} ordered by an {@link Entry}
 * that implements {@link Comparable} — no external Comparator needed.
 *
 * <pre>
 * Complexity
 *   Time   O((V + E) log V)  — each edge relaxed once, log V heap ops
 *   Space  O(V)              — dist, prev, settled maps
 * </pre>
 *
 * @param <T> vertex value type — must match the graph's type parameter
 */
public class DijkstraList<T> {

    private final AdjacencyListGraph<T> graph;

    private static class Entry implements Comparable<Entry> {
        final double distance;
        final Object vertex;

        Entry(double distance, Object vertex) {
            this.distance = distance;
            this.vertex = vertex;
        }

        @Override
        public int compareTo(Entry other) {
            return Double.compare(this.distance, other.distance);
        }
    }

    // ------------------------------------------------------------------ //
    //  Result container
    // ------------------------------------------------------------------ //

    private class Result {
        final DynamicArray<T> path;
        final double distance;

        Result(DynamicArray<T> path, double distance) {
            this.path = path;
            this.distance = distance;
        }
    }
    public DijkstraList(AdjacencyListGraph<T> graph) {
        this.graph = graph;
    }

    // ------------------------------------------------------------------ //
    //  Public API
    // ------------------------------------------------------------------ //

    /**
     * Returns the shortest path from {@code source} to {@code target}
     * as an ordered DynamicArray, source first, target last.
     * Returns an empty array if no path exists.
     *
     * @throws IllegalArgumentException if either vertex is not in the graph
     */
    public DynamicArray<T> shortestPath(T source, T target) {
        return run(source, target).path;
    }

    /**
     * Returns the total cost of the shortest path from {@code source}
     * to {@code target}.
     * Returns {@code Double.POSITIVE_INFINITY} if target is unreachable.
     *
     * @throws IllegalArgumentException if either vertex is not in the graph
     */
    public double shortestDistance(T source, T target) {
        return run(source, target).distance;
    }

    // ------------------------------------------------------------------ //
    //  Core algorithm
    // ------------------------------------------------------------------ //

    private Result run(T source, T target) {
        requireVertex(source);
        requireVertex(target);

        // dist — best known cost from source to each vertex
        HashTable<T, Double> dist = new HashTable<>(graph.vertexCount() * 2);

        // prev — predecessor vertex on the cheapest path to each vertex
        HashTable<T, T> prev = new HashTable<>(graph.vertexCount() * 2);

        // settled — vertices whose shortest distance is finalised.
        // HashTable<T, Boolean> used as a set: presence = settled.
        HashTable<T, Boolean> settled = new HashTable<>(graph.vertexCount() * 2);

        // Initialise all distances to infinity
        for (T v : graph.vertices()) {
            dist.put(v, Double.POSITIVE_INFINITY);
        }
        dist.put(source, 0.0);

        // Min-heap — ordered by Entry.compareTo (distance ascending)
        PriorityQueue<Entry> heap = new PriorityQueue<>();
        heap.add(new Entry(0.0, source));

        while (heap.size() > 0) {
            Entry  entry   = heap.remove();
            @SuppressWarnings("unchecked")
            T cur = (T) entry.vertex;
            double curDist = entry.distance;

            // Discard stale heap entries
            if (settled.get(cur) != null) continue;
            settled.put(cur, Boolean.TRUE);

            // Early exit once target is finalised
            if (cur.equals(target)) break;

            // Relax only actual neighbors — no full row scan needed
            DynamicArray<T> neighborList = graph.neighbors(cur);
            for (int ni = 0; ni < neighborList.size(); ni++) {
                T neighbor = neighborList.get(ni);
                if (settled.get(neighbor) != null) continue;

                double w = graph.getEdgeWeight(cur, neighbor);
                double candidate = curDist + w;
                Double best = dist.get(neighbor);

                if (best == null || candidate < best) {
                    dist.put(neighbor, candidate);
                    prev.put(neighbor, cur);
                    heap.add(new Entry(candidate, neighbor));
                }
            }
        }

        // Target unreachable
        Double finalDist = dist.get(target);
        if (finalDist == null || finalDist == Double.POSITIVE_INFINITY)
            return new Result(new DynamicArray<>(), Double.POSITIVE_INFINITY);

        // Reconstruct path by walking prev backwards from target
        DynamicArray<T> path = new DynamicArray<>();
        T at = target;
        while (at != null) {
            path.add(at);
            at = prev.get(at);
        }

        // Reverse in place — path was built target→source
        for (int lo = 0, hi = path.size() - 1; lo < hi; lo++, hi--) {
            T tmp = path.get(lo);
            path.set(lo, path.get(hi));
            path.set(hi, tmp);
        }

        return new Result(path, finalDist);
    }

    // ------------------------------------------------------------------ //
    //  Entry — heap element ordered by distance
    //  Stores vertex as Object to satisfy PriorityQueue<T extends Comparable>
    //  bound without requiring T itself to be Comparable.
    // ------------------------------------------------------------------ //



    // ------------------------------------------------------------------ //
    //  Helpers
    // ------------------------------------------------------------------ //

    private void requireVertex(T value) {
        if (!graph.containsVertex(value))
            throw new IllegalArgumentException(
                    "Person not found in network: " + value);
    }
}