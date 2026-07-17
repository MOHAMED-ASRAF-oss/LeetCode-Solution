class Solution {
    public boolean isPalindrome(int x) {
        // Negative numbers and non-zero numbers ending in 0 aren't palindromes
        if (x < 0 || (x % 10 == 0 && x != 0)) {
            return false;
        }
        
        int reverted = 0;
        while (x > reverted) {
            reverted = reverted * 10 + x % 10;
            x /= 10;
        }
        
        // Even digit count: x == reverted
        // Odd digit count: middle digit ignored, so x == reverted / 10
        return x == reverted || x == reverted / 10;
    }
}