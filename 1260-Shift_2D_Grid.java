import java.util.*;

class Solution {
    public List<List<Integer>> shiftGrid(int[][] grid, int k) {

        int m = grid.length;
        int n = grid[0].length;
        int total = m * n;

        List<List<Integer>> answer = new ArrayList<>();

        // Initialize the answer grid.
        for (int i = 0; i < m; i++) {
            List<Integer> row = new ArrayList<>();
            for (int j = 0; j < n; j++) {
                row.add(0);
            }
            answer.add(row);
        }

        // Place each element in its new position.
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {

                int currentIndex = i * n + j;
                int newIndex = (currentIndex + k) % total;

                int newRow = newIndex / n;
                int newCol = newIndex % n;

                answer.get(newRow).set(newCol, grid[i][j]);
            }
        }

        return answer;
    }
}
