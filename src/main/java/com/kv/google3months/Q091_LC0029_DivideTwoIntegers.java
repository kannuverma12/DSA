package com.kv.google3months;

import java.util.Random;

/**
 * =====================================================================================
 * Q091 | LeetCode 29 - Divide Two Integers   [Medium]
 * Topics: Math, Bit Manipulation
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 29 - Divide Two Integers)
 *   https://leetcode.com/problems/divide-two-integers/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given two integers dividend and divisor, divide two integers without using multiplication, division, and mod operator.
 *
 *   The integer division should truncate toward zero, which means losing its fractional part. For example, 8.345 would be
 *   truncated to 8, and -2.7335 would be truncated to -2.
 *
 *   Return the quotient after dividing dividend by divisor.
 *
 *   Note: Assume we are dealing with an environment that could only store integers within the 32-bit signed integer range:
 *   [−2^31, 2^31 − 1]. For this problem, if the quotient is strictly greater than 2^31 - 1, then return 2^31 - 1, and if
 *   the quotient is strictly less than -2^31, then return -2^31.
 *
 *   Example 1:
 *
 *   Input: dividend = 10, divisor = 3
 *   Output: 3
 *   Explanation: 10/3 = 3.33333.. which is truncated to 3.
 *
 *   Example 2:
 *
 *   Input: dividend = 7, divisor = -3
 *   Output: -2
 *   Explanation: 7/-3 = -2.33333.. which is truncated to -2.
 *
 *   Constraints:
 *
 *   - -2^31 <= dividend, divisor <= 2^31 - 1
 *   - divisor != 0
 *
 * PROBLEM
 *   Divide two 32-bit integers WITHOUT using *, / or %. Truncate toward zero. If the quotient overflows
 *   the 32-bit range, clamp it: Integer.MIN_VALUE / -1 -> Integer.MAX_VALUE.   10 / 3 = 3    7 / -3 = -2
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "multiplication via shifts" (binary long division)
 *   Repeated subtraction counts how many times the divisor fits: O(quotient) is far too slow (2^31).
 *   Speed it up like binary exponentiation: DOUBLE the divisor (shift left) until it exceeds the remaining
 *   dividend, subtract the largest chunk, add the matching power of two to the quotient, repeat.
 *   O(log^2 n) with a restart each round, or O(log n) if you store the doubled values.
 *
 * STEP 2: EDGE CASES  (this is an edge-case problem - 20% acceptance)
 *   - MIN_VALUE / -1 overflow -> MAX_VALUE ; MIN_VALUE / 1 ; divisor == 1 or -1 ; dividend == 0
 *   - |MIN_VALUE| does not fit in int: work in the NEGATIVE domain, or promote to long
 *   - sign handling: result negative iff exactly one operand is negative
 *   - dividend smaller in magnitude than divisor -> 0
 */
public class Q091_LC0029_DivideTwoIntegers {

    // APPROACH 1: Repeated subtraction in long (correct, but O(quotient) - only for small quotients).
    // Time O(|a / b|)   Space O(1)
    static int repeatedSubtraction(int dividend, int divisor) {
        if (dividend == Integer.MIN_VALUE && divisor == -1) return Integer.MAX_VALUE;
        long a = Math.abs((long) dividend), b = Math.abs((long) divisor);
        int count = 0;
        while (a >= b) { a -= b; count++; }
        return (dividend < 0) == (divisor < 0) ? count : -count;
    }

    // APPROACH 2: Bit shifting with a long accumulator (the usual interview answer).
    // Time O(log^2 n)   Space O(1)
    static int shiftLong(int dividend, int divisor) {
        if (dividend == Integer.MIN_VALUE && divisor == -1) return Integer.MAX_VALUE;
        long a = Math.abs((long) dividend), b = Math.abs((long) divisor), q = 0;
        while (a >= b) {
            long tmp = b;
            int mult = 1;
            while (a >= (tmp << 1)) { tmp <<= 1; mult <<= 1; }       // largest b * 2^k that still fits
            a -= tmp;
            q += mult;
        }
        return (dividend < 0) == (divisor < 0) ? (int) q : (int) -q;
    }

    // APPROACH 3 (OPTIMAL, pure 32-bit): Work with NEGATIVE numbers so MIN_VALUE never overflows.
    // Time O(log^2 n)   Space O(1)
    static int negativeDomain(int dividend, int divisor) {
        if (dividend == Integer.MIN_VALUE && divisor == -1) return Integer.MAX_VALUE;
        boolean negative = (dividend < 0) != (divisor < 0);
        int a = dividend > 0 ? -dividend : dividend, b = divisor > 0 ? -divisor : divisor;
        int quotient = 0;                                             // accumulated as a NEGATIVE count
        final int HALF_MIN = Integer.MIN_VALUE >> 1;                 // -2^30: doubling any value >= this is safe
        while (a <= b) {
            int tmp = b, mult = 1;
            while (tmp >= HALF_MIN && a <= (tmp << 1)) { tmp <<= 1; mult <<= 1; }
            a -= tmp;
            quotient -= mult;
        }
        return negative ? quotient : -quotient;
    }

    /*
     * TIPS & TRICKS
     *  - "Implement division/multiplication/pow without the operator" => doubling with shifts (binary
     *    expansion of the quotient), same spirit as fast exponentiation (Q036).
     *  - Negative-domain trick: negate positives instead of negating MIN_VALUE.
     *  - Handle the single overflow case (MIN / -1) FIRST.
     *  - Related: 50 Pow(x, n), 69 Sqrt(x), 43 Multiply Strings, 371 Sum of Two Integers, 166 Fraction to
     *    Recurring Decimal, 1808, 2305.
     */

    public static void main(String[] args) {
        int[][] t = {{10, 3}, {7, -3}, {-7, 3}, {-7, -3}, {0, 5}, {1, 1}, {1, 2}, {-1, 1}, {Integer.MIN_VALUE, -1}, {Integer.MIN_VALUE, 1},
            {Integer.MAX_VALUE, 1}, {Integer.MIN_VALUE, 2}, {Integer.MIN_VALUE, Integer.MIN_VALUE}, {Integer.MAX_VALUE, Integer.MIN_VALUE}, {Integer.MIN_VALUE, Integer.MAX_VALUE}, {2147483647, 3}};
        for (int[] c : t) {
            int e = (c[0] == Integer.MIN_VALUE && c[1] == -1) ? Integer.MAX_VALUE : c[0] / c[1];       // reference uses the real operator
            ck("shiftLong", e, shiftLong(c[0], c[1]));
            ck("negativeDomain", e, negativeDomain(c[0], c[1]));
            if (Math.abs((long) e) <= 100000) ck("repeatedSubtraction", e, repeatedSubtraction(c[0], c[1]));
        }
        Random rnd = new Random(1);
        for (int i = 0; i < 100000; i++) {
            int a = rnd.nextInt(), b = rnd.nextInt() >> rnd.nextInt(31);
            if (b == 0) continue;
            int e = (a == Integer.MIN_VALUE && b == -1) ? Integer.MAX_VALUE : a / b;
            ck("shiftLong rnd", e, shiftLong(a, b));
            ck("negativeDomain rnd", e, negativeDomain(a, b));
        }
        System.out.println("LC 29: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
