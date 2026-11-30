import java.io.IOException;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class TransitManager {
    private final Graph<Station> graph = new Graph<>();
    private final Map<String, Station> index = new HashMap<>();
    private final RouteFinder<Station> finder = new RouteFinder<>(graph);
    private final LinkedList<String> history = new LinkedList<>();
    private final DataLoader loader;
    private final int historyLimit;
    private boolean unsavedChanges;

    public TransitManager(DataLoader loader, int historyLimit) {
        this.loader = loader;
        this.historyLimit = historyLimit;
    }

    public String load() throws IOException {
        int stations = loader.loadStations(graph, index);
        int connections = loader.loadConnections(graph, index);
        String message = "Loaded " + stations + " stations and " + connections + " connections.";
        if (loader.getSkippedLines() > 0) {
            message += " Skipped " + loader.getSkippedLines() + " invalid lines.";
        }
        return message;
    }

    public void save() throws IOException {
        loader.save(graph);
        unsavedChanges = false;
    }

    public boolean hasUnsavedChanges() {
        return unsavedChanges;
    }

    public Station findStation(String name) {
        return index.get(name.trim().toLowerCase());
    }

    public List<Station> suggestStations(String partial) {
        String text = partial.trim().toLowerCase();
        List<Station> matches = Searcher.linearSearch(graph.getVertices(), s -> s.key().contains(text));
        Station[] sorted = matches.toArray(new Station[0]);
        Sorter.mergeSort(sorted);
        return List.of(sorted);
    }

    public Route<Station> fastestRoute(Station start, Station end) {
        addHistory("Fastest: " + start.getName() + " to " + end.getName());
        return finder.fastestRoute(start, end);
    }

    public Route<Station> fewestStopsRoute(Station start, Station end) {
        addHistory("Fewest stops: " + start.getName() + " to " + end.getName());
        return finder.fewestStopsRoute(start, end);
    }

    public boolean isConnected(Station start, Station end) {
        addHistory("Connection check: " + start.getName() + " and " + end.getName());
        return finder.isConnected(start, end);
    }

    public List<Map.Entry<Station, Integer>> reachableWithin(Station start, int minutes) {
        addHistory("Reachable within " + minutes + " min from " + start.getName());
        List<Map.Entry<Station, Integer>> result = new ArrayList<>();
        for (Map.Entry<Station, Integer> entry : finder.travelTimesFrom(start).entrySet()) {
            if (entry.getValue() <= minutes && !entry.getKey().equals(start)) {
                result.add(new AbstractMap.SimpleEntry<>(entry.getKey(), entry.getValue()));
            }
        }
        @SuppressWarnings("unchecked")
        Map.Entry<Station, Integer>[] array = result.toArray(new Map.Entry[0]);
        Comparator<Map.Entry<Station, Integer>> byTime = Map.Entry.comparingByValue();
        Sorter.mergeSort(array, byTime.thenComparing(Map.Entry.comparingByKey()));
        return List.of(array);
    }

    public Station[] stationsSortedByName() {
        Station[] stations = graph.getVertices().toArray(new Station[0]);
        Sorter.mergeSort(stations);
        return stations;
    }

    public Station[] stationsSortedByConnections() {
        Station[] stations = graph.getVertices().toArray(new Station[0]);
        Comparator<Station> byDegree = Comparator.comparingInt(graph::degree);
        Sorter.quickSort(stations, byDegree.reversed().thenComparing(Comparator.naturalOrder()));
        return stations;
    }

    public int binarySearchStation(Station[] sortedStations, String name) {
        return Searcher.binarySearch(sortedStations, new Station(name), Comparator.naturalOrder());
    }

    public int connectionsOf(Station station) {
        return graph.degree(station);
    }

    public Map<String, List<Station>> stationsByLine() {
        Map<String, List<Station>> byLine = new TreeMap<>();
        for (Station station : stationsSortedByName()) {
            for (String line : station.getLines()) {
                byLine.computeIfAbsent(line, k -> new ArrayList<>()).add(station);
            }
        }
        return byLine;
    }

    public boolean addStation(String name, String lines) {
        if (name.isBlank() || findStation(name) != null) {
            return false;
        }
        Station station = new Station(name);
        for (String line : lines.split(";")) {
            station.addLine(line);
        }
        graph.addVertex(station);
        index.put(station.key(), station);
        unsavedChanges = true;
        return true;
    }

    public boolean removeStation(Station station) {
        if (!graph.removeVertex(station)) {
            return false;
        }
        index.remove(station.key());
        unsavedChanges = true;
        return true;
    }

    public boolean addConnection(Station a, Station b, int minutes, String line) {
        if (minutes <= 0 || !graph.addEdge(a, b, minutes, line.trim())) {
            return false;
        }
        a.addLine(line);
        b.addLine(line);
        unsavedChanges = true;
        return true;
    }

    public boolean removeConnection(Station a, Station b) {
        boolean removed = graph.removeEdge(a, b);
        unsavedChanges |= removed;
        return removed;
    }

    public boolean updateTravelTime(Station a, Station b, int minutes) {
        boolean updated = minutes > 0 && graph.updateWeight(a, b, minutes);
        unsavedChanges |= updated;
        return updated;
    }

    public List<Edge<Station>> connectionsFrom(Station station) {
        return graph.getEdges(station);
    }

    public Map<String, Integer> statistics() {
        Map<String, Integer> stats = new TreeMap<>();
        int interchanges = Searcher.linearSearch(graph.getVertices(), Station::isInterchange).size();
        int totalTime = 0;
        for (Edge<Station> edge : graph.getAllEdges()) {
            totalTime += edge.getWeight();
        }
        stats.put("Stations", graph.vertexCount());
        stats.put("Connections", graph.edgeCount());
        stats.put("Interchange stations", interchanges);
        stats.put("Lines", stationsByLine().size());
        stats.put("Separate network parts", finder.countComponents());
        stats.put("Total track time (min)", totalTime);
        return stats;
    }

    public List<String> getHistory() {
        return history;
    }

    private void addHistory(String entry) {
        history.addFirst(entry);
        if (history.size() > historyLimit) {
            history.removeLast();
        }
    }
}
