import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Graph<T> {
    private final Map<T, List<Edge<T>>> adjacency = new LinkedHashMap<>();

    public boolean addVertex(T vertex) {
        if (adjacency.containsKey(vertex)) {
            return false;
        }
        adjacency.put(vertex, new ArrayList<>());
        return true;
    }

    public boolean removeVertex(T vertex) {
        if (!adjacency.containsKey(vertex)) {
            return false;
        }
        for (Edge<T> edge : adjacency.get(vertex)) {
            adjacency.get(edge.getTo()).removeIf(e -> e.getTo().equals(vertex));
        }
        adjacency.remove(vertex);
        return true;
    }

    public boolean addEdge(T a, T b, int weight, String line) {
        if (!adjacency.containsKey(a) || !adjacency.containsKey(b) || a.equals(b) || hasEdge(a, b)) {
            return false;
        }
        adjacency.get(a).add(new Edge<>(a, b, weight, line));
        adjacency.get(b).add(new Edge<>(b, a, weight, line));
        return true;
    }

    public boolean removeEdge(T a, T b) {
        if (!hasEdge(a, b)) {
            return false;
        }
        adjacency.get(a).removeIf(e -> e.getTo().equals(b));
        adjacency.get(b).removeIf(e -> e.getTo().equals(a));
        return true;
    }

    public boolean updateWeight(T a, T b, int weight) {
        Edge<T> forward = findEdge(a, b);
        Edge<T> backward = findEdge(b, a);
        if (forward == null || backward == null) {
            return false;
        }
        forward.setWeight(weight);
        backward.setWeight(weight);
        return true;
    }

    public Edge<T> findEdge(T a, T b) {
        if (!adjacency.containsKey(a)) {
            return null;
        }
        for (Edge<T> edge : adjacency.get(a)) {
            if (edge.getTo().equals(b)) {
                return edge;
            }
        }
        return null;
    }

    public boolean hasEdge(T a, T b) {
        return findEdge(a, b) != null;
    }

    public boolean containsVertex(T vertex) {
        return adjacency.containsKey(vertex);
    }

    public List<Edge<T>> getEdges(T vertex) {
        List<Edge<T>> edges = adjacency.get(vertex);
        return edges == null ? Collections.emptyList() : edges;
    }

    public int degree(T vertex) {
        return getEdges(vertex).size();
    }

    public Set<T> getVertices() {
        return adjacency.keySet();
    }

    public List<Edge<T>> getAllEdges() {
        List<Edge<T>> result = new ArrayList<>();
        Set<T> processed = new HashSet<>();
        for (Map.Entry<T, List<Edge<T>>> entry : adjacency.entrySet()) {
            for (Edge<T> edge : entry.getValue()) {
                if (!processed.contains(edge.getTo())) {
                    result.add(edge);
                }
            }
            processed.add(entry.getKey());
        }
        return result;
    }

    public int vertexCount() {
        return adjacency.size();
    }

    public int edgeCount() {
        int total = 0;
        for (List<Edge<T>> edges : adjacency.values()) {
            total += edges.size();
        }
        return total / 2;
    }
}
