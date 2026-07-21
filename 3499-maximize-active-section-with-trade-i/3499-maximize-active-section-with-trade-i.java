class Solution {
    public int maxActiveSectionsAfterTrade(String s) {
        String t = "1" + s + "1";   // augment both ends with '1'
        int n = t.length();

        // Run-length encode t
        List<int[]> runs = new ArrayList<>(); // {char('0'/'1' as int), length}
        int i = 0;
        while (i < n) {
            int j = i;
            while (j < n && t.charAt(j) == t.charAt(i)) j++;
            runs.add(new int[]{t.charAt(i) - '0', j - i});
            i = j;
        }

        int totalOnes = 0;
        for (char c : s.toCharArray()) if (c == '1') totalOnes++;

        int maxGain = 0;
        // interior runs only (skip first and last, which are the augmented '1' runs)
        for (int k = 1; k < runs.size() - 1; k++) {
            if (runs.get(k)[0] == 1) {
                int gain = runs.get(k - 1)[1] + runs.get(k + 1)[1];
                maxGain = Math.max(maxGain, gain);
            }
        }

        return totalOnes + maxGain;
    }
}