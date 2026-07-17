class Solution {
    public int[] gcdValues(int[] nums, long[] queries) {
        int maxVal = 0;
        for (int num : nums) maxVal = Math.max(maxVal, num);
        
        // Step 1: frequency of each value
        int[] count = new int[maxVal + 1];
        for (int num : nums) count[num]++;
        
        // Step 2: cnt[g] = number of elements divisible by g
        int[] cnt = new int[maxVal + 1];
        for (int g = 1; g <= maxVal; g++) {
            int total = 0;
            for (int multiple = g; multiple <= maxVal; multiple += g) {
                total += count[multiple];
            }
            cnt[g] = total;
        }
        
        // Step 3 & 4: exact[g] = number of pairs with gcd exactly g
        long[] exact = new long[maxVal + 1];
        for (int g = maxVal; g >= 1; g--) {
            long c = cnt[g];
            long pairs = c * (c - 1) / 2; // pairs with gcd that is a multiple of g
            for (int multiple = 2 * g; multiple <= maxVal; multiple += g) {
                pairs -= exact[multiple];
            }
            exact[g] = pairs;
        }
        
        // Step 5: prefix sums over g
        long[] prefix = new long[maxVal + 1];
        for (int g = 1; g <= maxVal; g++) {
            prefix[g] = prefix[g - 1] + exact[g];
        }
        
        // Step 6: binary search for each query
        int[] answer = new int[queries.length];
        for (int i = 0; i < queries.length; i++) {
            long target = queries[i] + 1; // smallest g with prefix[g] >= target
            int lo = 1, hi = maxVal;
            while (lo < hi) {
                int mid = lo + (hi - lo) / 2;
                if (prefix[mid] >= target) {
                    hi = mid;
                } else {
                    lo = mid + 1;
                }
            }
            answer[i] = lo;
        }
        
        return answer;
    }
}