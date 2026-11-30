import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;

public class DataLoader {
    private final String stationsFile;
    private final String connectionsFile;
    private int skippedLines;

    public DataLoader(String stationsFile, String connectionsFile) {
        this.stationsFile = stationsFile;
        this.connectionsFile = connectionsFile;
    }

    public int getSkippedLines() {
        return skippedLines;
    }

    public String getStationsFile() {
        return stationsFile;
    }

    public String getConnectionsFile() {
        return connectionsFile;
    }

    public int loadStations(Graph<Station> graph, Map<String, Station> index) throws IOException {
        int loaded = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(stationsFile))) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 2 || parts[0].isBlank()) {
                    skippedLines++;
                    continue;
                }
                Station station = index.get(parts[0].trim().toLowerCase());
                if (station == null) {
                    station = new Station(parts[0]);
                    index.put(station.key(), station);
                    graph.addVertex(station);
                    loaded++;
                }
                for (String lineName : parts[1].split(";")) {
                    station.addLine(lineName);
                }
            }
        }
        return loaded;
    }

    public int loadConnections(Graph<Station> graph, Map<String, Station> index) throws IOException {
        int loaded = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(connectionsFile))) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 4) {
                    skippedLines++;
                    continue;
                }
                Station from = index.get(parts[0].trim().toLowerCase());
                Station to = index.get(parts[1].trim().toLowerCase());
                int minutes;
                try {
                    minutes = Integer.parseInt(parts[2].trim());
                } catch (NumberFormatException e) {
                    skippedLines++;
                    continue;
                }
                if (from == null || to == null || minutes <= 0 || !graph.addEdge(from, to, minutes, parts[3].trim())) {
                    skippedLines++;
                    continue;
                }
                loaded++;
            }
        }
        return loaded;
    }

    public void save(Graph<Station> graph) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(stationsFile))) {
            writer.write("name,lines");
            writer.newLine();
            for (Station station : graph.getVertices()) {
                writer.write(station.getName() + "," + String.join(";", station.getLines()));
                writer.newLine();
            }
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(connectionsFile))) {
            writer.write("from,to,minutes,line");
            writer.newLine();
            for (Edge<Station> edge : graph.getAllEdges()) {
                writer.write(edge.getFrom().getName() + "," + edge.getTo().getName() + ","
                        + edge.getWeight() + "," + edge.getLine());
                writer.newLine();
            }
        }
    }
}
