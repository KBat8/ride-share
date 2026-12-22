import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

public class Graph {
    private Set<String> zones = new LinkedHashSet<String>();
    private Map<Edge, Integer> graph = new HashMap<Edge, Integer>();

    public void addEdge(String a, String b, int distance) {
        zones.add(a);
        zones.add(b);
        graph.put(new Edge(a, b), distance);
        graph.put(new Edge(b, a), distance);
    }

    public boolean hasEdge(String a, String b) {
        return graph.containsKey(new Edge(a, b));
    }

    public int getDistance(String a, String b) {
        Integer distance = graph.get(new Edge(a, b));
        if (distance == null) {
            throw new IllegalArgumentException("No edge: " + a + " - " + b);
        }
        return distance;
    }

    public boolean hasZone(String zone) {
        return zones.contains(zone);
    }

    public Set<String> getZones() {
        return zones;
    }

    // each undirected edge once, in the order its zones were added
    public List<Edge> getEdges() {
        List<String> zoneList = new ArrayList<String>(zones);
        List<Edge> edges = new ArrayList<Edge>();
        for (int i = 0; i < zoneList.size(); i++) {
            for (int j = i + 1; j < zoneList.size(); j++) {
                if (hasEdge(zoneList.get(i), zoneList.get(j))) {
                    edges.add(new Edge(zoneList.get(i), zoneList.get(j)));
                }
            }
        }
        return edges;
    }

    // the miles of the shortest route from a to b (Dijkstra's algorithm).
    // Throws IllegalArgumentException if a zone does not exist or no route connects them.
    public int shortestDistance(String a, String b) {
        if (!hasZone(a)) {
            throw new IllegalArgumentException("Invalid zone: " + a);
        }
        if (!hasZone(b)) {
            throw new IllegalArgumentException("Invalid zone: " + b);
        }
        Map<String, Integer> best = new HashMap<String, Integer>();  // shortest found so far
        Set<String> done = new HashSet<String>();                    // shortest is final
        PriorityQueue<ZoneMiles> queue = new PriorityQueue<ZoneMiles>();
        best.put(a, 0);
        queue.add(new ZoneMiles(a, 0));
        while (!queue.isEmpty() && !done.contains(b)) {
            ZoneMiles closest = queue.poll();
            String zone = closest.getZone();
            // a zone can be queued more than once; only its first (shortest) entry counts
            if (!done.contains(zone)) {
                done.add(zone);
                for (String next : zones) {
                    if (!done.contains(next) && hasEdge(zone, next)) {
                        int miles = closest.getMiles() + getDistance(zone, next);
                        if (!best.containsKey(next) || miles < best.get(next)) {
                            best.put(next, miles);
                            queue.add(new ZoneMiles(next, miles));
                        }
                    }
                }
            }
        }
        if (!done.contains(b)) {
            throw new IllegalArgumentException("No route from " + a + " to " + b);
        }
        return best.get(b);
    }
}
