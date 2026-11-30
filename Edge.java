public class Edge<T> {
    private final T from;
    private final T to;
    private int weight;
    private final String line;

    public Edge(T from, T to, int weight, String line) {
        this.from = from;
        this.to = to;
        this.weight = weight;
        this.line = line;
    }

    public T getFrom() {
        return from;
    }

    public T getTo() {
        return to;
    }

    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }

    public String getLine() {
        return line;
    }

    @Override
    public String toString() {
        return from + " -> " + to + " (" + weight + " min, " + line + ")";
    }
}
