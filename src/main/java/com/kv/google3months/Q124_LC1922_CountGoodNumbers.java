package com.kv.google3months;

/**
 * =====================================================================================
 * Q124 | LeetCode 1922 - Count Good Numbers   [Medium]
 * Topics: Math, Recursion, Modular Exponentiation
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1922 - Count Good Numbers)
 *   https://leetcode.com/problems/count-good-numbers/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   A digit string is good if the digits (0-indexed) at even indices are even and the digits at odd indices are prime (2,
 *   3, 5, or 7).
 *
 *   - For example, "2582" is good because the digits (2 and 8) at even positions are even and the digits (5 and 2) at odd
 *     positions are prime. However, "3245" is not good because 3 is at an even index but is not even.
 *
 *   Given an integer n, return the total number of good digit strings of length n. Since the answer may be large, return
 *   it modulo 10^9 + 7.
 *
 *   A digit string is a string consisting of digits 0 through 9 that may contain leading zeros.
 *
 *   Example 1:
 *
 *   Input: n = 1
 *   Output: 5
 *   Explanation: The good numbers of length 1 are "0", "2", "4", "6", "8".
 *
 *   Example 2:
 *
 *   Input: n = 4
 *   Output: 400
 *
 *   Example 3:
 *
 *   Input: n = 50
 *   Output: 564908303
 *
 *   Constraints:
 *
 *   - 1 <= n <= 10^15
 *
 * PROBLEM
 *   A digit string of length n is GOOD if digits at EVEN indices (0, 2, 4, ...) are even (0,2,4,6,8) and
 *   digits at ODD indices are prime (2,3,5,7). Count good strings of length n (leading zeros allowed),
 *   modulo 10^9 + 7.   n=1 -> 5      n=4 -> 400      n=50 -> 564908303    (n up to 10^15!)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- independent choices + FAST EXPONENTIATION
 *   Positions are independent: 5 choices at every even index, 4 at every odd index.
 *        evenCount = ceil(n / 2) = (n + 1) / 2      oddCount = floor(n / 2) = n / 2
 *        answer = 5^evenCount * 4^oddCount  (mod 1e9+7)
 *   n up to 10^15 means a loop of n multiplications is impossible - use BINARY EXPONENTIATION (Q036):
 *   O(log n) multiplications, reducing mod after every product.
 *
 * STEP 2: EDGE CASES
 *   - n = 1 -> 5 (only one even position) ; n = 2 -> 20
 *   - n up to 10^15 does not fit int -> long ; products of two values < 1e9+7 fit in long (< 1.0e18)
 *   - the recursion version must use n / 2 (not n - 1) to stay O(log n)
 */
public class Q124_LC1922_CountGoodNumbers {

    private static final long MOD = 1_000_000_007L;

    // APPROACH 1: Enumerate all digit strings (only for tiny n) - validates the formula.
    // Time O(10^n * n)   Space O(n)
    static long enumerate(int n) {
        long count = 0;
        for (long x = 0; x < Math.pow(10, n); x++) {
            String s = String.format("%0" + n + "d", x);
            boolean good = true;
            for (int i = 0; i < n && good; i++) {
                int d = s.charAt(i) - '0';
                good = i % 2 == 0 ? d % 2 == 0 : (d == 2 || d == 3 || d == 5 || d == 7);
            }
            if (good) count++;
        }
        return count % MOD;
    }

    // APPROACH 2: Multiply in a loop - correct but O(n): hopeless for n = 10^15.
    // Time O(n)   Space O(1)
    static long loop(long n) {
        long ans = 1;
        for (long i = 0; i < n; i++) ans = ans * (i % 2 == 0 ? 5 : 4) % MOD;
        return ans;
    }

    // APPROACH 3: Recursive fast power.
    // Time O(log n)   Space O(log n)
    static long recursivePow(long n) { return pow(5, (n + 1) / 2) * pow(4, n / 2) % MOD; }

    private static long pow(long base, long exp) {
        if (exp == 0) return 1;
        long half = pow(base, exp / 2);
        long sq = half * half % MOD;
        return exp % 2 == 0 ? sq : sq * base % MOD;
    }

    // APPROACH 4 (OPTIMAL): Iterative binary exponentiation.
    // Time O(log n)   Space O(1)
    static long iterativePow(long n) { return modPow(5, (n + 1) / 2) * modPow(4, n / 2) % MOD; }

    private static long modPow(long base, long exp) {
        long result = 1;
        base %= MOD;
        while (exp > 0) {
            if ((exp & 1) == 1) result = result * base % MOD;
            base = base * base % MOD;
            exp >>= 1;
        }
        return result;
    }

    /*
     * TIPS & TRICKS
     *  - Independent position choices => product of choices per position (rule of product).
     *  - Exponent up to 10^15 => binary exponentiation with modulus; take mod after EVERY multiplication.
     *  - Count even/odd positions with ceil/floor of n/2: evens = (n + 1) / 2, odds = n / 2.
     *  - Same tool: 50 Pow(x, n), 372 Super Pow, 509 Fibonacci via matrix power, 1015, 62 (nCr mod p).
     */

    public static void main(String[] args) {
        long[] known = {5, 20, 100, 400, 2000, 8000};
        for (int n = 1; n <= known.length; n++) {
            ck("enumerate", known[n - 1], enumerate(n));
            ck("loop", known[n - 1], loop(n));
            ck("recursivePow", known[n - 1], recursivePow(n));
            ck("iterativePow", known[n - 1], iterativePow(n));
        }
        ck("n=50", 564908303L, iterativePow(50));
        ck("n=50 loop", 564908303L, loop(50));
        ck("n=50 recursive", 564908303L, recursivePow(50));
        long huge = 806166225460393L;                                             // LeetCode's largest-style input
        ck("huge", recursivePow(huge), iterativePow(huge));
        System.out.println("LC 1922: all approaches passed");
    }

    private static void ck(String n, long e, long g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
