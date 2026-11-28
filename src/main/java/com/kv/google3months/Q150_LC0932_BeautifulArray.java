package com.kv.google3months;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * Q150 | LeetCode 932 - Beautiful Array   [Medium]
 * Topics: Array, Math, Divide and Conquer
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 932 - Beautiful Array)
 *   https://leetcode.com/problems/beautiful-array/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   An array nums of length n is beautiful if:
 *
 *   - nums is a permutation of the integers in the range [1, n].
 *   - For every 0 <= i < j < n, there is no index k with i < k < j where 2 * nums[k] == nums[i] + nums[j].
 *
 *   Given the integer n, return any beautiful array nums of length n. There will be at least one valid answer for the
 *   given n.
 *
 *   Example 1:
 *
 *   Input: n = 4
 *   Output: [2,1,4,3]
 *
 *   Example 2:
 *
 *   Input: n = 5
 *   Output: [3,1,2,5,4]
 *
 *   Constraints:
 *
 *   - 1 <= n <= 1000
 *
 * PROBLEM
 *   An array nums that is a permutation of [1..n] is BEAUTIFUL if for every i < j there is NO k with i < k < j
 *   such that 2 * nums[k] == nums[i] + nums[j]. Return any beautiful array of size n.
 *   n=4 -> [2,1,4,3]      n=5 -> [3,1,2,5,4]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- a CONSTRUCTIVE divide-and-conquer from three invariance facts
 *   The forbidden condition says "the element at k is the AVERAGE of the elements at i and j". It survives:
 *     (1) affine maps  x -> a*x + b   (a != 0)    : a beautiful array stays beautiful
 *     (2) deleting elements                          : sub-arrays of beautiful arrays are beautiful
 *   Parity argument: an ODD number + an EVEN number is odd, so (odd + even) / 2 can never equal an INTEGER.
 *   So if we put ALL odd numbers on the left and ALL even numbers on the right, any triple (i, k, j) that
 *   straddles the two halves has nums[i] + nums[j] odd and cannot equal 2 * nums[k]. Triples inside one half
 *   only need that half to be beautiful - and the halves are affine images of smaller beautiful arrays:
 *        odds  = 2x - 1  for x in beautiful(ceil(n/2))
 *        evens = 2x      for x in beautiful(floor(n/2))
 *   Recurrence: beautiful(n) = [2x-1 for x in beautiful((n+1)/2)] + [2x for x in beautiful(n/2)], base [1].
 *
 * STEP 2: EDGE CASES
 *   - n = 1 -> [1] ; n = 2 -> [1, 2] ; odd n (more odds than evens: (n+1)/2 odd positions)
 *   - output is ANY beautiful array: tests must verify the property, not compare literal arrays
 *   - recursion depth only O(log n)
 */
public class Q150_LC0932_BeautifulArray {

    // APPROACH 1: Brute force - try all permutations (backtracking) until one satisfies the property.
    // Time O(n! * n^2) worst   Space O(n)   (n <= 9 in tests)
    static int[] bruteForce(int n) {
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = i + 1;
        int[] result = new int[1];
        return search(a, 0) ? a : null;
    }

    private static boolean search(int[] a, int k) {
        if (k == a.length) return isBeautiful(a);
        for (int i = k; i < a.length; i++) {
            swap(a, k, i);
            if (partialOk(a, k) && search(a, k + 1)) return true;
            swap(a, k, i);
        }
        return false;
    }

    private static boolean partialOk(int[] a, int last) {                 // check triples ending at the last placed element
        for (int i = 0; i < last; i++)
            for (int k = i + 1; k < last; k++) if (2 * a[k] == a[i] + a[last]) return false;
        return true;
    }

    private static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    // APPROACH 2 (OPTIMAL): Divide and conquer with memoisation - odds from the left half, evens from the right.
    // Time O(n)   Space O(n)
    static int[] divideAndConquer(int n) { return build(n, new HashMap<>()); }

    private static int[] build(int n, Map<Integer, int[]> memo) {
        if (n == 1) return new int[] {1};
        int[] cached = memo.get(n);
        if (cached != null) return cached;
        int odds = (n + 1) / 2, evens = n / 2;
        int[] left = build(odds, memo), right = build(evens, memo);
        int[] res = new int[n];
        int idx = 0;
        for (int x : left) res[idx++] = 2 * x - 1;
        for (int x : right) res[idx++] = 2 * x;
        memo.put(n, res);
        return res;
    }

    // APPROACH 3: Iterative doubling. Start with [1]; repeatedly map to odds then evens; drop values > n.
    // Time O(n)   Space O(n)
    static int[] iterative(int n) {
        int[] cur = {1};
        while (cur.length < n) {
            int[] next = new int[Math.min(2 * cur.length, 2 * n)];
            int idx = 0;
            for (int x : cur) if (2 * x - 1 <= n) next[idx++] = 2 * x - 1;     // odd images
            for (int x : cur) if (2 * x <= n) next[idx++] = 2 * x;             // even images
            cur = Arrays.copyOf(next, idx);
        }
        return cur;
    }

    static boolean isBeautiful(int[] a) {
        int n = a.length;
        boolean[] seen = new boolean[n + 1];
        for (int x : a) { if (x < 1 || x > n || seen[x]) return false; seen[x] = true; }       // must be a permutation of 1..n
        int[] pos = new int[n + 1];
        for (int i = 0; i < n; i++) pos[a[i]] = i;
        for (int i = 0; i < n; i++)
            for (int j = i + 2; j < n; j++) {
                int sum = a[i] + a[j];
                if (sum % 2 == 0 && pos[sum / 2] > i && pos[sum / 2] < j) return false;        // average sits between them
            }
        return true;
    }

    /*
     * TIPS & TRICKS
     *  - Constructive problems: find INVARIANTS (affine maps, parity) that let you build the answer recursively.
     *  - "Average of two numbers" can't be an integer when the numbers have different parity -> split by parity.
     *  - If a property survives x -> 2x-1 and x -> 2x it composes: beautiful(n) from beautiful(n/2) and
     *    beautiful((n+1)/2) - the same divide and conquer as merge sort, O(n).
     *  - Tests for "any valid answer" problems validate the PROPERTY with a checker, not a fixed output.
     *  - Related: 667 Beautiful Arrangement II, 526 Beautiful Arrangement, 1847, 2161 Partition Array According
     *    to Given Pivot, 280 Wiggle Sort, 324.
     */

    public static void main(String[] args) {
        for (int n = 1; n <= 9; n++) {
            int[] b = bruteForce(n);
            if (b == null || !isBeautiful(b)) throw new AssertionError("bruteForce n=" + n);
        }
        for (int n = 1; n <= 1000; n++) {
            if (!isBeautiful(divideAndConquer(n))) throw new AssertionError("divideAndConquer n=" + n);
            if (!isBeautiful(iterative(n))) throw new AssertionError("iterative n=" + n);
        }
        if (!isBeautiful(divideAndConquer(1000))) throw new AssertionError("n=1000");
        if (isBeautiful(new int[] {1, 2, 3})) throw new AssertionError("checker: [1,2,3] is NOT beautiful (2 is the average of 1 and 3)");
        System.out.println("LC 932: all approaches passed");
    }
}
