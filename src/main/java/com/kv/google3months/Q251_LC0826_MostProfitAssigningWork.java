package com.kv.google3months;

import java.util.Arrays;
import java.util.Random;

/**
 * =====================================================================================
 * Q251 | LeetCode 826 - Most Profit Assigning Work   [Medium]
 * Topics: Array, Two Pointers, Binary Search, Greedy, Sorting
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 826 - Most Profit Assigning Work)
 *   https://leetcode.com/problems/most-profit-assigning-work/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You have n jobs and m workers. You are given three arrays: difficulty, profit, and worker where:
 *
 *   - difficulty[i] and profit[i] are the difficulty and the profit of the i^th job, and
 *   - worker[j] is the ability of j^th worker (i.e., the j^th worker can only complete a job with difficulty at most
 *     worker[j]).
 *
 *   Every worker can be assigned at most one job, but one job can be completed multiple times.
 *
 *   - For example, if three workers attempt the same job that pays $1, then the total profit will be $3. If a worker
 *     cannot complete any job, their profit is $0.
 *
 *   Return the maximum profit we can achieve after assigning the workers to the jobs.
 *
 *   Example 1:
 *
 *   Input: difficulty = [2,4,6,8,10], profit = [10,20,30,40,50], worker = [4,5,6,7]
 *   Output: 100
 *   Explanation: Workers are assigned jobs of difficulty [4,4,6,6] and they get a profit of [20,20,30,30] separately.
 *
 *   Example 2:
 *
 *   Input: difficulty = [85,47,57], profit = [24,66,99], worker = [40,25,25]
 *   Output: 0
 *
 *   Constraints:
 *
 *   - n == difficulty.length
 *   - n == profit.length
 *   - m == worker.length
 *   - 1 <= n, m <= 10^4
 *   - 1 <= difficulty[i], profit[i], worker[i] <= 10^5
 *
 * PROBLEM
 *   job i has difficulty[i] and profit[i]. Worker j can do a job only if worker[j] >= difficulty. Each worker takes AT MOST ONE job,
 *   but a job can be done by MANY workers. Maximise the total profit.
 *   difficulty=[2,4,6,8,10], profit=[10,20,30,40,50], worker=[4,5,6,7] -> 100      difficulty=[85,47,57], profit=[24,66,99], worker=[40,25,25] -> 0
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "best option within a capacity" => sort + running maximum
 *   Every worker independently picks the MOST PROFITABLE job among those with difficulty <= their skill (jobs are reusable, so no
 *   conflicts). Precompute "best profit achievable with skill <= x":
 *     - sort jobs by difficulty and build a prefix MAXIMUM of profit
 *     - for each worker, find the last job with difficulty <= skill (binary search) OR sort the workers too and sweep with TWO POINTERS
 *     - or an ARRAY indexed by skill value when skills are small: best[x] = max profit of a job with difficulty <= x
 *
 * STEP 2: EDGE CASES
 *   - a worker below the easiest job earns 0 ; several jobs with the same difficulty (take the max profit)
 *   - a harder job may pay LESS than an easier one - hence the prefix MAX (never assume profit grows with difficulty)
 *   - totals up to 10^4 workers * 10^5 profit -> 10^9 fits int, use long to be safe
 */
public class Q251_LC0826_MostProfitAssigningWork {

    // APPROACH 1: Brute force - for every worker scan all jobs.
    // Time O(W * J)   Space O(1)
    static long bruteForce(int[] difficulty, int[] profit, int[] worker) {
        long total = 0;
        for (int skill : worker) {
            int best = 0;
            for (int j = 0; j < difficulty.length; j++) if (difficulty[j] <= skill) best = Math.max(best, profit[j]);
            total += best;
        }
        return total;
    }

    // APPROACH 2: Sort jobs by difficulty, prefix-max of profit, binary search per worker.
    // Time O((J + W) log J)   Space O(J)
    static long binarySearch(int[] difficulty, int[] profit, int[] worker) {
        int n = difficulty.length;
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        Arrays.sort(order, (a, b) -> difficulty[a] - difficulty[b]);
        int[] d = new int[n], best = new int[n];
        for (int i = 0; i < n; i++) { d[i] = difficulty[order[i]]; best[i] = Math.max(i > 0 ? best[i - 1] : 0, profit[order[i]]); }
        long total = 0;
        for (int skill : worker) {
            int lo = 0, hi = n;                                              // first index with difficulty > skill
            while (lo < hi) { int mid = lo + (hi - lo) / 2; if (d[mid] > skill) hi = mid; else lo = mid + 1; }
            if (lo > 0) total += best[lo - 1];
        }
        return total;
    }

