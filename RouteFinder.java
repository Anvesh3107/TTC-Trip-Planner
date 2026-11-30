import java.util.AbstractMap;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import java.util.Stack;

public class RouteFinder<T> {
    private final Graph<T> graph;

    public RouteFinder(Graph<T> graph) {
        this.graph = graph;
    }

    public Route<T> fastestRoute(T start, T end) {
        if (!graph.containsVertex(start) || !graph.containsVertex(end)) {
            return Route.notFound();
        }
        Map<T, Edge<T>> previous = new HashMap<>();
        dijkstra(start, end, previous);
        return buildRoute(start, end, previous);
    }

    public Map<T, Integer> travelTimesFrom(T start) {
        if (!graph.containsVertex(start)) {
            return new HashMap<>();
        }
        return dijkstra(start, null, new HashMap<>());
    }

    private Map<T, Integer> dijkstra(T start, T target, Map<T, Edge<T>> previous) {
        Map<T, Integer> distance = new HashMap<>();
        Set<T> visited = new HashSet<>();
        PriorityQueue<Map.Entry<T, Integer>> queue = new PriorityQueue<>(Map.Entry.comparingByValue());
        distance.put(start, 0);
        queue.add(new AbstractMap.SimpleEntry<>(start, 0));

        while (!queue.isEmpty()) {
            Map.Entry<T, Integer> current = queue.poll();
            T vertex = current.getKey();
            if (!visited.add(vertex)) {
                continue;
            }
            if (vertex.equals(target)) {
                break;
            }
            for (Edge<T> edge : graph.getEdges(vertex)) {
                T next = edge.getTo();
                if (visited.contains(next)) {
                    continue;
                }
                int newDistance = current.getValue() + edge.getWeight();
                if (newDistance < distance.getOrDefault(next, Integer.MAX_VALUE)) {
                    distance.put(next, newDistance);
                    previous.put(next, edge);
                    queue.add(new AbstractMap.SimpleEntry<>(next, newDistance));
                }
            }
        }
        return distance;
    }

    public Route<T> fewestStopsRoute(T start, T end) {
        if (!graph.containsVertex(start) || !graph.containsVertex(end)) {
            return Route.notFound();
        }
        Map<T, Edge<T>> previous = new HashMap<>();
        Set<T> visited = new HashSet<>();
        Queue<T> queue = new LinkedList<>();
        visited.add(start);
        queue.add(start);

        while (!queue.isEmpty()) {
            T vertex = queue.poll();
            if (vertex.equals(end)) {
                break;
            }
            for (Edge<T> edge : graph.getEdges(vertex)) {
                T next = edge.getTo();
                if (visited.add(next)) {
                    previous.put(next, edge);
                    queue.add(next);
                }
            }
        }
        return buildRoute(start, end, previous);
    }

    public boolean isConnected(T start, T end) {
        if (!graph.containsVertex(start) || !graph.containsVertex(end)) {
            return false;
        }
        return depthFirstSearch(start).contains(end);
    }

    public Set<T> depthFirstSearch(T start) {
        Set<T> visited = new HashSet<>();
        Stack<T> stack = new Stack<>();
        stack.push(start);
        while (!stack.isEmpty()) {
            T vertex = stack.pop();
            if (!visited.add(vertex)) {
                continue;
            }
            for (Edge<T> edge : graph.getEdges(vertex)) {
                if (!visited.contains(edge.getTo())) {
                    stack.push(edge.getTo());
                }
            }
        }
        return visited;
    }

    public int countComponents() {
        Set<T> seen = new HashSet<>();
        int components = 0;
        for (T vertex : graph.getVertices()) {
            if (!seen.contains(vertex)) {
                seen.addAll(depthFirstSearch(vertex));
                components++;
            }
        }
        return components;
    }

    private Route<T> buildRoute(T start, T end, Map<T, Edge<T>> previous) {
        if (start.equals(end)) {
            return new Route<>(start, new ArrayList<>());
        }
        if (!previous.containsKey(end)) {
            return Route.notFound();
        }
        ArrayDeque<Edge<T>> stack = new ArrayDeque<>();
        T current = end;
        while (!current.equals(start)) {
            Edge<T> edge = previous.get(current);
            stack.push(edge);
            current = edge.getFrom();
        }
        List<Edge<T>> segments = new ArrayList<>();
        while (!stack.isEmpty()) {
            segments.add(stack.pop());
        }
        return new Route<>(start, segments);
    }
}
