package ds;

import java.util.*;

public class DeliveryGraph {
    public static class Edge {
        public final String target;
        public final double distanceKm;

        public Edge(String target, double distanceKm) {
            this.target = target;
            this.distanceKm = distanceKm;
        }
    }

    public static class ShortestPathResult {
        public final boolean reachable;
        public final double totalDistance;
        public final List<String> path;

        public ShortestPathResult(boolean reachable, double totalDistance, List<String> path) {
            this.reachable = reachable;
            this.totalDistance = totalDistance;
            this.path = path;
        }
    }

    private Map<String, List<Edge>> adjList;

    public DeliveryGraph() {
        this.adjList = new LinkedHashMap<>();
    }

    public void addLocation(String location) {
        adjList.putIfAbsent(location.trim(), new ArrayList<>());
    }

    public void addRoute(String from, String to, double distanceKm) {
        String u = from.trim();
        String v = to.trim();
        addLocation(u);
        addLocation(v);

        removeEdgeIfExists(u, v);
        removeEdgeIfExists(v, u);

        adjList.get(u).add(new Edge(v, distanceKm));
        adjList.get(v).add(new Edge(u, distanceKm));
    }

    private void removeEdgeIfExists(String source, String target) {
        List<Edge> edges = adjList.get(source);
        if (edges != null) {
            edges.removeIf(e -> e.target.equalsIgnoreCase(target));
        }
    }

    public Set<String> getLocations() {
        return adjList.keySet();
    }

    public List<Edge> getRoutesFrom(String location) {
        return adjList.getOrDefault(location, Collections.emptyList());
    }

    public ShortestPathResult findShortestPath(String start, String end) {
        if (!adjList.containsKey(start) || !adjList.containsKey(end)) {
            return new ShortestPathResult(false, -1, Collections.emptyList());
        }
        if (start.equals(end)) {
            return new ShortestPathResult(true, 0.0, List.of(start));
        }

        Map<String, Double> dist = new HashMap<>();
        Map<String, String> prev = new HashMap<>();
        Set<String> visited = new HashSet<>();

        for (String node : adjList.keySet()) {
            dist.put(node, Double.POSITIVE_INFINITY);
        }
        dist.put(start, 0.0);

        PriorityQueue<String> pq = new PriorityQueue<>(Comparator.comparingDouble(dist::get));
        pq.add(start);

        while (!pq.isEmpty()) {
            String current = pq.poll();
            if (!visited.add(current)) continue;
            if (current.equals(end)) break;

            for (Edge edge : adjList.get(current)) {
                if (visited.contains(edge.target)) continue;
                double newDist = dist.get(current) + edge.distanceKm;
                if (newDist < dist.get(edge.target)) {
                    dist.put(edge.target, newDist);
                    prev.put(edge.target, current);
                    pq.remove(edge.target);
                    pq.add(edge.target);
                }
            }
        }

        if (dist.get(end).isInfinite()) {
            return new ShortestPathResult(false, -1, Collections.emptyList());
        }

        LinkedList<String> path = new LinkedList<>();
        String step = end;
        while (step != null) {
            path.addFirst(step);
            step = prev.get(step);
        }

        return new ShortestPathResult(true, dist.get(end), path);
    }
}