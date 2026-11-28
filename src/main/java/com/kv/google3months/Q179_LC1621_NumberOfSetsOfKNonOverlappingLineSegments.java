package com.kv.google3months;

/**
 * =====================================================================================
 * Q179 | LeetCode 1621 - Number of Sets of K Non-Overlapping Line Segments   [Medium]
 * Topics: Math, Dynamic Programming, Combinatorics, Prefix Sum
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1621 - Number of Sets of K Non-Overlapping Line Segments)
 *   https://leetcode.com/problems/number-of-sets-of-k-non-overlapping-line-segments/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given n points on a 1-D plane, where the i^th point (from 0 to n-1) is at x = i, find the number of ways we can draw
 *   exactly k non-overlapping line segments such that each segment covers two or more points. The endpoints of each
 *   segment must have integral coordinates. The k line segments do not have to cover all n points, and they are allowed to
 *   share endpoints.
 *
 *   Return the number of ways we can draw k non-overlapping line segments. Since this number can be huge, return it modulo
 *   10^9 + 7.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: n = 4, k = 2
 *   Output: 5
 *   Explanation: The two line segments are shown in red and blue.
 *   The image above shows the 5 different ways {(0,2),(2,3)}, {(0,1),(1,3)}, {(0,1),(2,3)}, {(1,2),(2,3)}, {(0,1),(1,2)}.
 *
 *   Example 2:
 *
 *   Input: n = 3, k = 1
 *   Output: 3
 *   Explanation: The 3 ways are {(0,1)}, {(0,2)}, {(1,2)}.
 *
 *   Example 3:
 *
 *   Input: n = 30, k = 7
 *   Output: 796297179
 *   Explanation: The total number of possible ways to draw 7 line segments is 3796297200. Taking this number modulo 109 +
 *   7 gives us 796297179.
 *
 *   Constraints:
 *
 *   - 2 <= n <= 1000
 *   - 1 <= k <= n-1
 *
 * PROBLEM
 *   n points on a line at positions 0..n-1. Choose k NON-OVERLAPPING segments; each segment has integer endpoints
 *   and length >= 1; segments may TOUCH at endpoints but not overlap. Count the ways, modulo 10^9 + 7.
 *   n=4, k=2 -> 5      n=3, k=1 -> 3      n=30, k=7 -> 796297179
 *
 * STEP 1: RECOGNISE THE PATTERN  -- DP with prefix sums, then a closed-form BINOMIAL
 *   DP: f[i][j] = ways to place j segments using only points 0..i.
 *        f[i][j] = f[i-1][j]                     (no segment ends at i)
 *                + sum_{p < i} f[p][j-1]         (the last segment is [p, i]; earlier segments end at <= p)
 *   The inner sum is a PREFIX SUM of the previous layer => O(n * k).
 *   Closed form via "stars and bars": a selection is 2k endpoints p1 < q1 <= p2 < q2 <= ... <= pk < qk. Shift each
 *   q_i and later ones to turn the <= into < (add i-1 to the i-th pair's endpoints): this is a bijection onto
 *   choosing 2k DISTINCT positions out of n + k - 1  =>  answer = C(n + k - 1, 2k).
 *
 * STEP 2: EDGE CASES
 *   - n = 2, k = 1 -> 1 ; k = n - 1 -> 1 (all unit segments) ; 2k > n + k - 1 can't happen under the constraints
 *   - modular arithmetic: keep prefix sums reduced ; Pascal's triangle for C(n, r) mod p (no division needed)
 *   - segments may share an endpoint (the `<=` in the derivation) - a common source of off-by-one answers
 */
public class Q179_LC1621_NumberOfSetsOfKNonOverlappingLineSegments {

    private static final long MOD = 1_000_000_007L;

    // APPROACH 1: Brute force - enumerate endpoints recursively (only for tiny n).
    // Time exponential   Space O(k)
    static long bruteForce(int n, int k) { return enumerate(n, k, 0); }

