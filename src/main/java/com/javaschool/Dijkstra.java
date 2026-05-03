package com.javaschool;

import java.util.Arrays;

/**
 * Dijkstra's shortest-path algorithm over an {@link AdjacencyMatrixGraph}.
 *
 * <p>Finds the minimum-cost path between two vertices where cost is the sum
 * of edge weights along the path — not the number of hops.
 *
 * <p>Uses a min-heap (priority queue) keyed on tentative distance.
 * All edge weights must be non-negative.
 *
 * <pre>
 * Complexity
 *   Time   O(V^2 log V)  — V^2 relaxation steps, log V heap operations each
 *   Space  O(V)          — dist[], prev[], settled[] arrays
 * </pre>
 *
 * @param <T> vertex value type
 */
public class Dijkstra<T> {

    private  Graph<T> graph;

    private static class Entry implements Comparable<Entry> {
        final double distance;
        final int vertexIdx;

        Entry(double distance, int vertexIdx) {
            this.distance = distance;
            this.vertexIdx = vertexIdx;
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


    public Dijkstra(Graph<T> graph) {
       this.graph = graph;
    }
    // ------------------------------------------------------------------ //
    //  Public API
    // ------------------------------------------------------------------ //

    /**
     * Returns the shortest path from source to target as an ordered list,
     * source first, target last. Returns an empty list if no path exists.
     */
    public DynamicArray<T> shortestPath(T source, T target) {
        return run(source, target).path;
    }

    /**
     * Returns the total cost of the shortest path from source to target.
     * Returns Double.POSITIVE_INFINITY if target is unreachable.
     */
    public double shortestDistance(T source, T target) {
        return run(source, target).distance;
    }

    // ------------------------------------------------------------------ //
    //  Core algorithm
    // ------------------------------------------------------------------ //

    private Result run(T source, T target) {
        // null checks for initial fast fail
        requireVertex(source);
        requireVertex(target);

        AdjacencyMatrixGraph<T> adj;
        if(graph instanceof AdjacencyMatrixGraph<T>) {
            adj = (AdjacencyMatrixGraph<T>) graph;


            System.out.println("graph " + adj.vertexList());
            //AdjacencyMatrixGraph references
            HashTable<T, Integer> indexMap = adj.indexMap();
            DynamicArray<T> vertices = adj.vertexList();
            double[][] matrix = adj.matrix();
            int n = vertices.size();

            //Dijkstra references

            //Capture indexes
            int srcIdx = indexMap.get(source);
            int tgtIdx = indexMap.get(target);


            // dist[i] = best known total cost from source to vertex i
            double[] dist = new double[n];
            Arrays.fill(dist, Double.POSITIVE_INFINITY);
            dist[srcIdx] = 0.0;

            // prev[i] = index of the predecessor on the cheapest path to i
            int[] prev = new int[n];
            Arrays.fill(prev, -1);

            // Min-heap entries ordered by tentative distance.

            PriorityQueue<Entry> heap = new PriorityQueue<>();
            // When the
            heap.add(new Entry(0.0, srcIdx));

            boolean[] settled = new boolean[n];

            while (heap.size() > 0) {
                // capture entry
                Entry entry = heap.remove();
                // capture entry distance
                double curDist = entry.distance;
                // capture entry index
                int cur = entry.vertexIdx;

                // Discard stale heap entries
                if (settled[cur]) continue;
                // set settled
                settled[cur] = true;

                // Early exit once target is settled
                if (cur == tgtIdx) break;

                // Relax every edge out of cur (scan row of matrix)
                for (int j = 0; j < n; j++) {
                    if (settled[j]) continue;
                    // get weight of current matrix value
                    double w = matrix[cur][j];

                    // check if has no edge
                    if (Double.isNaN(w)) continue;    // no edge

                    // relaxation phase

                    // current shortest path weight + weight to next vertex
                    double candidate = curDist + w;

                    //RE
                    // is the path through cur < prev path
                    if (candidate < dist[j]) {// candidate  < infinity
                        dist[j] = candidate;
                        prev[j] = cur;
                        heap.add(new Entry(candidate, j));
                    }
                }
            }

            // Target unreachable
            if (dist[tgtIdx] == Double.POSITIVE_INFINITY)
                return new Result(new DynamicArray<>(), Double.POSITIVE_INFINITY);

            // Reconstruct path by walking prev[] backwards from target
            DynamicArray<T> path = new DynamicArray<>();
            for (int at = tgtIdx; at != -1; at = prev[at])
                path.add(vertices.get(at));

            // Reverse in place — path was built target→source, we need source→target
            for (int lo = 0, hi = path.size() - 1; lo < hi; lo++, hi--) {
                T tmp = path.get(lo);
                path.set(lo, path.get(hi));
                path.set(hi, tmp);
            }

            return new Result(path, dist[tgtIdx]);
        }
        else return null;
    }

    // ------------------------------------------------------------------ //
    //  Entry — wraps (distance, vertexIdx) so PriorityQueue<T extends
    //  Comparable> can order heap entries by tentative distance.
    // ------------------------------------------------------------------ //



    // ------------------------------------------------------------------ //
    //  Helpers
    // ------------------------------------------------------------------ //

    private void requireVertex(T value) {
        if (!graph.containsVertex(value))
            throw new IllegalArgumentException("Person not found in network: " + value);
    }
}