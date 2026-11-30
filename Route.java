import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Route<T> {
    private final List<T> stations;
    private final List<Edge<T>> segments;
    private final int totalTime;

    public Route(T start, List<Edge<T>> segments) {
        this.segments = segments;
        this.stations = new ArrayList<>();
        int time = 0;
        if (start != null) {
            stations.add(start);
        }
        for (Edge<T> edge : segments) {
            stations.add(edge.getTo());
            time += edge.getWeight();
        }
        this.totalTime = time;
    }

    public static <T> Route<T> notFound() {
        return new Route<>(null, Collections.emptyList());
    }

    public boolean isFound() {
        return !stations.isEmpty();
    }

    public List<T> getStations() {
        return stations;
    }

    public List<Edge<T>> getSegments() {
        return segments;
    }

    public int getTotalTime() {
        return totalTime;
    }

    public int getStops() {
        return segments.size();
    }

    public int getTransfers() {
        int transfers = 0;
        for (int i = 1; i < segments.size(); i++) {
            if (!segments.get(i).getLine().equals(segments.get(i - 1).getLine())) {
                transfers++;
            }
        }
        return transfers;
    }
}
