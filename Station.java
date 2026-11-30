import java.util.ArrayList;
import java.util.List;

public class Station implements Comparable<Station> {
    private final String name;
    private final List<String> lines;

    public Station(String name) {
        this.name = name.trim();
        this.lines = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public List<String> getLines() {
        return lines;
    }

    public void addLine(String line) {
        String cleaned = line.trim();
        if (!cleaned.isEmpty() && !lines.contains(cleaned)) {
            lines.add(cleaned);
        }
    }

    public boolean isInterchange() {
        return lines.size() > 1;
    }

    public String key() {
        return name.toLowerCase();
    }

    @Override
    public int compareTo(Station other) {
        return name.compareToIgnoreCase(other.name);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Station)) {
            return false;
        }
        return key().equals(((Station) obj).key());
    }

    @Override
    public int hashCode() {
        return key().hashCode();
    }

    @Override
    public String toString() {
        return name + " (" + String.join(", ", lines) + ")";
    }
}
