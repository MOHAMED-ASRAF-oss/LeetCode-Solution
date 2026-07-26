class Solution {
    public long maximumTotalCost(int[] nums) {
        long f = Long.MIN_VALUE / 2;
        long g = 0;

        for (int x : nums) {
            long newF = Math.max(f, g) + x;
            long newG = f - x;

            f = newF;
            g = newG;
        }

        return Math.max(f, g);
    }
}
