package com.kv.google3months;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * =====================================================================================
 * Q226 | LeetCode 3414 - Maximum Score of Non-overlapping Intervals   [Hard]
 * Topics: Array, Binary Search, Dynamic Programming, Sorting
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 3414 - Maximum Score of Non-overlapping Intervals)
 *   https://leetcode.com/problems/maximum-score-of-non-overlapping-intervals/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given a 2D integer array intervals, where intervals[i] = [l_i, r_i, weight_i]. Interval i starts at position
 *   l_i and ends at r_i, and has a weight of weight_i. You can choose up to 4 non-overlapping intervals. The score of the
 *   chosen intervals is defined as the total sum of their weights.
 *
 *   Return the lexicographically smallest array of at most 4 indices from intervals with maximum score, representing your
 *   choice of non-overlapping intervals.
 *
 *   Two intervals are said to be non-overlapping if they do not share any points. In particular, intervals sharing a left
 *   or right boundary are considered overlapping.
 *
 *   Example 1:
 *
 *   Input: intervals = [[1,3,2],[4,5,2],[1,5,5],[6,9,3],[6,7,1],[8,9,1]]
 *
 *   Output: [2,3]
 *
 *   Explanation:
 *
 *   You can choose the intervals with indices 2, and 3 with respective weights of 5, and 3.
 *
 *   Example 2:
 *
 *   Input: intervals = [[5,8,1],[6,7,7],[4,7,3],[9,10,6],[7,8,2],[11,14,3],[3,5,5]]
 *
 *   Output: [1,3,5,6]
 *
 *   Explanation:
 *
 *   You can choose the intervals with indices 1, 3, 5, and 6 with respective weights of 7, 6, 3, and 5.
 *
 *   Constraints:
 *
 *   - 1 <= intevals.length <= 5 * 10^4
 *   - intervals[i].length == 3
 *   - intervals[i] = [l_i, r_i, weight_i]
 *   - 1 <= l_i <= r_i <= 10^9
 *   - 1 <= weight_i <= 10^9
 *
 * PROBLEM  (checked against the official statement above)
 *   intervals[i] = [l_i, r_i, weight_i] (CLOSED intervals). Choose AT MOST 4 pairwise NON-OVERLAPPING intervals
 *   (two intervals overlap if they share even a single point, i.e. touching endpoints DO overlap) so that the total weight
 *   is MAXIMUM. If several choices tie, return the one whose sorted INDEX array is lexicographically smallest.
 *   Return that array of chosen indices (sorted ascending).
 *   [[1,3,2],[4,5,2],[1,5,5],[6,9,3],[6,7,1],[8,9,1]] -> [2,3]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- weighted interval scheduling with a CARDINALITY limit (Q079 1235 + a "k" dimension)
 *   Sort intervals by start. f(i, k) = best result using intervals i.. with at most k picks left:
 *        skip i  :  f(i + 1, k)
 *        take i  :  weight_i + f(next(i), k - 1)      next(i) = first interval whose start > r_i  (binary search)
 *   The result carries (score, sorted index list); compare by higher score first, then lexicographically smaller index
 *   array (a shorter list that is a prefix is smaller). Complexity O(n * 4 * log n) - the lists have at most 4 entries.
 *
 * STEP 2: EDGE CASES
 *   - touching intervals ([1,3] and [3,5]) overlap: next(i) uses strict `start > r_i`
 *   - fewer than 4 intervals may be best (never forced to take 4) ; all intervals overlapping -> the single heaviest
 *   - lexicographic tie-breaks on INDICES (sorted ascending), not on interval order ; equal-weight alternatives
 *   - the chosen indices must be returned sorted
 */
public class Q226_LC3414_MaximumScoreOfNonOverlappingIntervals {

    private static final int MAX_PICK = 4;

