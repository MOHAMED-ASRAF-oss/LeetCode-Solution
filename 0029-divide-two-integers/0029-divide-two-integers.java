class Solution {
    public int divide(int dividend, int divisor) {
        // Handle overflow case: -2^31 / -1 = 2^31, which overflows int
        if (dividend == Integer.MIN_VALUE && divisor == -1) {
            return Integer.MAX_VALUE;
        }
        
        // Use long to avoid overflow issues when negating Integer.MIN_VALUE
        long dvd = Math.abs((long) dividend);
        long dvs = Math.abs((long) divisor);
        
        // Determine sign of result
        boolean negative = (dividend < 0) ^ (divisor < 0);
        
        long result = 0;
        
        // Subtract divisor (doubled each time) from dividend
        while (dvd >= dvs) {
            long temp = dvs;
            long multiple = 1;
            // Double temp until it's bigger than dvd, using bit shifts (no multiplication)
            while (dvd >= (temp << 1)) {
                temp <<= 1;
                multiple <<= 1;
            }
            dvd -= temp;
            result += multiple;
        }
        
        result = negative ? -result : result;
        
        // Clamp to 32-bit signed integer range
        if (result > Integer.MAX_VALUE) return Integer.MAX_VALUE;
        if (result < Integer.MIN_VALUE) return Integer.MIN_VALUE;
        
        return (int) result;
    }
}