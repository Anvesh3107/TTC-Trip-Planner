# 🚇 TTC Trip Planner

A Java console application that plans trips on Toronto's subway network using graph algorithms. It finds the fastest route, the route with the fewest stops, and every station you can reach within a time limit, with clear boarding and transfer instructions.

Built from scratch with **custom implementations** of Dijkstra's algorithm, BFS, DFS, merge sort, quick sort and binary search, on top of a **generic weighted graph**.

[![Java](https://img.shields.io/badge/Java-17%2B-orange?logo=openjdk&logoColor=white)](https://adoptium.net)
[![Dependencies](https://img.shields.io/badge/dependencies-none-brightgreen)](#-getting-started)
[![Interface](https://img.shields.io/badge/interface-console-blue)](#-preview)

---

## 📸 Preview

```
--- Fastest route ---
  >> Board Line 1 at Finch
     North York Centre               2 min
     Sheppard-Yonge                  4 min
     ...
     Bloor-Yonge                    23 min
  >> Transfer to Line 2 at Bloor-Yonge
     Sherbourne                     25 min
     ...
     Kennedy                        47 min
Total time: 47 min | Stops: 23 | Transfers: 1
(Calculated in 8.384 ms)
```

| Fastest route | Search & reachability | Network management |
|---|---|---|
| ![Fastest route](screenshots/fastest-route.png) | ![Search](screenshots/search-and-reachability.png) | ![Network management](screenshots/network-management.png) |

---

## ✨ Features

| # | Feature | How it works |
|---|---|---|
| 1 | **Fastest route** | Dijkstra's algorithm with a priority queue, using travel times as edge weights |
| 2 | **Fewest stops** | Breadth-First Search (BFS) |
| 3 | **Connectivity check** | Depth-First Search (DFS) |
| 4 | **Reachable within N minutes** | Single-source Dijkstra, results sorted by travel time |
| 5 | **Station search** | Binary search for exact names, linear search for partial names with suggestions |
| 6 | **Stations A–Z** | Custom merge sort |
| 7 | **Busiest stations** | Custom quick sort by number of connections |
| 8 | **Stations by line** | Grouped with a `TreeMap`; interchange stations marked |
| 9 | **Manage network** | Add or remove stations and connections, update travel times at runtime |
| 10 | **Network statistics** | Station/connection counts, interchanges, connected components (DFS) |
| 11 | **Recent searches** | Last 5 searches kept in a `LinkedList` |
| 12 | **Save changes** | Writes the updated network back to CSV |

Other highlights:
- **No hardcoded data.** The whole network is loaded from CSV files at startup.
- **Transfer detection.** Routes show where to board and where to change lines.
- **Crash-proof input.** Invalid numbers, unknown stations and missing files are handled cleanly, with "Did you mean…" suggestions.
- **Zero dependencies.** Pure Java standard library.

---

## 🚀 Getting Started

### Requirements
- Java JDK 17 or newer ([Eclipse Temurin](https://adoptium.net) recommended)

### Run it

```bash
git clone https://github.com/Anvesh3107/TTC-Trip-Planner.git
cd TTC-Trip-Planner
javac *.java
java Main
```

`stations.csv` and `connections.csv` must be in the folder you run the program from.

You can also load your own network files:

```bash
java Main my_stations.csv my_connections.csv
```

---

## 🗂️ Project Structure

```
TTC-Trip-Planner/
├── Main.java             Menu, user input and output
├── TransitManager.java   Application logic; connects the UI to the data structures and algorithms
├── Graph.java            Generic undirected weighted graph (adjacency list)
├── Edge.java             A weighted connection between two vertices
├── Station.java          A subway station (vertex)
├── Route.java            Result of a route search
├── RouteFinder.java      Dijkstra, BFS, DFS and connected components
├── Sorter.java           Generic merge sort and quick sort
├── Searcher.java         Generic binary search and linear search
├── DataLoader.java       Reads and writes the CSV files
├── stations.csv          Station data
└── connections.csv       Connection data with travel times
```

### Architecture

```
               Main
                │
                ▼
          TransitManager
   ┌──────┬─────┼──────┬────────┐
   ▼      ▼     ▼      ▼        ▼
DataLoader Graph RouteFinder Sorter Searcher
   │       │       │
   ▼       ▼       ▼
  CSV  Station,   Route
 files  Edge
```

`Main` only talks to `TransitManager`. Each class has a single responsibility, so algorithms, storage and the user interface can change independently.

---

## 🧠 Data Structures & Algorithms

### Graph representation

The network is an **undirected weighted graph** stored as an **adjacency list**:

```java
Map<T, List<Edge<T>>> adjacency = new LinkedHashMap<>();
```

Each station maps to its list of outgoing connections. An adjacency list was chosen over a matrix because transit networks are **sparse**: 70 stations with 70 connections need O(V + E) space with a list, versus 4,900 cells with a matrix.

### Algorithms

| Algorithm | Used for | Time | Space |
|---|---|---|---|
| Dijkstra (priority queue) | Fastest route, reachable stations | O((V + E) log V) | O(V) |
| Breadth-First Search | Fewest stops | O(V + E) | O(V) |
| Depth-First Search (iterative) | Connectivity, components | O(V + E) | O(V) |
| Merge sort | A–Z listing, sorting results | O(n log n) | O(n) |
| Quick sort (middle pivot) | Busiest stations | O(n log n) avg, O(n²) worst | O(log n) |
| Binary search | Exact station lookup | O(log n) | O(1) |
| Linear search | Partial-name matching | O(n) | O(k) |
| HashMap lookup | Station by name | O(1) average | O(V) |

### Java features used

- **Generics:** `Graph<T>`, `Edge<T>`, `Route<T>`, `RouteFinder<T>`, generic sort and search methods, bounded types (`<T extends Comparable<? super T>>`) and wildcards (`Comparator<? super T>`, `Predicate<? super T>`)
- **Collections Framework:** `HashMap`, `LinkedHashMap`, `TreeMap`, `ArrayList`, `LinkedList`, `PriorityQueue`, `HashSet`, `Stack`, `ArrayDeque`
- **Hashing:** `Station` overrides `equals()` and `hashCode()` for case-insensitive lookups
- **Functional style:** lambdas, method references and comparator chaining
- **File I/O:** `BufferedReader` and `BufferedWriter` with try-with-resources

---

## 📄 Data Format

**stations.csv**: station name and the line(s) it belongs to, separated by `;`

```csv
name,lines
Union,Line 1
Bloor-Yonge,Line 1;Line 2
```

**connections.csv**: two connected stations, the travel time in minutes and the line

```csv
from,to,minutes,line
Union,King,2,Line 1
Bloor-Yonge,Sherbourne,2,Line 2
```

The included data covers **Line 1 (Yonge–University), Line 2 (Bloor–Danforth) and Line 4 (Sheppard)**: 70 stations and 70 connections.

> **Note:** Travel times are approximate (about 1–3 minutes between stations) and are meant for demonstrating the algorithms, not for real trip planning.

---

## 🔮 Future Improvements

- Add a transfer penalty (extra minutes when changing lines) inside Dijkstra
- Load real schedules from the TTC's open GTFS data
- Add Line 5 (Eglinton) and Line 6 (Finch West)
- A* search with station coordinates
- A graphical or web interface
- Unit tests with JUnit

---

## 👤 Author

**Anvesh Rachakonda**
Computer Engineering Technology, Humber College

Built as a lab test project for **CENG 318 – Algorithms & Data Structures II in Java**.
