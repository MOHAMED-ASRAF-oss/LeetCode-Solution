class Solution {
    public long maximumTotalCost(int[] nums) {
        long dp0 = nums[0];             // first element must start a subarray with +
        long dp1 = Long.MIN_VALUE / 2;  // invalid: can't start with -
        
        for (int i = 1; i < nums.length; i++) {
            long newDp0 = Math.max(dp0, dp1) + nums[i];
            long newDp1 = dp0 - nums[i];
            dp0 = newDp0;
            dp1 = newDp1;
        }
        
        return Math.max(dp0, dp1);
    }
}