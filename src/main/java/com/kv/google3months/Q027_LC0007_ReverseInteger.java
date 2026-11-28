package com.kv.google3months;

/**
 * =====================================================================================
 * Q027 | LeetCode 7 - Reverse Integer   [Medium]
 * Topics: Math
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 7 - Reverse Integer)
 *   https://leetcode.com/problems/reverse-integer/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a signed 32-bit integer x, return x with its digits reversed. If reversing x causes the value to go outside the
 *   signed 32-bit integer range [-2^31, 2^31 - 1], then return 0.
 *
 *   Assume the environment does not allow you to store 64-bit integers (signed or unsigned).
 *
 *   Example 1:
 *
 *   Input: x = 123
 *   Output: 321
 *
 *   Example 2:
 *
 *   Input: x = -123
 *   Output: -321
 *
 *   Example 3:
 *
 *   Input: x = 120
 *   Output: 21
 *
 *   Constraints:
 *
 *   - -2^31 <= x <= 2^31 - 1
 *
 * PROBLEM
 *   Reverse the digits of a signed 32-bit integer. If the result leaves [-2^31, 2^31-1] return 0.
 *   You may NOT use a 64-bit integer type (the intended constraint).   123 -> 321   -120 -> -21
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   Digit extraction: pop = x % 10; x /= 10; then push: rev = rev * 10 + pop.
 *   The whole problem is the OVERFLOW GUARD before the push: rev * 10 + pop must fit in int.
 *   Java's % keeps the sign of x, so negatives work without special handling.
 *
 * STEP 2: EDGE CASES
 *   - trailing zeros (120 -> 21), zero itself
 *   - negative numbers
 *   - Integer.MIN_VALUE (cannot negate it!) and values whose reverse overflows (1534236469 -> 0)
 *   - the guard thresholds: MAX = 2147483647 -> MAX/10 = 214748364, last digit 7;
 *                           MIN = -2147483648 -> last digit -8
 */
public class Q027_LC0007_ReverseInteger {

    // APPROACH 1: Use a long accumulator and range-check at the end.
    // (Easy; works but uses 64-bit, which the original problem forbids.)
    // Time O(log10 x)   Space O(1)
    static int withLong(int x) {
        long rev = 0;
        while (x != 0) {
            rev = rev * 10 + x % 10;
            x /= 10;
        }
        return (rev > Integer.MAX_VALUE || rev < Integer.MIN_VALUE) ? 0 : (int) rev;
    }

    // APPROACH 2 (OPTIMAL / the "intended" one): pop & push with a pre-overflow check.
    // Before rev*10 + pop: if rev > MAX/10 (or == MAX/10 and pop > 7) -> would overflow.
    // Symmetric for the negative side (pop < -8).
    // Time O(log10 x)   Space O(1)
    static int overflowCheck(int x) {
        int rev = 0;
        while (x != 0) {
            int pop = x % 10;
            x /= 10;
            if (rev > Integer.MAX_VALUE / 10 || (rev == Integer.MAX_VALUE / 10 && pop > 7)) return 0;
            if (rev < Integer.MIN_VALUE / 10 || (rev == Integer.MIN_VALUE / 10 && pop < -8)) return 0;
            rev = rev * 10 + pop;
        }
        return rev;
    }

    // APPROACH 3: String reversal (shows the idea; parsing failure == overflow).
    // Time O(d)   Space O(d)
    static int viaString(int x) {
        String s = Integer.toString(x);
        boolean neg = s.charAt(0) == '-';
        String digits = new StringBuilder(neg ? s.substring(1) : s).reverse().toString();
        try {
            return Integer.parseInt(neg ? "-" + digits : digits);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /*
     * TIPS & TRICKS
     *  - Digit problems: `while (x != 0) { d = x % 10; x /= 10; ... }` works for negatives in Java.
     *  - Overflow guard recipe: compare BEFORE multiplying by 10 against MAX/10, then check the digit.
     *  - Never write `-x` on an int that might be MIN_VALUE.
     *  - Related: 9 Palindrome Number (reverse half), 8 atoi (same guard), 29 Divide Two Integers,
     *    50 Pow(x,n), 66 Plus One, 1922.
     */

    public static void main(String[] args) {
        int[] in = {123, -123, 120, 0, 1534236469, -2147483648, 2147483647, 1463847412, -1563847412, 7, -10};
        int[] e  = {321, -321, 21, 0, 0, 0, 0, 2147483641, 0, 7, -1};
        for (int i = 0; i < in.length; i++) {
            ck("withLong", in[i], e[i], withLong(in[i]));
            ck("overflowCheck", in[i], e[i], overflowCheck(in[i]));
            ck("viaString", in[i], e[i], viaString(in[i]));
        }
        System.out.println("LC 7: all approaches passed");
    }

    private static void ck(String n, int in, int e, int g) { if (e != g) throw new AssertionError(n + "(" + in + ") expected " + e + " got " + g); }
}
