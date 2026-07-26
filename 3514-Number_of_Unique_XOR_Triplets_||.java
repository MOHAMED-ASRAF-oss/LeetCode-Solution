class Solution {
    public int uniqueXorTriplets(int[] nums) {
        int max = 0;
        for (int num : nums) {
            max = Math.max(max, num);
        }

        max <<= 1;

        boolean[] pairXor = new boolean[max];
        for (int a : nums) {
            for (int b : nums) {
                pairXor[a ^ b] = true;
            }
        }

        boolean[] result = new boolean[max];
        for (int xorValue = 0; xorValue < max; xorValue++) {
            if (pairXor[xorValue]) {
                for (int c : nums) {
                    result[xorValue ^ c] = true;
                }
            }
        }

        int count = 0;
        for (boolean value : result) {
            if (value) {
                count++;
            }
        }

        return count;
    }
}