    // APPROACH 1: Brute force - enumerate every subset of at most 4 intervals (n <= 12).
    // Time O(C(n, <=4) * 16)   Space O(1)
    static int[] bruteForce(int[][] iv) {
        int n = iv.length;
        long bestScore = -1;
        int[] best = new int[0];
        for (int mask = 1; mask < (1 << n); mask++) {
            if (Integer.bitCount(mask) > MAX_PICK) continue;
            List<Integer> idx = new ArrayList<>();
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) idx.add(i);
            if (!disjoint(iv, idx)) continue;
            long score = 0;
            for (int i : idx) score += iv[i][2];
            int[] cand = idx.stream().mapToInt(Integer::intValue).toArray();
            if (score > bestScore || (score == bestScore && lexLess(cand, best))) { bestScore = score; best = cand; }
        }
        return best;
    }

    private static boolean disjoint(int[][] iv, List<Integer> idx) {
        for (int a = 0; a < idx.size(); a++)
            for (int b = a + 1; b < idx.size(); b++) {
                int[] x = iv[idx.get(a)], y = iv[idx.get(b)];
                if (x[0] <= y[1] && y[0] <= x[1]) return false;                    // closed intervals sharing a point
            }
        return true;
    }

    static boolean lexLess(int[] a, int[] b) {
        for (int i = 0; i < Math.min(a.length, b.length); i++) if (a[i] != b[i]) return a[i] < b[i];
        return a.length < b.length;
    }

    // APPROACH 2 (OPTIMAL): DP over intervals sorted by start with (score, sorted indices) states; binary search for next().
    // Time O(n * 4 * (log n + 4))   Space O(n * 4)
    static int[] dp(int[][] iv) {
        int n = iv.length;
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        Arrays.sort(order, (a, b) -> iv[a][0] != iv[b][0] ? iv[a][0] - iv[b][0] : iv[a][1] - iv[b][1]);
        int[] start = new int[n];
        for (int i = 0; i < n; i++) start[i] = iv[order[i]][0];
        int[] next = new int[n];
        for (int i = 0; i < n; i++) {                                              // first position whose start > this interval's end
            int lo = i + 1, hi = n, end = iv[order[i]][1];
            while (lo < hi) { int mid = lo + (hi - lo) / 2; if (start[mid] > end) hi = mid; else lo = mid + 1; }
            next[i] = lo;
        }
        State[][] f = new State[n + 1][MAX_PICK + 1];
        for (int k = 0; k <= MAX_PICK; k++) f[n][k] = new State(0, new int[0]);
        for (int i = n - 1; i >= 0; i--) {
            f[i][0] = new State(0, new int[0]);
            for (int k = 1; k <= MAX_PICK; k++) {
                State skip = f[i + 1][k];
                State rest = f[next[i]][k - 1];
                State take = new State(rest.score + iv[order[i]][2], insertSorted(rest.idx, order[i]));
                f[i][k] = better(take, skip) ? take : skip;
            }
        }
        return f[0][MAX_PICK].idx;
    }

    private static final class State {
        final long score;
        final int[] idx;                                                            // sorted ascending original indices
        State(long s, int[] i) { score = s; idx = i; }
    }

    private static boolean better(State a, State b) { return a.score > b.score || (a.score == b.score && lexLess(a.idx, b.idx)); }

    private static int[] insertSorted(int[] sorted, int v) {
        int[] r = new int[sorted.length + 1];
        int p = 0;
        while (p < sorted.length && sorted[p] < v) p++;
        System.arraycopy(sorted, 0, r, 0, p);
        r[p] = v;
        System.arraycopy(sorted, p, r, p + 1, sorted.length - p);
        return r;
    }

    /*
     * TIPS & TRICKS
     *  - Weighted interval scheduling = sort + take/skip DP with `next compatible` found by binary search (Q079). A cap on the
     *    NUMBER of picks adds a second DP dimension k.
     *  - Tie-breaking by a lexicographic order on a derived value: store the whole (score, list) in the state and compare
     *    states - the lists are tiny (<= 4).
     *  - Overlap rule for CLOSED intervals: they overlap if they share a point => next start must be STRICTLY greater.
     *  - Validate the DP against a brute force over all small subsets (done in main) - tie-break logic is easy to get wrong.
     *  - Related: Q079 1235, 2054 Two Best Non-Overlapping Events, 1751 Maximum Number of Events That Can Be Attended II,
     *    435, 646, Q126 1353.
     */

    public static void main(String[] args) {
        int[][] ex = {{1, 3, 2}, {4, 5, 2}, {1, 5, 5}, {6, 9, 3}, {6, 7, 1}, {8, 9, 1}};
        ck("example brute", new int[] {2, 3}, bruteForce(ex));
        ck("example dp", new int[] {2, 3}, dp(ex));
        int[][] ex2 = {{5, 8, 1}, {6, 7, 7}, {4, 7, 3}, {9, 10, 6}, {7, 8, 2}, {11, 14, 3}, {3, 5, 5}};
        ck("example2", bruteForce(ex2), dp(ex2));
        Random rnd = new Random(17);
        for (int it = 0; it < 1500; it++) {
            int[][] a = new int[1 + rnd.nextInt(9)][];
            for (int i = 0; i < a.length; i++) { int l = rnd.nextInt(12); a[i] = new int[] {l, l + rnd.nextInt(5), 1 + rnd.nextInt(6)}; }
            ck("random " + Arrays.deepToString(a), bruteForce(a), dp(a));
        }
        System.out.println("LC 3414: all approaches passed");
    }

    private static void ck(String n, int[] e, int[] g) { if (!Arrays.equals(e, g)) throw new AssertionError(n + " expected " + Arrays.toString(e) + " got " + Arrays.toString(g)); }
}
