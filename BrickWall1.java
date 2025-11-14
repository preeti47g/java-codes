import java.util.*;

public class BrickWall1 {

    // Returns minimum number of bricks the vertical line will cross
    public static int leastBricks(List<List<Integer>> wall) {
        Map<Integer, Integer> edgeCount = new HashMap<>();
        int rows = wall.size();

        // Count internal edge positions (exclude the rightmost edge of each row)
        for (List<Integer> row : wall) {
            int prefix = 0;
            // iterate until second-last brick (or simply until index < row.size()-1)
            for (int i = 0; i < row.size() - 1; i++) {
                prefix += row.get(i);
                edgeCount.put(prefix, edgeCount.getOrDefault(prefix, 0) + 1);
            }
        }

        // Find maximum aligned edges at any position
        int maxAligned = 0;
        for (int count : edgeCount.values()) {
            if (count > maxAligned) maxAligned = count;
        }

        // If no internal edge aligns anywhere, we must cross one brick in each row
        return rows - maxAligned;
    }

    // Example usage and sample I/O
    public static void main(String[] args) {
        List<List<Integer>> wall = Arrays.asList(
            Arrays.asList(1, 2, 2, 1),
            Arrays.asList(3, 1, 2),
            Arrays.asList(1, 3, 2),
            Arrays.asList(2, 4),
            Arrays.asList(3, 1, 2),
            Arrays.asList(1, 3, 1, 1)
        );

        int result = leastBricks(wall);
        System.out.println("Minimum bricks crossed: " + result);
    }
}
