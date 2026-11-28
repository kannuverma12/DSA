package com.kv.roadmaptracker.d12_greedy_bits_math;

// ROADMAP: Day 12 · Greedy, bits, math, matrix · Stretch 5 of 12

import java.util.Arrays;

/**
 * =====================================================================================
 * Q243 | LeetCode 204 - Count Primes   [Medium]
 * Topics: Array, Math, Enumeration, Number Theory (Sieve of Eratosthenes)
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 204 - Count Primes)
 *   https://leetcode.com/problems/count-primes/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an integer n, return the number of prime numbers that are strictly less than n.
 *
 *   Example 1:
 *
 *   Input: n = 10
 *   Output: 4
 *   Explanation: There are 4 prime numbers less than 10, they are 2, 3, 5, 7.
 *
 *   Example 2:
 *
 *   Input: n = 0
 *   Output: 0
 *
 *   Example 3:
 *
 *   Input: n = 1
 *   Output: 0
 *
 *   Constraints:
 *
 *   - 0 <= n <= 5 * 10^6
 *
 * PROBLEM
 *   Return the number of PRIMES STRICTLY LESS THAN n (n up to 5 * 10^6).   n=10 -> 4 (2,3,5,7)   n=0 or 1 -> 0   n=2 -> 0
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the SIEVE OF ERATOSTHENES (counting primes in a range = "cross out multiples")
 *   Testing each number for primality costs O(sqrt n) -> O(n sqrt n) overall: too slow for 5 * 10^6. The sieve marks composites in
 *   bulk: for every prime p, mark p*p, p*p + p, p*p + 2p, ... (multiples below p*p were already marked by smaller primes) and stop
 *   once p * p >= n. Total work ~ n log log n.
 *   Optimisations: start crossing out at p*p ; loop p only up to sqrt(n) ; treat 2 separately and sieve only ODD numbers (half the
 *   memory) ; or the LINEAR sieve that marks every composite exactly once (by its smallest prime factor).
 *
 * STEP 2: EDGE CASES
 *   - n <= 2 -> 0 (the primes must be < n, so for n = 2 there are none) ; n = 3 -> 1 (just 2)
 *   - p * p can overflow int when p is large: compare using long or loop i while i * i < n with i up to 2236 (safe for 5e6)
 *   - 0 and 1 are not prime: start counting from 2
 */
public class S05_LC0204_CountPrimes {

    // APPROACH 1: Trial division up to sqrt(k) for every k < n.
    // Time O(n sqrt n)   Space O(1)
    static int trialDivision(int n) {
        int count = 0;
        for (int k = 2; k < n; k++) {
            boolean prime = true;
            for (int d = 2; (long) d * d <= k; d++) if (k % d == 0) { prime = false; break; }
            if (prime) count++;
        }
        return count;
    }

    // APPROACH 2 (OPTIMAL, classic): Sieve of Eratosthenes - start at p*p, stop at sqrt(n).
    // Time O(n log log n)   Space O(n)
    static int sieve(int n) {
        if (n <= 2) return 0;
        boolean[] composite = new boolean[n];
        int count = 0;
        for (int i = 2; i < n; i++) {
            if (composite[i]) continue;
            count++;
            for (long j = (long) i * i; j < n; j += i) composite[(int) j] = true;
        }
        return count;
    }

    // APPROACH 3: Odd-only sieve - index k represents the odd number 2k + 1 (half the memory, ~half the work).
    // Time O(n log log n)   Space O(n / 2)
    static int oddOnlySieve(int n) {
        if (n <= 2) return 0;
        int size = n / 2;                                                       // indices for odd numbers 1, 3, 5, ... < n
        boolean[] composite = new boolean[size + 1];
        int count = 1;                                                          // the prime 2
        for (int k = 1; 2 * k + 1 < n; k++) {
            if (composite[k]) continue;
            int p = 2 * k + 1;
            count++;
            for (long m = (long) p * p; m < n; m += 2L * p) composite[(int) (m / 2)] = true;   // odd multiples only
        }
        return count;
    }

    // APPROACH 4: Linear sieve - every composite is removed exactly once by its smallest prime factor.
    // Time O(n)   Space O(n)
    static int linearSieve(int n) {
        if (n <= 2) return 0;
        boolean[] composite = new boolean[n];
        int[] primes = new int[n / 2 + 1];
        int count = 0;
        for (int i = 2; i < n; i++) {
            if (!composite[i]) primes[count++] = i;
            for (int j = 0; j < count && (long) i * primes[j] < n; j++) {
                composite[i * primes[j]] = true;
                if (i % primes[j] == 0) break;                                   // primes[j] is i's smallest prime factor: stop
            }
        }
        return count;
    }

    /*
     * TIPS & TRICKS
     *  - "Count/list primes up to N" => SIEVE. Cross out multiples starting at p*p; only primes up to sqrt(N) need to cross out.
     *  - Memory/time tricks: odd-only sieve, bitset, segmented sieve for huge ranges, linear sieve (also yields smallest prime
     *    factors for fast factorisation).
     *  - Primes STRICTLY below n: size the array n, not n + 1.
     *  - Related: Q090 172 Factorial Trailing Zeroes (Legendre), 263/264 Ugly Number, 650, 1175 Prime Arrangements, 2523, 762.
     */

    public static void main(String[] args) {
        int[] n = {0, 1, 2, 3, 4, 5, 10, 11, 12, 30, 100, 1000, 100000, 1000000, 5000000};
        int[] e = {0, 0, 0, 1, 2, 2, 4, 4, 5, 10, 25, 168, 9592, 78498, 348513};
        for (int i = 0; i < n.length; i++) {
            if (n[i] <= 200000) ck("trialDivision", e[i], trialDivision(n[i]));
            ck("sieve", e[i], sieve(n[i]));
            ck("oddOnlySieve", e[i], oddOnlySieve(n[i]));
            ck("linearSieve", e[i], linearSieve(n[i]));
        }
        for (int k = 0; k <= 3000; k++) ck("exhaustive " + k, trialDivision(k), oddOnlySieve(k));
        System.out.println("LC 204: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
