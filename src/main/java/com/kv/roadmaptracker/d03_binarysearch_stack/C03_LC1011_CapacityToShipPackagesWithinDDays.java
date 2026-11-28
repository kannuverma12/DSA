package com.kv.roadmaptracker.d03_binarysearch_stack;

// ROADMAP: Day 3 · Binary search on the answer, stacks · Core 3 of 8

/**
 * =====================================================================================
 * Q203 | LeetCode 1011 - Capacity To Ship Packages Within D Days   [Medium]
 * Topics: Array, Binary Search (on the answer), Greedy
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1011 - Capacity To Ship Packages Within D Days)
 *   https://leetcode.com/problems/capacity-to-ship-packages-within-d-days/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   A conveyor belt has packages that must be shipped from one port to another within days days.
 *
 *   The i^th package on the conveyor belt has a weight of weights[i]. Each day, we load the ship with packages on the
 *   conveyor belt (in the order given by weights). We may not load more weight than the maximum weight capacity of the
 *   ship.
 *
 *   Return the least weight capacity of the ship that will result in all the packages on the conveyor belt being shipped
 *   within days days.
 *
 *   Example 1:
 *
 *   Input: weights = [1,2,3,4,5,6,7,8,9,10], days = 5
 *   Output: 15
 *   Explanation: A ship capacity of 15 is the minimum to ship all the packages in 5 days like this:
 *   1st day: 1, 2, 3, 4, 5
 *   2nd day: 6, 7
 *   3rd day: 8
 *   4th day: 9
 *   5th day: 10
 *
 *   Note that the cargo must be shipped in the order given, so using a ship of capacity 14 and splitting the packages into
 *   parts like (2, 3, 4, 5), (1, 6, 7), (8), (9), (10) is not allowed.
 *
 *   Example 2:
 *
 *   Input: weights = [3,2,2,4,1,4], days = 3
 *   Output: 6
 *   Explanation: A ship capacity of 6 is the minimum to ship all the packages in 3 days like this:
 *   1st day: 3, 2
 *   2nd day: 2, 4
 *   3rd day: 1, 4
 *
 *   Example 3:
 *
 *   Input: weights = [1,2,3,1,1], days = 4
 *   Output: 3
 *   Explanation:
 *   1st day: 1
 *   2nd day: 2
 *   3rd day: 3
 *   4th day: 1, 1
 *
 *   Constraints:
 *
 *   - 1 <= days <= weights.length <= 5 * 10^4
 *   - 1 <= weights[i] <= 500
 *
 * PROBLEM
 *   weights[i] are packages that must be shipped IN ORDER. Each day a ship carries a prefix of the remaining packages
 *   without exceeding its capacity. Find the least ship capacity that delivers all packages within `days` days.
 *   [1,2,3,4,5,6,7,8,9,10], days=5 -> 15      [3,2,2,4,1,4], days=3 -> 6      [1,2,3,1,1], days=4 -> 3
 *
 * STEP 1: RECOGNISE THE PATTERN  -- binary search on the answer (the same engine as Q011 875 and Q018 410)
 *   Feasibility is MONOTONE: if capacity C works, C + 1 works. check(C) = greedily load packages day by day (start a new
 *   day when the next package does not fit) and count the days <= `days`. Search range:
 *       lo = max(weights)   (the ship must carry the heaviest single package)
 *       hi = sum(weights)   (everything in one day)
 *   Compare with Q018 "Split Array Largest Sum" - literally the same problem (split into <= k contiguous parts,
 *   minimise the largest part sum).
 *
 * STEP 2: EDGE CASES
 *   - days == 1 -> sum ; days == n -> max ; a single package
 *   - lo must be max(weights), not 1 (otherwise the greedy check can never place a heavy package)
 *   - days used may be LESS than allowed (fine - `<= days`)
 *   - use long if the sum may exceed int
 */
public class C03_LC1011_CapacityToShipPackagesWithinDDays {

    private static int daysNeeded(int[] w, long capacity) {
        int days = 1;
        long load = 0;
        for (int x : w) {
            if (load + x > capacity) { days++; load = 0; }
            load += x;
        }
        return days;
    }

    // APPROACH 1: Linear search over capacities from max(weights) upward.
    // Time O(n * (sum - max))   Space O(1)   (only for small sums)
    static int linearSearch(int[] w, int days) {
        long lo = 0, hi = 0;
        for (int x : w) { lo = Math.max(lo, x); hi += x; }
        for (long c = lo; c <= hi; c++) if (daysNeeded(w, c) <= days) return (int) c;
        return (int) hi;
    }

    // APPROACH 2 (OPTIMAL): Binary search on the capacity with the greedy day counter.
    // Time O(n log(sum))   Space O(1)
    static int binarySearch(int[] w, int days) {
        long lo = 0, hi = 0;
        for (int x : w) { lo = Math.max(lo, x); hi += x; }
        while (lo < hi) {
            long mid = lo + (hi - lo) / 2;
            if (daysNeeded(w, mid) <= days) hi = mid; else lo = mid + 1;
        }
        return (int) lo;
    }

    // APPROACH 3: Tighter lower bound: max(max(weights), ceil(sum / days)) - the average load is a hard lower bound.
    // Time O(n log(sum - lo))   Space O(1)
    static int binarySearchTightBounds(int[] w, int days) {
        long max = 0, sum = 0;
        for (int x : w) { max = Math.max(max, x); sum += x; }
        long lo = Math.max(max, (sum + days - 1) / days), hi = sum;
        while (lo < hi) {
            long mid = lo + (hi - lo) / 2;
            if (daysNeeded(w, mid) <= days) hi = mid; else lo = mid + 1;
        }
        return (int) lo;
    }

    /*
     * TIPS & TRICKS
     *  - "Minimise the maximum load / capacity subject to a number of parts" => BINARY SEARCH on the answer + a greedy
     *    feasibility counter. Identify lo (the largest single item) and hi (the total).
     *  - It is exactly Split Array Largest Sum (Q018) and Koko Eating Bananas (Q011) in disguise - learn the template once:
     *    while (lo < hi) { mid; if (feasible(mid)) hi = mid; else lo = mid + 1; }
     *  - Order must be preserved (no reordering), which is what makes the greedy "pack until full" correct.
     *  - Related: Q018 410, Q011 875, 1482 Minimum Days to Make m Bouquets, 1870, 2064, 1231, 774, 2187.
     */

    public static void main(String[] args) {
        int[][] w = {{1, 2, 3, 4, 5, 6, 7, 8, 9, 10}, {3, 2, 2, 4, 1, 4}, {1, 2, 3, 1, 1}, {10}, {1, 1, 1, 1}, {5, 5, 5, 5}, {7, 2, 5, 10, 8}, {1, 2, 3, 4, 5}};
        int[] days = {5, 3, 4, 1, 4, 2, 2, 1};
        int[] e = {15, 6, 3, 10, 1, 10, 18, 15};
        for (int i = 0; i < w.length; i++) {
            ck("linearSearch", e[i], linearSearch(w[i], days[i]));
            ck("binarySearch", e[i], binarySearch(w[i], days[i]));
            ck("binarySearchTightBounds", e[i], binarySearchTightBounds(w[i], days[i]));
        }
        System.out.println("LC 1011: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
