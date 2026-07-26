class Solution {
    public int maxActiveSectionsAfterTrade(String s) {
        int n = s.length();

        // Count the number of active sections ('1')
        int originalOnes = 0;
        for (char c : s.toCharArray()) {
            if (c == '1') {
                originalOnes++;
            }
        }

        // Augment the string with '1' at both ends
        String t = "1" + s + "1";
        int answer = originalOnes;

        // Try every block of 1's that is surrounded by 0's
        for (int i = 1; i < t.length() - 1; ) {
            if (t.charAt(i) != '1') {
                i++;
                continue;
            }

            int j = i;
            while (j < t.length() && t.charAt(j) == '1') {
                j++;
            }

            // Check whether this block of 1's is surrounded by 0's
            if (i > 0 && j < t.length()
                    && t.charAt(i - 1) == '0'
                    && t.charAt(j) == '0') {

                // Find the zero block containing this 1-block
                int left = i - 1;
                while (left > 0 && t.charAt(left - 1) == '0') {
                    left--;
                }

                int right = j;
                while (right < t.length() - 1 && t.charAt(right + 1) == '0') {
                    right++;
                }

                // Total zeros that become active
                int gained = right - left + 1;

                answer = Math.max(answer,
                        originalOnes - (j - i) + gained);
            }

            i = j;
        }

        return answer;
    }
}
