import java.util.*;

public class TwoScouts {
    
    static class Path {
        List<Integer> towns;
        Set<Integer> townSet;
        
        Path(List<Integer> towns) {
            this.towns = new ArrayList<>(towns);
            this.townSet = new HashSet<>(towns);
        }
        
        int size() {
            return towns.size();
        }
        
        boolean contains(int town) {
            return townSet.contains(town);
        }
    }
    
    static class GraphInput {
        int numTowns;
        int numRoads;
        List<List<Integer>> adjacencyList;
        int arinStart;
        int branStart;
        int outpost;
        
        GraphInput(int numTowns, int numRoads, List<List<Integer>> adjacencyList, 
                   int arinStart, int branStart, int outpost) {
            this.numTowns = numTowns;
            this.numRoads = numRoads;
            this.adjacencyList = adjacencyList;
            this.arinStart = arinStart;
            this.branStart = branStart;
            this.outpost = outpost;
        }
    }
    
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        
        // Read input
        GraphInput input = readInput(sc);
        
        // Solve the problem
        String result = solveTwoScouts(input);
        
        // Print output
        System.out.println(result);
        
        sc.close();
    }
    
    static GraphInput readInput(Scanner sc) {
        int n = sc.nextInt();
        int m = sc.nextInt();
        
        List<List<Integer>> graph = buildGraph(n, m, sc);
        
        int arin = sc.nextInt();
        int bran = sc.nextInt();
        int outpost = sc.nextInt();
        
        return new GraphInput(n, m, graph, arin, bran, outpost);
    }
    
    static List<List<Integer>> buildGraph(int n, int m, Scanner sc) {
        List<List<Integer>> graph = initializeGraph(n);
        
        for (int i = 0; i < m; i++) {
            int a = sc.nextInt();
            int b = sc.nextInt();
            addEdge(graph, a, b);
        }
        
        return graph;
    }
    
    static List<List<Integer>> initializeGraph(int n) {
        List<List<Integer>> graph = new ArrayList<>();
        for (int i = 0; i <= n; i++) {
            graph.add(new ArrayList<>());
        }
        return graph;
    }
    
    static void addEdge(List<List<Integer>> graph, int a, int b) {
        graph.get(a).add(b);
        graph.get(b).add(a);
    }
    
    static String solveTwoScouts(GraphInput input) {
        // Find all paths for both scouts
        List<Path> arinPaths = findAllPaths(input.adjacencyList, input.arinStart, 
                                            input.outpost, input.numTowns);
        List<Path> branPaths = findAllPaths(input.adjacencyList, input.branStart, 
                                            input.outpost, input.numTowns);
        
        // Check if paths exist
        if (noPathsExist(arinPaths, branPaths)) {
            return "Impossible";
        }
        
        // Find minimum total towns
        int minTowns = findMinimumTotalTowns(arinPaths, branPaths, input.outpost);
        
        return minTowns == Integer.MAX_VALUE ? "Impossible" : String.valueOf(minTowns);
    }
    
    static boolean noPathsExist(List<Path> arinPaths, List<Path> branPaths) {
        return arinPaths.isEmpty() || branPaths.isEmpty();
    }
    
    static int findMinimumTotalTowns(List<Path> arinPaths, List<Path> branPaths, int outpost) {
        int minTowns = Integer.MAX_VALUE;
        
        for (Path arinPath : arinPaths) {
            for (Path branPath : branPaths) {
                if (arePathsValid(arinPath, branPath, outpost)) {
                    int totalTowns = calculateTotalUniqueTowns(arinPath, branPath);
                    minTowns = Math.min(minTowns, totalTowns);
                }
            }
        }
        
        return minTowns;
    }
    
    static boolean arePathsValid(Path path1, Path path2, int outpost) {
        return arePathsDisjoint(path1, path2, outpost);
    }
    
    static boolean arePathsDisjoint(Path path1, Path path2, int outpost) {
        for (int town : path1.towns) {
            if (town != outpost && path2.contains(town)) {
                return false;
            }
        }
        return true;
    }
    
    static int calculateTotalUniqueTowns(Path path1, Path path2) {
        Set<Integer> allTowns = new HashSet<>();
        allTowns.addAll(path1.townSet);
        allTowns.addAll(path2.townSet);
        return allTowns.size();
    }
    
    static List<Path> findAllPaths(List<List<Integer>> graph, int start, int end, int maxNodes) {
        List<Path> allPaths = new ArrayList<>();
        Queue<List<Integer>> queue = initializePathQueue(start);
        
        while (!queue.isEmpty()) {
            List<Integer> currentPath = queue.poll();
            
            if (isDestinationReached(currentPath, end)) {
                allPaths.add(new Path(currentPath));
                continue;
            }
            
            if (isPathTooLong(currentPath, maxNodes)) {
                continue;
            }
            
            exploreNeighbors(graph, currentPath, queue);
        }
        
        return allPaths;
    }
    
    static Queue<List<Integer>> initializePathQueue(int start) {
        Queue<List<Integer>> queue = new LinkedList<>();
        List<Integer> initialPath = new ArrayList<>();
        initialPath.add(start);
        queue.offer(initialPath);
        return queue;
    }
    
    static boolean isDestinationReached(List<Integer> path, int destination) {
        return path.get(path.size() - 1) == destination;
    }
    
    static boolean isPathTooLong(List<Integer> path, int maxLength) {
        return path.size() > maxLength;
    }
    
    static void exploreNeighbors(List<List<Integer>> graph, List<Integer> currentPath, 
                                 Queue<List<Integer>> queue) {
        int currentNode = getCurrentNode(currentPath);
        
        for (int neighbor : graph.get(currentNode)) {
            if (isNodeUnvisited(currentPath, neighbor)) {
                List<Integer> newPath = extendPath(currentPath, neighbor);
                queue.offer(newPath);
            }
        }
    }
    
    static int getCurrentNode(List<Integer> path) {
        return path.get(path.size() - 1);
    }
    
    static boolean isNodeUnvisited(List<Integer> path, int node) {
        return !path.contains(node);
    }
    
    static List<Integer> extendPath(List<Integer> path, int newNode) {
        List<Integer> newPath = new ArrayList<>(path);
        newPath.add(newNode);
        return newPath;
    }
}