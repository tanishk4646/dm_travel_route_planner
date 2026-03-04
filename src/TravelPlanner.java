
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
// Enum for Transport Types
enum TransportType {
    BUS, TRAIN, PLANE;

    public static TransportType fromString(String type) {
        switch (type.toUpperCase()) {
            case "BUS":
                return BUS;
            case "TRAIN":
                return TRAIN;
            case "PLANE":
                return PLANE;
            default:
                System.err.println("Unknown transport type: " + type);
                throw new IllegalArgumentException("Unknown transport type: " + type);
        }
    }
}

// City Class
class City {
    private String name;

    public City(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof City)) return false;
        City city = (City) obj;
        return name.equals(city.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}

// Transport Class
class Transport {
    private City origin;
    private City destination;
    private TransportType type;
    private double price;
    private double duration;
    private double distance;

    public Transport(City origin, City destination, TransportType type, double price, double duration, double distance) {
        this.origin = origin;
        this.destination = destination;
        this.type = type;
        this.price = price;
        this.duration = duration;
        this.distance = distance;
    }

    public double getDistance() {
        return distance;
    }

    public City getOrigin() {
        return origin;
    }

    public City getDestination() {
        return destination;
    }

    public TransportType getType() {
        return type;
    }

    public double getPrice() {
        return price;
    }

    public double getDuration() {
        return duration;
    }
}

// TravelGraph Class
class TravelGraph {
    private Map<City, List<Transport>> adjacencyList;

    public void addCity(City city) {
        adjacencyList.putIfAbsent(city, new ArrayList<>());
    }
    
    public TravelGraph() {
        adjacencyList = new HashMap<>();
    }

    public void addTransport(Transport transport) {
        adjacencyList.putIfAbsent(transport.getOrigin(), new ArrayList<>());
        adjacencyList.get(transport.getOrigin()).add(transport);
    }

    public List<Transport> getEdges(City city) {
        return adjacencyList.getOrDefault(city, Collections.emptyList());
    }

    public Set<City> getCities() {
        return adjacencyList.keySet();
    }

    public City getVertex(String name) {
        for (City city : getCities()) {
            if (city.getName().equalsIgnoreCase(name)) {
                return city;
            }
        }
        return null;
    }
}

// BFS Algorithm
class BFS {
    private TravelGraph graph;

    public BFS(TravelGraph graph) {
        this.graph = graph;
    }

    public List<City> getPath(City origin, City destination) {
        List<City> path = new ArrayList<>();
        Queue<City> queue = new LinkedList<>();
        Set<City> visited = new HashSet<>();
        Map<City, City> parentMap = new HashMap<>();

        queue.add(origin);
        visited.add(origin);

        while (!queue.isEmpty()) {
            City current = queue.poll();
            if (current.equals(destination)) {
                City step = destination;
                while (step != null) {
                    path.add(0, step);
                    step = parentMap.get(step);
                }
                return path;
            }
            for (Transport transport : graph.getEdges(current)) {
                City neighbor = transport.getDestination();
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    parentMap.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }
        return path;
    }
}

// Dijkstra's Algorithm
class Dijkstra {
    private TravelGraph graph;

    public Dijkstra(TravelGraph graph) {
        this.graph = graph;
    }

