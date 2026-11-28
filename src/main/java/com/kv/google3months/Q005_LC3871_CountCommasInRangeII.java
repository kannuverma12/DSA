package com.kv.google3months;

import java.util.Random;

/**
 * =====================================================================================
 * Q005 | LeetCode 3871 - Count Commas in Range II   [Medium]
 * Topics: Math, Counting
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 3871 - Count Commas in Range II)
 *   https://leetcode.com/problems/count-commas-in-range-ii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an integer n.
 *
 *   Return the total number of commas used when writing all integers from [1, n] (inclusive) in standard number
 *   formatting.
 *
 *   In standard formatting:
 *
 *   - A comma is inserted after every three digits from the right.
 *   - Numbers with fewer than 4 digits contain no commas.
 *
 *   Example 1:
 *
 *   Input: n = 1002
 *
 *   Output: 3
 *
 *   Explanation:
 *
 *   The numbers "1,000", "1,001", and "1,002" each contain one comma, giving a total of 3.
 *
 *   Example 2:
 *
 *   Input: n = 998
 *
 *   Output: 0
 *
 *   Explanation:
 *
 *   ​​​​​​​All numbers from 1 to 998 have fewer than four digits. Therefore, no commas are used.
 *
 *   Constraints:
 *
 *   - 1 <= n <= 10^15
 *
 * PROBLEM
 *   Count the commas used when writing every integer in [1, n] in standard format (a comma after every three digits from the right).
 *   n = 1002 -> 3 ("1,000" "1,001" "1,002")      n = 998 -> 0      n up to 10^15.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "count by THRESHOLD", not by number
 *   A number x has floor((digits - 1) / 3) commas. Instead of asking "how many commas does x have", ask "how many numbers have AT LEAST
 *   one comma, at least two commas, ...":
 *       x >= 1000   -> contributes its 1st comma
 *       x >= 10^6   -> contributes its 2nd comma
 *       x >= 10^9, 10^12, 10^15 -> 3rd, 4th, 5th comma
 *   So answer = sum over p in {10^3, 10^6, 10^9, 10^12, 10^15} of max(0, n - p + 1).  O(1) after 5 terms.
 *   This "switch the order of summation" move (sum over x of count(x) = sum over levels of #x reaching that level) is the whole trick.
 *
 * STEP 2: EDGE CASES
 *   - n < 1000 -> 0 ; n exactly a power of 1000 (1000 itself contributes 1) -> the +1 matters
 *   - n up to 10^15 and the answer is about 10^15 -> long, never int ; p = 10^15 needs the 5th term
 */
public class Q005_LC3871_CountCommasInRangeII {

    // APPROACH 1: Brute force - format every number and count commas (only usable for tiny n).
    // Time O(n log n)   Space O(1)
    static long bruteForce(long n) {
        long total = 0;
        for (long x = 1; x <= n; x++) total += (Long.toString(x).length() - 1) / 3;
        return total;
    }

    // APPROACH 2 (OPTIMAL): Sum over thresholds 1000^j of how many numbers in [1, n] reach it.
    // Time O(log_1000 n) = O(1)   Space O(1)
    static long thresholds(long n) {
        long total = 0;
        for (long p = 1000; p <= n; p *= 1000) total += n - p + 1;
        return total;
    }

    /*
     * TIPS & TRICKS
     *  - "Sum a digit-based quantity over a huge range" => group by digit length / threshold; each block is an arithmetic series.
     *  - Swap the summation: sum_x f(x) = sum_level #{x : f(x) >= level}. Turns a per-number cost into a count of numbers per level.
     *  - Always guard the loop `p *= 1000` against overflow: p <= n <= 10^15, so the next p <= 10^18 still fits in a long.
     *  - Related: 233 Number of Digit One, 902 Numbers At Most N Given Digit Set, 1067 Digit Count in Range (digit-DP versions).
     */

    public static void main(String[] args) {
        long[] in = {1002, 998, 1, 999, 1000, 1999, 1000000, 1000001, 999999};
        long[] e = {3, 0, 0, 0, 1, 1000, 0, 0, 0};
        e[6] = bruteForce(1000000);                                              // 999001 numbers with one comma + one more for 1,000,000
        e[7] = bruteForce(1000001);
        e[8] = bruteForce(999999);
        for (int i = 0; i < in.length; i++) {
            ck("bruteForce", e[i], bruteForce(in[i]));
            ck("thresholds", e[i], thresholds(in[i]));
        }
        Random rnd = new Random(5);
        for (int it = 0; it < 200; it++) {
            long n = 1 + rnd.nextInt(3_000_000);
            ck("random", bruteForce(n), thresholds(n));
        }
        // big values: closed form check  n = 10^15 -> (10^15-999)+(10^15-999999)+(10^15-999999999)+(10^15-999999999999)+1
        long n = 1_000_000_000_000_000L;
        ck("max", (n - 999) + (n - 999_999) + (n - 999_999_999) + (n - 999_999_999_999L) + 1, thresholds(n));
        System.out.println("LC 3871: all approaches passed");
    }

    private static void ck(String n, long e, long g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
