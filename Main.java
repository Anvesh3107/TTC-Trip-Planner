import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner input = new Scanner(System.in);
    private static TransitManager manager;

    public static void main(String[] args) {
        String stationsFile = args.length > 0 ? args[0] : "stations.csv";
        String connectionsFile = args.length > 1 ? args[1] : "connections.csv";
        manager = new TransitManager(new DataLoader(stationsFile, connectionsFile), 5);

        try {
            System.out.println(manager.load());
        } catch (IOException e) {
            System.out.println("Could not load data files: " + e.getMessage());
            System.out.println("Make sure " + stationsFile + " and " + connectionsFile + " are in the same folder.");
            return;
        }

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ");
            switch (choice) {
                case 1 -> planRoute(true);
                case 2 -> planRoute(false);
                case 3 -> checkConnection();
                case 4 -> reachableWithin();
                case 5 -> searchStation();
                case 6 -> listByName();
                case 7 -> listByConnections();
                case 8 -> listByLine();
                case 9 -> manageNetwork();
                case 10 -> showStatistics();
                case 11 -> showHistory();
                case 12 -> saveData();
                case 0 -> running = !confirmExit();
                default -> System.out.println("Invalid option, please try again.");
            }
        }
        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("========== TTC TRIP PLANNER ==========");
        System.out.println(" 1. Fastest route");
        System.out.println(" 2. Route with fewest stops");
        System.out.println(" 3. Check if two stations are connected");
        System.out.println(" 4. Stations reachable within a time limit");
        System.out.println(" 5. Search for a station");
        System.out.println(" 6. List stations A-Z");
        System.out.println(" 7. List busiest stations (most connections)");
        System.out.println(" 8. View stations by line");
        System.out.println(" 9. Manage network");
        System.out.println("10. Network statistics");
        System.out.println("11. Recent searches");
        System.out.println("12. Save changes");
        System.out.println(" 0. Exit");
    }

    private static void planRoute(boolean fastest) {
        Station start = askStation("From station: ");
        if (start == null) {
            return;
        }
        Station end = askStation("To station: ");
        if (end == null) {
            return;
        }
        long startTime = System.nanoTime();
        Route<Station> route = fastest ? manager.fastestRoute(start, end) : manager.fewestStopsRoute(start, end);
        long elapsed = System.nanoTime() - startTime;
        printRoute(route, fastest ? "Fastest route" : "Fewest stops route");
        System.out.printf("(Calculated in %.3f ms)%n", elapsed / 1_000_000.0);
    }

    private static void printRoute(Route<Station> route, String title) {
        if (!route.isFound()) {
            System.out.println("No route found between these stations.");
            return;
        }
        System.out.println();
        System.out.println("--- " + title + " ---");
        List<Station> stations = route.getStations();
        List<Edge<Station>> segments = route.getSegments();
        if (segments.isEmpty()) {
            System.out.println("You are already at " + stations.get(0).getName() + ".");
            return;
        }
        String currentLine = "";
        int elapsed = 0;
        for (int i = 0; i < segments.size(); i++) {
            Edge<Station> segment = segments.get(i);
            if (!segment.getLine().equals(currentLine)) {
                String action = currentLine.isEmpty() ? "Board " : "Transfer to ";
                System.out.println("  >> " + action + segment.getLine() + " at " + stations.get(i).getName());
                currentLine = segment.getLine();
            }
            elapsed += segment.getWeight();
            System.out.printf("     %-28s %3d min%n", segment.getTo().getName(), elapsed);
        }
        System.out.println("Total time: " + route.getTotalTime() + " min | Stops: " + route.getStops()
                + " | Transfers: " + route.getTransfers());
    }

    private static void checkConnection() {
        Station start = askStation("First station: ");
        if (start == null) {
            return;
        }
        Station end = askStation("Second station: ");
        if (end == null) {
            return;
        }
        if (manager.isConnected(start, end)) {
            System.out.println(start.getName() + " and " + end.getName() + " are connected.");
        } else {
            System.out.println(start.getName() + " and " + end.getName() + " are NOT connected.");
        }
    }

    private static void reachableWithin() {
        Station start = askStation("Starting station: ");
        if (start == null) {
            return;
        }
        int minutes = readPositiveInt("Time limit in minutes: ");
        List<Map.Entry<Station, Integer>> reachable = manager.reachableWithin(start, minutes);
        if (reachable.isEmpty()) {
            System.out.println("No stations reachable within " + minutes + " minutes.");
            return;
        }
        System.out.println(reachable.size() + " stations reachable within " + minutes + " minutes of " + start.getName() + ":");
        for (Map.Entry<Station, Integer> entry : reachable) {
            System.out.printf("  %-28s %3d min%n", entry.getKey().getName(), entry.getValue());
        }
    }

    private static void searchStation() {
        String name = readLine("Enter station name (full or partial): ");
        if (name.isBlank()) {
            return;
        }
        Station[] sorted = manager.stationsSortedByName();
        int position = manager.binarySearchStation(sorted, name);
        if (position >= 0) {
            Station station = sorted[position];
            System.out.println("Found by binary search at position " + position + ": " + station);
            System.out.println("Connections:");
            for (Edge<Station> edge : manager.connectionsFrom(station)) {
                System.out.printf("  -> %-26s %3d min  (%s)%n", edge.getTo().getName(), edge.getWeight(), edge.getLine());
            }
            return;
        }
        List<Station> matches = manager.suggestStations(name);
        if (matches.isEmpty()) {
            System.out.println("No station matches \"" + name + "\".");
        } else {
            System.out.println("No exact match. Stations containing \"" + name + "\":");
            for (Station station : matches) {
                System.out.println("  " + station);
            }
        }
    }

    private static void listByName() {
        Station[] stations = manager.stationsSortedByName();
        System.out.println("All stations A-Z (" + stations.length + "):");
        for (int i = 0; i < stations.length; i++) {
            System.out.printf("%3d. %s%n", i + 1, stations[i]);
        }
    }

    private static void listByConnections() {
        Station[] stations = manager.stationsSortedByConnections();
        int count = Math.min(readPositiveInt("How many stations to show? "), stations.length);
        System.out.println("Top " + count + " stations by number of connections:");
        for (int i = 0; i < count; i++) {
            System.out.printf("%3d. %-28s %d connections%n", i + 1, stations[i].getName(), manager.connectionsOf(stations[i]));
        }
    }

    private static void listByLine() {
        for (Map.Entry<String, List<Station>> entry : manager.stationsByLine().entrySet()) {
            System.out.println(entry.getKey() + " (" + entry.getValue().size() + " stations):");
            StringBuilder names = new StringBuilder("  ");
            for (Station station : entry.getValue()) {
                names.append(station.getName()).append(station.isInterchange() ? "*" : "").append(", ");
            }
            names.setLength(names.length() - 2);
            System.out.println(names);
        }
        System.out.println("* = interchange station");
    }

    private static void manageNetwork() {
        System.out.println();
        System.out.println("--- Manage Network ---");
        System.out.println("1. Add station");
        System.out.println("2. Remove station");
        System.out.println("3. Add connection");
        System.out.println("4. Remove connection");
        System.out.println("5. Update travel time");
        System.out.println("0. Back");
        int choice = readInt("Choose an option: ");
        switch (choice) {
            case 1 -> {
                String name = readLine("New station name: ");
                String lines = readLine("Line(s), separated by ; : ");
                System.out.println(manager.addStation(name, lines) ? "Station added." : "Could not add station (blank or already exists).");
            }
            case 2 -> {
                Station station = askStation("Station to remove: ");
                if (station != null) {
                    System.out.println(manager.removeStation(station) ? "Station removed." : "Could not remove station.");
                }
            }
            case 3 -> {
                Station a = askStation("First station: ");
                Station b = a == null ? null : askStation("Second station: ");
                if (b != null) {
                    int minutes = readPositiveInt("Travel time in minutes: ");
                    String line = readLine("Line name: ");
                    System.out.println(manager.addConnection(a, b, minutes, line) ? "Connection added." : "Could not add connection (already exists or invalid).");
                }
            }
            case 4 -> {
                Station a = askStation("First station: ");
                Station b = a == null ? null : askStation("Second station: ");
                if (b != null) {
                    System.out.println(manager.removeConnection(a, b) ? "Connection removed." : "These stations are not directly connected.");
                }
            }
            case 5 -> {
                Station a = askStation("First station: ");
                Station b = a == null ? null : askStation("Second station: ");
                if (b != null) {
                    int minutes = readPositiveInt("New travel time in minutes: ");
                    System.out.println(manager.updateTravelTime(a, b, minutes) ? "Travel time updated." : "These stations are not directly connected.");
                }
            }
            case 0 -> {
            }
            default -> System.out.println("Invalid option.");
        }
    }

    private static void showStatistics() {
        System.out.println("--- Network Statistics ---");
        for (Map.Entry<String, Integer> entry : manager.statistics().entrySet()) {
            System.out.printf("  %-26s %d%n", entry.getKey(), entry.getValue());
        }
    }

    private static void showHistory() {
        List<String> history = manager.getHistory();
        if (history.isEmpty()) {
            System.out.println("No searches yet.");
            return;
        }
        System.out.println("Recent searches (newest first):");
        for (int i = 0; i < history.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + history.get(i));
        }
    }

    private static void saveData() {
        try {
            manager.save();
            System.out.println("Changes saved to CSV files.");
        } catch (IOException e) {
            System.out.println("Could not save: " + e.getMessage());
        }
    }

    private static boolean confirmExit() {
        if (!manager.hasUnsavedChanges()) {
            return true;
        }
        String answer = readLine("You have unsaved changes. Save before exiting? (y/n): ");
        if (answer.equalsIgnoreCase("y")) {
            saveData();
        }
        return true;
    }

    private static Station askStation(String prompt) {
        while (true) {
            String name = readLine(prompt);
            if (name.isBlank()) {
                System.out.println("Cancelled.");
                return null;
            }
            Station station = manager.findStation(name);
            if (station != null) {
                return station;
            }
            List<Station> matches = manager.suggestStations(name);
            if (matches.size() == 1) {
                System.out.println("Using " + matches.get(0).getName() + ".");
                return matches.get(0);
            }
            if (matches.isEmpty()) {
                System.out.println("Station not found. Try again or press Enter to cancel.");
            } else {
                System.out.print("Did you mean: ");
                StringBuilder names = new StringBuilder();
                for (Station match : matches) {
                    names.append(match.getName()).append(", ");
                }
                names.setLength(names.length() - 2);
                System.out.println(names);
            }
        }
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        if (!input.hasNextLine()) {
            System.exit(0);
        }
        return input.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            String text = readLine(prompt);
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Please enter a number greater than 0.");
        }
    }
}