    public List<City> getShortestPath(City origin, City destination) {
        Map<City, Double> distances = new HashMap<>();
        Map<City, City> previous = new HashMap<>();
        PriorityQueue<City> queue = new PriorityQueue<>(Comparator.comparing(distances::get));
        List<City> path = new ArrayList<>();

        for (City city : graph.getCities()) {
            distances.put(city, Double.MAX_VALUE);
        }
        distances.put(origin, 0.0);
        queue.add(origin);

        while (!queue.isEmpty()) {
            City current = queue.poll();

            if (current.equals(destination)) {
                for (City step = destination; step != null; step = previous.get(step)) {
                    path.add(0, step);
                }
                return path;
            }

            for (Transport transport : graph.getEdges(current)) {
                City neighbor = transport.getDestination();
                double newDist = distances.get(current) + transport.getDistance();

                if (newDist < distances.get(neighbor)) {
                    distances.put(neighbor, newDist);
                    previous.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }
        return path;
    }
}

// TravelController Class
// TravelController Class
class TravelController {
    private TravelGraph graph;

    public TravelController() {
        graph = new TravelGraph();
    }

    public void load(String cityFile, String transportFile) {
        TravelCSVParser parser = new TravelCSVParser();
        try {
            parser.parseCities(cityFile, graph);
            parser.parseTransport(transportFile, graph);
            System.out.println("Successfully loaded cities and transportation files.");
        } catch (IOException e) {
            System.err.println("Error loading files: " + e.getMessage());
        }
    }

    public List<City> fast(String origin, String destination) {
        City start = graph.getVertex(origin);
        City end = graph.getVertex(destination);
        if (start == null || end == null) {
            System.out.println("Error: Origin or destination city not found.");
            return Collections.emptyList();
        }
        List<City> path = new Dijkstra(graph).getShortestPath(start, end);
        displayRoute(path, start, end);
        return path;
    }

   public List<City> direct(String origin, String destination) {
        City start = graph.getVertex(origin);
        City end = graph.getVertex(destination);
        if (start == null || end == null) {
            System.out.println("Error: Origin or destination city not found.");
            return Collections.emptyList();
        }

        List<City> path = new BFS(graph).getPath(start, end);
        if (path.isEmpty()) {
            System.out.println("Direct path is not available between " + origin + " and " + destination + ".");
            
            // Prompt user for alternative path
            System.out.print("Do you want an alternative path? (yes/no): ");
            Scanner scanner = new Scanner(System.in);
            String userResponse = scanner.nextLine().trim();

            if (userResponse.equalsIgnoreCase("yes")) {
                path = new Dijkstra(graph).getShortestPath(start, end);
                displayRoute(path, start, end);
            } else {
                System.out.println("Okay, no alternative path will be provided.");
            }
        } else {
            displayRoute(path, start, end);
        }

        return path;
    }

    private void displayRoute(List<City> path, City start, City end) {
        if (path.isEmpty()) {
            System.out.println("No route found.");
            return;
        }
    
        System.out.println("================================================================================");
        System.out.println("Origin: " + start.getName());
        System.out.println("Destination: " + end.getName());
        System.out.println("--------------------------------------------------------------------------------");
    
        double totalCost = 0.0; // Initialize total cost
        double totalDuration = 0.0; // Initialize total duration
        double totalDistance = 0.0; // Initialize total distance
    
        for (int i = 0; i < path.size() - 1; i++) {
            City currentCity = path.get(i);
            City nextCity = path.get(i + 1);
            for (Transport transport : graph.getEdges(currentCity)) {
                if (transport.getDestination().equals(nextCity)) {
                    // Use Unicode for the Rupee symbol
                    System.out.printf(" -- %s -> %s, Type: %s, Cost: ₹%.2f, Duration: %.1f hours, Distance: %.1f Km\n",
                            currentCity.getName(),
                            nextCity.getName(),
                            transport.getType(),
                            transport.getPrice(),
                            transport.getDuration(),
                            transport.getDistance()
                    );
    
                    // Accumulate totals
                    totalCost += transport.getPrice();
                    totalDuration += transport.getDuration();
                    totalDistance += transport.getDistance();
                }
            }
        }
    
        // Print totals with Unicode for the Rupee symbol
        
        System.out.println("================================================================================");
    }
}
    
// CSV Parser Class
class TravelCSVParser {
    // Method to parse cities from the CSV file
    public void parseCities(String cityFile, TravelGraph graph) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(cityFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                String cityName = line.trim();
                graph.addCity(new City(cityName)); // Correctly add the city now.
            }
        }
    }

    // Method to parse transport data from the CSV file
    public void parseTransport(String transportFile, TravelGraph graph) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(transportFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                String originCityName = data[0].trim();
                String destinationCityName = data[1].trim();
                TransportType type = TransportType.fromString(data[2].trim()); // Assuming the type is in the third column
                double price = Double.parseDouble(data[3].trim());
                double time = Double.parseDouble(data[4].trim());
                double distance = Double.parseDouble(data[5].trim()); // Assuming distance is in the sixth column
    
                City originCity = graph.getVertex(originCityName);
                City destinationCity = graph.getVertex(destinationCityName);
    
                if (originCity != null && destinationCity != null) {
                    Transport transport = new Transport(originCity, destinationCity, type, price, time, distance);
                    graph.addTransport(transport); // Add transport connection to the graph.
                }
            }
        }
    }
    
}
// REPL Class
class REPL {
    private TravelController controller;
    private boolean running; // Add this flag to control the loop.

    public REPL() {
        controller = new TravelController();
        running = true; // Set it to true initially.
    }

    public void start() {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Welcome to the Travel Planner REPL!");
        System.out.println("Commands: load <cityFile> <transportFile>, fast <origin> <destination>,  direct <origin> <destination>, exit");

        while (running) { // Use the flag in the loop condition.
            System.out.print("Enter command: ");
            if (!scanner.hasNextLine()) {
                break; // If no more lines, break the loop.
            }

            String command = scanner.nextLine().trim();
            String[] parts = command.split("\\s+");

            if (parts.length == 0) {
                continue;
            }

            switch (parts[0].toLowerCase()) {
                case "load":
                    if (parts.length != 3) {
                        System.out.println("Usage: load <cityFile> <transportFile>");
                    } else {
                        controller.load(parts[1], parts[2]);
                    }
                    break;
                case "fast":
                    if (parts.length != 3) {
                        System.out.println("Usage: fast <origin> <destination>");
                    } else {
                        controller.fast(parts[1], parts[2]);
                    }
                    break;
            
                case "direct":
                    if (parts.length != 3) {
                        System.out.println("Usage: direct <origin> <destination>");
                    } else {
                        controller.direct(parts[1], parts[2]);
                    }
                    break;
                case "exit":
                    System.out.println("Exiting the REPL. Goodbye!");
                    running = false; // Stop the loop when exit is typed.
                    break;
                default:
                    System.out.println("Unknown command: " + parts[0]);
            }
        }
        scanner.close(); // Close the scanner only after the loop exits.
    }
}

// Main Class
public class TravelPlanner {
    public static void main(String[] args) {
        REPL repl = new REPL();
        repl.start();
    }
}