    // APPROACH 3: Sort BOTH jobs and workers; one two-pointer sweep with a running best profit.
    // Time O(J log J + W log W)   Space O(J)
    static long twoPointers(int[] difficulty, int[] profit, int[] worker) {
        int n = difficulty.length;
        int[][] jobs = new int[n][];
        for (int i = 0; i < n; i++) jobs[i] = new int[] {difficulty[i], profit[i]};
        Arrays.sort(jobs, (a, b) -> a[0] - b[0]);
        int[] w = worker.clone();
        Arrays.sort(w);
        long total = 0;
        int i = 0, best = 0;
        for (int skill : w) {
            while (i < n && jobs[i][0] <= skill) best = Math.max(best, jobs[i++][1]);
            total += best;
        }
        return total;
    }

    // APPROACH 4: Array indexed by skill (counting style): bestAt[x] = best profit with difficulty exactly x, then prefix max.
    // Time O(maxSkill + J + W)   Space O(maxSkill)
    static long skillArray(int[] difficulty, int[] profit, int[] worker) {
        int max = 0;
        for (int x : difficulty) max = Math.max(max, x);
        for (int x : worker) max = Math.max(max, x);
        int[] bestAt = new int[max + 1];
        for (int i = 0; i < difficulty.length; i++) bestAt[difficulty[i]] = Math.max(bestAt[difficulty[i]], profit[i]);
        for (int x = 1; x <= max; x++) bestAt[x] = Math.max(bestAt[x], bestAt[x - 1]);
        long total = 0;
        for (int skill : worker) total += bestAt[skill];
        return total;
    }

    /*
     * TIPS & TRICKS
     *  - Reusable options + capacity constraint => answer per worker = best option with cost <= capacity => prefix MAX over options
     *    sorted by cost. Then binary search, a two-pointer sweep over sorted queries, or a lookup array.
     *  - Do not assume profit increases with difficulty - keep the running maximum.
     *  - Offline sweep: sort the queries (workers) as well to avoid binary search.
     *  - Related: Q079 1235 (weighted scheduling), 2279, 1964, 2398, 1751, 1235, 455 Assign Cookies, 2070 Most Beautiful Item for Each Query.
     */

    public static void main(String[] args) {
        int[][] d = {{2, 4, 6, 8, 10}, {85, 47, 57}, {5}, {1, 1, 1}, {3, 1, 2}};
        int[][] p = {{10, 20, 30, 40, 50}, {24, 66, 99}, {7}, {5, 9, 3}, {10, 30, 20}};
        int[][] w = {{4, 5, 6, 7}, {40, 25, 25}, {5, 4, 6}, {1, 1}, {1, 2, 3, 0}};
        long[] e = {100, 0, 14, 18, 90};
        for (int i = 0; i < d.length; i++) {
            ck("bruteForce", e[i], bruteForce(d[i], p[i], w[i]));
            ck("binarySearch", e[i], binarySearch(d[i], p[i], w[i]));
            ck("twoPointers", e[i], twoPointers(d[i], p[i], w[i]));
            ck("skillArray", e[i], skillArray(d[i], p[i], w[i]));
        }
        Random rnd = new Random(12);
        for (int it = 0; it < 2000; it++) {
            int j = 1 + rnd.nextInt(8), k = 1 + rnd.nextInt(8);
            int[] dd = new int[j], pp = new int[j], ww = new int[k];
            for (int i = 0; i < j; i++) { dd[i] = 1 + rnd.nextInt(15); pp[i] = 1 + rnd.nextInt(30); }
            for (int i = 0; i < k; i++) ww[i] = rnd.nextInt(16);
            long b = bruteForce(dd, pp, ww);
            ck("random binary", b, binarySearch(dd, pp, ww));
            ck("random two pointers", b, twoPointers(dd, pp, ww));
            ck("random array", b, skillArray(dd, pp, ww));
        }
        System.out.println("LC 826: all approaches passed");
    }

    private static void ck(String n, long e, long g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
