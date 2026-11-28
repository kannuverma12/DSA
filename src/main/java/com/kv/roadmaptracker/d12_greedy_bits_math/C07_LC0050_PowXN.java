package com.kv.roadmaptracker.d12_greedy_bits_math;

// ROADMAP: Day 12 · Greedy, bits, math, matrix · Core 7 of 10

/**
 * =====================================================================================
 * Q036 | LeetCode 50 - Pow(x, n)   [Medium]
 * Topics: Math, Recursion (Binary Exponentiation)
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 50 - Pow(x, n))
 *   https://leetcode.com/problems/powx-n/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Implement pow(x, n), which calculates x raised to the power n (i.e., x^n).
 *
 *   Example 1:
 *
 *   Input: x = 2.00000, n = 10
 *   Output: 1024.00000
 *
 *   Example 2:
 *
 *   Input: x = 2.10000, n = 3
 *   Output: 9.26100
 *
 *   Example 3:
 *
 *   Input: x = 2.00000, n = -2
 *   Output: 0.25000
 *   Explanation: 2-2 = 1/22 = 1/4 = 0.25
 *
 *   Constraints:
 *
 *   - -100.0 < x < 100.0
 *   - -2^31 <= n <= 2^31-1
 *   - n is an integer.
 *   - Either x is not zero or n > 0.
 *   - -10^4 <= x^n <= 10^4
 *
 * PROBLEM
 *   Compute x raised to the integer power n.   2^10 = 1024   2^-2 = 0.25   2.1^3 = 9.261
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "EXPONENTIATION BY SQUARING"
 *   x^n = (x^(n/2))^2            if n even
 *   x^n = x * (x^(n/2))^2        if n odd
 *   Halving the exponent each step => O(log n) multiplications instead of O(n).
 *   Iterative view: write n in binary; multiply the result by x^(2^k) for every set bit.
 *
 * STEP 2: EDGE CASES
 *   - n == 0 -> 1 (also 0^0 -> 1 here) ; n negative -> compute 1 / x^|n|
 *   - n == Integer.MIN_VALUE: -n overflows int! Convert to long FIRST.
 *   - x == 0, x == 1, x == -1 with huge n ; negative x with odd/even n
 *   - result under/overflow to 0 / Infinity is acceptable
 */
public class C07_LC0050_PowXN {

    // APPROACH 1: Naive loop - multiply n times.
    // Time O(|n|)   Space O(1)  -> TLE for n = 2^31 - 1.
    static double naive(double x, int n) {
        long e = Math.abs((long) n);
        double r = 1;
        for (long i = 0; i < e; i++) r *= x;
        return n < 0 ? 1 / r : r;
    }

    // APPROACH 2: Recursive fast power (divide and conquer).
    // Time O(log n)   Space O(log n) call stack
    static double recursive(double x, int n) {
        long e = n;
        return e < 0 ? 1 / fast(x, -e) : fast(x, e);
    }

    private static double fast(double x, long n) {
        if (n == 0) return 1;
        double half = fast(x, n / 2);
        return n % 2 == 0 ? half * half : half * half * x;
    }

    // APPROACH 3 (OPTIMAL): Iterative binary exponentiation (bit by bit).
    // Time O(log n)   Space O(1)
    static double iterative(double x, int n) {
        long e = n;
        if (e < 0) { x = 1 / x; e = -e; }                      // long avoids the MIN_VALUE overflow
        double result = 1, base = x;
        while (e > 0) {
            if ((e & 1) == 1) result *= base;                  // this bit of the exponent is set
            base *= base;                                      // x^(2^k) -> x^(2^(k+1))
            e >>= 1;
        }
        return result;
    }

    /*
     * TIPS & TRICKS
     *  - "Compute a^n quickly" - binary exponentiation; it works for ANY associative operation:
     *    matrix power (Fibonacci in O(log n)), modular power (1922 Count Good Numbers), 372,
     *    polynomial / permutation power.
     *  - For modular pow multiply then `% MOD` using long to avoid overflow.
     *  - Negative exponent: invert the base once (x = 1/x) and negate n as a long.
     *  - Related: 69 Sqrt(x) (binary search), 372 Super Pow, 1922, 29 Divide Two Integers.
     */

    public static void main(String[] args) {
        double[] x = {2.0, 2.1, 2.0, 0.0, 1.0, -1.0, -2.0, -2.0, 2.0, 1.00001, 5.0};
        int[] n = {10, 3, -2, 5, Integer.MAX_VALUE, Integer.MAX_VALUE, 3, 4, 0, 1000, 1};
        for (int i = 0; i < x.length; i++) {
            double e = Math.pow(x[i], n[i]);
            if (n[i] < 100000) ck("naive", e, naive(x[i], n[i]));
            ck("recursive", e, recursive(x[i], n[i]));
            ck("iterative", e, iterative(x[i], n[i]));
        }
        ck("MIN_VALUE", 1.0, iterative(1.0, Integer.MIN_VALUE));
        ck("MIN_VALUE", 0.0, recursive(2.0, Integer.MIN_VALUE));
        System.out.println("LC 50: all approaches passed");
    }

    private static void ck(String nm, double e, double g) {
        if (Math.abs(e - g) > 1e-9 * Math.max(1, Math.abs(e))) throw new AssertionError(nm + " expected " + e + " got " + g);
    }
}
