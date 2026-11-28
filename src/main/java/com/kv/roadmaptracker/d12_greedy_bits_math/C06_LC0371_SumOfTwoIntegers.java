package com.kv.roadmaptracker.d12_greedy_bits_math;

// ROADMAP: Day 12 · Greedy, bits, math, matrix · Core 6 of 10

import java.util.Random;

/**
 * =====================================================================================
 * Q094 | LeetCode 371 - Sum of Two Integers   [Medium]
 * Topics: Math, Bit Manipulation
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 371 - Sum of Two Integers)
 *   https://leetcode.com/problems/sum-of-two-integers/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given two integers a and b, return the sum of the two integers without using the operators + and -.
 *
 *   Example 1:
 *
 *   Input: a = 1, b = 2
 *   Output: 3
 *
 *   Example 2:
 *
 *   Input: a = 2, b = 3
 *   Output: 5
 *
 *   Constraints:
 *
 *   - -1000 <= a, b <= 1000
 *
 * PROBLEM
 *   Return a + b WITHOUT using + or -.   1 + 2 = 3     2 + 3 = 5     -2 + 3 = 1
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the HALF ADDER
 *   Add bit by bit like on paper:
 *       a XOR b  = the sum WITHOUT carries
 *       (a AND b) << 1 = the carries, each moved one position left
 *   So a + b = (a XOR b) + ((a AND b) << 1). Repeat with (sum, carry) until the carry is 0 - the same
 *   identity applied again and again. The carry moves left each round, so it dies out within 32 rounds.
 *   Two's complement makes NEGATIVE numbers work with no special case in Java's fixed 32-bit int
 *   (in Python you must mask to 32 bits).
 *
 * STEP 2: EDGE CASES
 *   - negative operands, a = -b (result 0), overflow wrap-around (MAX + 1 = MIN) - same as normal int +
 *   - zero operand (loop does not run)
 *   - subtraction a - b = a + (~b + 1) (negate via two's complement)
 */
public class C06_LC0371_SumOfTwoIntegers {

    // APPROACH 1: Increment / decrement loop (uses ++ / -- which is cheating-ish, and O(|b|)).
    // Time O(|b|)   Space O(1)   - fine only for tiny b, shown as the "obvious" baseline.
    static int incrementLoop(int a, int b) {
        int step = b > 0 ? 1 : -1, count = b > 0 ? b : -b;
        while (count-- > 0) a += step;
        return a;
    }

    // APPROACH 2: Bit-by-bit FULL ADDER over 32 positions with an explicit carry.
    // Time O(32)   Space O(1)
    static int fullAdder(int a, int b) {
        int result = 0, carry = 0;
        for (int i = 0; i < 32; i++) {
            int x = (a >>> i) & 1, y = (b >>> i) & 1;
            int sum = x ^ y ^ carry;
            carry = (x & y) | (x & carry) | (y & carry);
            result |= sum << i;
        }
        return result;
    }

    // APPROACH 3 (OPTIMAL, iterative): XOR for the sum, AND-shift for the carry, repeat.
    // Time O(32)   Space O(1)
    static int xorCarryLoop(int a, int b) {
        while (b != 0) {
            int carry = (a & b) << 1;
            a ^= b;
            b = carry;
        }
        return a;
    }

    // APPROACH 4: The same identity as a one-line recursion.
    // Time O(32)   Space O(32) stack
    static int xorCarryRecursive(int a, int b) { return b == 0 ? a : xorCarryRecursive(a ^ b, (a & b) << 1); }

    /*
     * TIPS & TRICKS
     *  - Memorise: sum = a ^ b ; carry = (a & b) << 1 ; loop until carry == 0.
     *  - Subtraction: a - b = a + negate(b), negate(b) = ~b + 1 (also via the same adder).
     *  - Java ints are already 32-bit two's complement; for Python-like unbounded ints you need a mask
     *    (0xFFFFFFFF) and a sign fix at the end.
     *  - Related: 29 Divide Two Integers, 67 Add Binary, 415 Add Strings, 2 Add Two Numbers, 136/137/260
     *    Single Number (XOR tricks), 191, 338, 190, 201.
     */

    public static void main(String[] args) {
        int[][] t = {{1, 2}, {2, 3}, {-2, 3}, {0, 0}, {5, -5}, {-1, -1}, {Integer.MAX_VALUE, 1}, {Integer.MIN_VALUE, -1}, {1000, -999}, {-7, 0}};
        for (int[] c : t) {
            int e = c[0] + c[1];
            ck("fullAdder", e, fullAdder(c[0], c[1]));
            ck("xorCarryLoop", e, xorCarryLoop(c[0], c[1]));
            ck("xorCarryRecursive", e, xorCarryRecursive(c[0], c[1]));
            if (Math.abs((long) c[1]) <= 2000) ck("incrementLoop", e, incrementLoop(c[0], c[1]));
        }
        Random rnd = new Random(9);
        for (int i = 0; i < 100000; i++) {
            int a = rnd.nextInt(), b = rnd.nextInt();
            ck("random xor", a + b, xorCarryLoop(a, b));
            ck("random adder", a + b, fullAdder(a, b));
        }
        System.out.println("LC 371: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