    // count ways to place k more segments using points >= start (a new segment may begin AT the previous end)
    private static long enumerate(int n, int k, int start) {
        if (k == 0) return 1;
        long total = 0;
        for (int a = start; a < n; a++)
            for (int b = a + 1; b < n; b++) total += enumerate(n, k - 1, b);
        return total;
    }

    // APPROACH 2: DP O(n * k * n) - the sum over p written out without the prefix trick.
    // Time O(n^2 k)   Space O(n k)
    static long dpQuadratic(int n, int k) {
        long[][] f = new long[n][k + 1];
        for (int i = 0; i < n; i++) f[i][0] = 1;
        for (int j = 1; j <= k; j++)
            for (int i = 1; i < n; i++) {
                long sum = f[i - 1][j];
                for (int p = 0; p < i; p++) sum += f[p][j - 1];
                f[i][j] = sum % MOD;
            }
        return f[n - 1][k];
    }

    // APPROACH 3: DP with a running prefix sum of the previous layer.
    // Time O(n * k)   Space O(n * k)
    static long dpPrefix(int n, int k) {
        long[][] f = new long[n][k + 1];
        for (int i = 0; i < n; i++) f[i][0] = 1;
        for (int j = 1; j <= k; j++) {
            long prefix = 0;                                         // sum of f[p][j-1] for p < i
            for (int i = 1; i < n; i++) {
                prefix = (prefix + f[i - 1][j - 1]) % MOD;
                f[i][j] = (f[i - 1][j] + prefix) % MOD;
            }
        }
        return f[n - 1][k];
    }

    // APPROACH 4 (OPTIMAL): Closed form C(n + k - 1, 2k) with Pascal's triangle (no modular inverse needed).
    // Time O((n + k) * k)   Space O(k)
    static long binomial(int n, int k) { return choose(n + k - 1, 2 * k); }

    private static long choose(int top, int r) {
        if (r < 0 || r > top) return 0;
        long[] row = new long[r + 1];
        row[0] = 1;
        for (int i = 1; i <= top; i++)
            for (int j = Math.min(i, r); j >= 1; j--) row[j] = (row[j] + row[j - 1]) % MOD;
        return row[r];
    }

    /*
     * TIPS & TRICKS
     *  - "Place k non-overlapping intervals/blocks in a line" => stars and bars after removing the overlap slack:
     *    shift positions so that `<=` becomes `<`, then it is "choose positions" = a binomial coefficient.
     *  - Verify a guessed closed form against a tiny brute force and the O(nk) DP before trusting it.
     *  - DP layer j uses a prefix sum of layer j-1 => O(nk). Sum over a range of the previous layer is the standard
     *    "optimise a DP transition with a prefix sum".
     *  - Pascal's triangle gives C(n, r) mod p without inverses (O(n * r)); factorials + modular inverse give O(n).
     *  - Related: 62 Unique Paths (C(m+n-2, m-1)), 1569 Number of Ways to Reorder Array to Get Same BST, 1359,
     *    2400 Number of Ways to Reach a Position After Exactly k Steps, 1155, 1639.
     */

    public static void main(String[] args) {
        int[][] t = {{4, 2}, {3, 1}, {30, 7}, {2, 1}, {5, 4}, {5, 3}, {6, 2}, {10, 3}};
        long[] e = {5, 3, 796297179L, 1, 1, 0, 0, 0};
        e[5] = bruteForce(5, 3);
        e[6] = bruteForce(6, 2);
        e[7] = bruteForce(10, 3);
        for (int i = 0; i < t.length; i++) {
            if (t[i][0] <= 12) ck("bruteForce", e[i], bruteForce(t[i][0], t[i][1]));
            ck("dpQuadratic", e[i], dpQuadratic(t[i][0], t[i][1]));
            ck("dpPrefix", e[i], dpPrefix(t[i][0], t[i][1]));
            ck("binomial", e[i], binomial(t[i][0], t[i][1]));
        }
        System.out.println("LC 1621: all approaches passed");
    }

    private static void ck(String nm, long e, long g) { if (e != g) throw new AssertionError(nm + " expected " + e + " got " + g); }
}
