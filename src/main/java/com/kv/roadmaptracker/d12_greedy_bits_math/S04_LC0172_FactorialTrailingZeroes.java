package com.kv.roadmaptracker.d12_greedy_bits_math;

// ROADMAP: Day 12 · Greedy, bits, math, matrix · Stretch 4 of 12

import java.math.BigInteger;

/**
 * =====================================================================================
 * Q090 | LeetCode 172 - Factorial Trailing Zeroes   [Medium]
 * Topics: Math
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 172 - Factorial Trailing Zeroes)
 *   https://leetcode.com/problems/factorial-trailing-zeroes/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an integer n, return the number of trailing zeroes in n!.
 *
 *   Note that n! = n * (n - 1) * (n - 2) * ... * 3 * 2 * 1.
 *
 *   Example 1:
 *
 *   Input: n = 3
 *   Output: 0
 *   Explanation: 3! = 6, no trailing zero.
 *
 *   Example 2:
 *
 *   Input: n = 5
 *   Output: 1
 *   Explanation: 5! = 120, one trailing zero.
 *
 *   Example 3:
 *
 *   Input: n = 0
 *   Output: 0
 *
 *   Constraints:
 *
 *   - 0 <= n <= 10^4
 *
 *   Follow up: Could you write a solution that works in logarithmic time complexity?
 *
 * PROBLEM
 *   Number of trailing zeros in n!.   3! = 6 -> 0     5! = 120 -> 1     25! -> 6     100! -> 24
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   A trailing zero = a factor of 10 = 2 x 5. In n! there are always MORE factors of 2 than of 5, so the
 *   number of zeros = the exponent of 5 in n! (Legendre's formula):
 *        zeros(n) = floor(n/5) + floor(n/25) + floor(n/125) + ...
 *   Why: multiples of 5 contribute one 5, multiples of 25 a second 5, multiples of 125 a third, ...
 *
 * STEP 2: EDGE CASES
 *   - n = 0 and n = 1 -> 0 ; n < 5 -> 0
 *   - n = 10^9 (no factorial can be computed) ; the loop variable `5^k` can overflow int -> use long,
 *     or divide n repeatedly instead of multiplying the divisor
 */
public class S04_LC0172_FactorialTrailingZeroes {

    // APPROACH 1: Compute n! with BigInteger and count zeros of its decimal string.
    // Time O(n * M(digits))   Space O(n log n) bits  -> only for n up to a few thousand.
    static int bigFactorial(int n) {
        BigInteger f = BigInteger.ONE;
        for (int i = 2; i <= n; i++) f = f.multiply(BigInteger.valueOf(i));
        String s = f.toString();
        int z = 0;
        for (int i = s.length() - 1; i >= 0 && s.charAt(i) == '0'; i--) z++;
        return z;
    }

    // APPROACH 2: Count the factors of 5 of every number 1..n.
    // Time O(n log n)   Space O(1)
    static int countFivesPerNumber(int n) {
        int zeros = 0;
        for (int i = 5; i <= n; i += 5)
            for (int x = i; x % 5 == 0; x /= 5) zeros++;
        return zeros;
    }

    // APPROACH 3 (OPTIMAL): Legendre's formula with repeated division.
    // Time O(log5 n)   Space O(1)
    static int legendre(int n) {
        int zeros = 0;
        while (n > 0) {
            n /= 5;                                  // n / 5^k computed incrementally - no overflow
            zeros += n;
        }
        return zeros;
    }

    // APPROACH 4: Recursion form of the same identity: zeros(n) = n/5 + zeros(n/5).
    // Time O(log5 n)   Space O(log5 n)
    static int recursive(int n) { return n == 0 ? 0 : n / 5 + recursive(n / 5); }

    /*
     * TIPS & TRICKS
     *  - Trailing zeros of n! => count factors of 5 (2s are plentiful). In base b, use the prime
     *    factorisation of b and take the minimum ratio.
     *  - Legendre: exponent of prime p in n! = sum floor(n / p^k).
     *  - Divide n repeatedly (n /= 5) instead of growing the divisor (5^k overflows).
     *  - Related: 793 Preimage Size of Factorial Zeroes Function (binary search on this monotone function),
     *    1220, 204 Count Primes, 29, 50, 2000-series number theory.
     */

    public static void main(String[] args) {
        int[] n = {0, 1, 3, 4, 5, 10, 24, 25, 30, 100, 125, 1000, 1808548329, 1000000000};
        int[] e = {0, 0, 0, 0, 1, 2, 4, 6, 7, 24, 31, 249, 452137076, 249999998};
        for (int i = 0; i < n.length; i++) {
            if (n[i] <= 2000) ck("bigFactorial", e[i], bigFactorial(n[i]));
            if (n[i] <= 100000) ck("countFives", e[i], countFivesPerNumber(n[i]));
            ck("legendre", e[i], legendre(n[i]));
            ck("recursive", e[i], recursive(n[i]));
        }
        System.out.println("LC 172: all approaches passed");
    }

    private static void ck(String nm, int e, int g) { if (e != g) throw new AssertionError(nm + " expected " + e + " got " + g); }
}
