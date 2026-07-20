class Solution {
    public List<List<Integer>> shiftGrid(int[][] grid, int k) {
        int m = grid.length;
        int n = grid[0].length;
        int total = m * n;
        k %= total; // no need to shift more than one full cycle
        
        int[][] result = new int[m][n];
        
        for (int r = 0; r < m; r++) {
            for (int c = 0; c < n; c++) {
                int oldIndex = r * n + c;
                int newIndex = (oldIndex + k) % total;
                int newRow = newIndex / n;
                int newCol = newIndex % n;
                result[newRow][newCol] = grid[r][c];
            }
        }
        
        // convert to List<List<Integer>>
        List<List<Integer>> ans = new ArrayList<>();
        for (int[] row : result) {
            List<Integer> rowList = new ArrayList<>();
            for (int val : row) {
                rowList.add(val);
            }
            ans.add(rowList);
        }
        
        return ans;
    }
}