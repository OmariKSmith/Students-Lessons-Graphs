package com.javaschool;

import java.io.*;
import java.util.*;

/**
 * Social network shortest-path program.
 *
 * <p>Usage:
 * <pre>
 *   java Social -path|-distance &lt;network-file&gt; &lt;person1&gt; &lt;person2&gt;
 * </pre>
 *
 * <p>Network file format — one entry per line, three fields separated by commas:
 * <pre>
 *   Alice,Bob,0.3
 *   Alice,Carol,0.9
 *   Bob,Dave,0.5
 * </pre>
 *
 * <p>Lines starting with {@code #} are treated as comments and ignored.
 * Blank lines are ignored.
 *
 * <p>Output:
 * <ul>
 *   <li>{@code -path}     prints the shortest path: Alice → Bob → Dave
 *   <li>{@code -distance} prints the total cost:    0.80
 * </ul>
 */
public class Social {

    public static void main(String[] args) {
        if (args.length != 4) {
            printUsage();
            System.exit(1);
        }

        String mode   = args[0];
        String file   = args[1];
        String person1 = args[2];
        String person2 = args[3];

        if (!mode.equals("-path") && !mode.equals("-distance")) {
            System.err.println("Error: first argument must be -path or -distance");
            printUsage();
            System.exit(1);
        }

        // Build graph from file
        AdjacencyMatrixGraph<String> graph = new AdjacencyMatrixGraph<>();
        try {
            loadNetwork(file, graph);
        } catch (IOException e) {
            System.err.println("Error reading network file: " + e.getMessage());
            System.exit(1);
        }

        // Validate persons
        if (!graph.containsVertex(person1)) {
            System.err.println("Error: \"" + person1 + "\" not found in network.");
            System.exit(1);
        }
        if (!graph.containsVertex(person2)) {
            System.err.println("Error: \"" + person2 + "\" not found in network.");
            System.exit(1);
        }

        // Run Dijkstra
        Dijkstra<String> dijkstra = new Dijkstra<>(graph);

        if (mode.equals("-path")) {
            DynamicArray<String> path = dijkstra.shortestPath(person1, person2);
            if (path.isEmpty()) {
                System.out.println("No path found between " + person1 + " and " + person2);
            } else {
                System.out.println(formatPath(path));
                System.out.printf("Hops: %d%n", path.size() - 1);
                System.out.printf("Total cost: %.2f%n", dijkstra.shortestDistance(person1, person2));
            }
        } else {
            double dist = dijkstra.shortestDistance(person1, person2);
            if (dist == Double.POSITIVE_INFINITY) {
                System.out.println("No path found between " + person1 + " and " + person2);
            } else {
                System.out.printf("%.2f%n", dist);
            }
        }
    }

    // ------------------------------------------------------------------ //
    //  File loader
    // ------------------------------------------------------------------ //

    /**
     * Parses the social network file and populates the graph.
     *
     * <p>Each non-blank, non-comment line must have the format:
     * <pre>person1,person2,weight</pre>
     *
     * <p>Vertices are added automatically on first appearance.
     * Duplicate edges are silently ignored.
     */
    private static void loadNetwork(String filename,
                                    AdjacencyMatrixGraph<String> graph) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                String[] parts = line.split(",");
                if (parts.length != 3) {
                    System.err.printf("Warning: skipping malformed line %d: %s%n", lineNum, line);
                    continue;
                }

                String person1 = parts[0].trim();
                String person2 = parts[1].trim();
                double weight;

                try {
                    weight = Double.parseDouble(parts[2].trim());
                } catch (NumberFormatException e) {
                    System.err.printf("Warning: skipping line %d — invalid weight: %s%n", lineNum, parts[2]);
                    continue;
                }

                if (weight < 0) {
                    System.err.printf("Warning: skipping line %d — negative weight not allowed.%n", lineNum);
                    continue;
                }

                graph.addVertex(person1);
                graph.addVertex(person2);
                graph.addEdge(person1, person2, weight);
            }
        }
    }

    // ------------------------------------------------------------------ //
    //  Helpers
    // ------------------------------------------------------------------ //

    private static String formatPath(DynamicArray<String> path) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < path.size(); i++) {
            if (i > 0) sb.append(" -> ");
            sb.append(path.get(i));
        }
        return sb.toString();
    }

    private static void printUsage() {
        System.err.println("Usage: java Social -path|-distance <network-file> <person1> <person2>");
        System.err.println("  -path      print the shortest path between person1 and person2");
        System.err.println("  -distance  print the total cost of the shortest path");
        System.err.println();
        System.err.println("Network file format (CSV, one connection per line):");
        System.err.println("  person1,person2,weight");
        System.err.println("  # lines starting with # are comments");
    }
}