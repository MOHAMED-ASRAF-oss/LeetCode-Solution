import java.util.Arrays;

class Solution {
    public int[] gcdValues(int[] nums, long[] queries) {

        int mx = 0;
        for (int num : nums) {
            mx = Math.max(mx, num);
        }

        int[] cnt = new int[mx + 1];
        for (int num : nums) {
            cnt[num]++;
        }

        long[] cntG = new long[mx + 1];

        for (int i = mx; i >= 1; i--) {
            long total = 0;

            for (int j = i; j <= mx; j += i) {
                total += cnt[j];
                cntG[i] -= cntG[j];
            }

            cntG[i] += total * (total - 1) / 2;
        }

        long[] prefix = new long[mx + 1];
        for (int i = 1; i <= mx; i++) {
            prefix[i] = prefix[i - 1] + cntG[i];
        }

        int[] answer = new int[queries.length];

        for (int i = 0; i < queries.length; i++) {

            long q = queries[i];

            int left = 1;
            int right = mx;

            while (left < right) {
                int mid = left + (right - left) / 2;

                if (prefix[mid] > q) {
                    right = mid;
                } else {
                    left = mid + 1;
                }
            }

            answer[i] = left;
        }

        return answer;
    }
}
