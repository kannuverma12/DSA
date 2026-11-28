package com.kv.roadmaptracker.d01_arr_hashmap;

// ROADMAP: Day 1 · Arrays, hashing, prefix sums, two pointers · Core 3 of 10

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * =====================================================================================
 * LeetCode 128 - Longest Consecutive Sequence   [Medium]
 * Topics: Array, Hash Table, Union-Find
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 128 - Longest Consecutive Sequence)
 *   https://leetcode.com/problems/longest-consecutive-sequence/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an unsorted array of integers nums, return the length of the longest consecutive elements sequence.
 *
 *   You must write an algorithm that runs in O(n) time.
 *
 *   Example 1:
 *
 *   Input: nums = [100,4,200,1,3,2]
 *   Output: 4
 *   Explanation: The longest consecutive elements sequence is [1, 2, 3, 4]. Therefore its length is 4.
 *
 *   Example 2:
 *
 *   Input: nums = [0,3,7,2,5,8,4,6,0,1]
 *   Output: 9
 *
 *   Example 3:
 *
 *   Input: nums = [1,0,1,2]
 *   Output: 3
 *
 *   Constraints:
 *
 *   - 0 <= nums.length <= 10^5
 *   - -10^9 <= nums[i] <= 10^9
 *
 * PROBLEM
 *   Unsorted int[] nums. Return the length of the longest run of consecutive integers
 *   (e.g. 3,4,5,6), regardless of their positions. MUST run in O(n).
 *   [100,4,200,1,3,2] -> 4 ([1,2,3,4])        [0,3,7,2,5,8,4,6,0,1] -> 9
 *
 * -------------------------------------------------------------------------------------
 * STEP 1: RECOGNISE THE PATTERN
 * -------------------------------------------------------------------------------------
 *   "O(n) required" + "order in the array is irrelevant" => sorting is banned, so use a
 *   HASH SET for O(1) membership ("is x+1 present?").
 *   Key insight - only start counting from the START of a run:
 *       x is a run-start  <=>  (x-1) is NOT in the set.
 *   Then walk x+1, x+2, ... Each element is walked once overall -> O(n).
 *
 * STEP 2: EDGE CASES
 *   - empty array -> 0
 *   - duplicates ([1,2,0,1]) must not inflate the length (use a set / skip equal in sort)
 *   - negatives and large values (never allocate an array indexed by value)
 *   - Integer.MIN_VALUE / MAX_VALUE neighbours: x-1 / x+1 overflow. Use long if worried.
 *
 * -------------------------------------------------------------------------------------
 * SOLUTIONS
 * -------------------------------------------------------------------------------------
 */
public class C03_LC0128_LongestConsecutiveSequence {

    // ---------------------------------------------------------------------------------
    // APPROACH 1: Brute force - for each x, linearly search x+1, x+2, ...
    // ---------------------------------------------------------------------------------
    // Time : O(n^3) worst (n starts * n length * n linear contains)
    // Space: O(1)
    static int bruteForce(int[] nums) {
        int best = 0;
        for (int x : nums) {
            int cur = x, len = 1;
            while (contains(nums, cur + 1)) { cur++; len++; }
            best = Math.max(best, len);
        }
        return best;
    }

    private static boolean contains(int[] a, int v) {
        for (int x : a) if (x == v) return true;
        return false;
    }

    // ---------------------------------------------------------------------------------
    // APPROACH 2: Sort, then scan runs
    // ---------------------------------------------------------------------------------
    // Time : O(n log n)    Space: O(1) / O(n) depending on the sort
    // Perfectly valid in real life; violates the O(n) requirement of this problem.
    static int sorting(int[] nums) {
        if (nums.length == 0) return 0;
        int[] a = nums.clone();
        Arrays.sort(a);
        int best = 1, cur = 1;
        for (int i = 1; i < a.length; i++) {
            if (a[i] == a[i - 1]) continue;              // duplicate: ignore
            if (a[i] == a[i - 1] + 1) cur++;
            else cur = 1;
            best = Math.max(best, cur);
        }
        return best;
    } 

    // ---------------------------------------------------------------------------------
    // APPROACH 3 (OPTIMAL, most expected): HashSet + only expand from run starts
    // ---------------------------------------------------------------------------------
    // Time : O(n)  - the inner while runs only for run-starts and each element is visited
    //                by exactly one run, so total inner steps <= n.
    // Space: O(n)
    static int hashSet(int[] nums) {
        Set<Integer> set = new HashSet<>();
        for (int x : nums) set.add(x);
        int best = 0;
        for (int x : set) {
            if (set.contains(x - 1)) continue;           // not a start -> skip
            int cur = x, len = 1;
            while (set.contains(cur + 1)) { cur++; len++; }
            best = Math.max(best, len);
        }
        return best;
    }

    // ---------------------------------------------------------------------------------
    // APPROACH 4 (OPTIMAL): HashMap storing run length at the BOUNDARIES
    // ---------------------------------------------------------------------------------
    // When inserting x, look at the lengths of runs ending at x-1 and starting at x+1,
    // merge them, and update only the two ends of the merged run.
    // Time : O(n)    Space: O(n)
    // Trick: only the endpoints of a run need correct values - interior values never
    //        get queried again.
    static int boundaryMap(int[] nums) {
        Map<Integer, Integer> len = new HashMap<>();
        int best = 0;
        for (int x : nums) {
            if (len.containsKey(x)) continue;            // duplicate
            int left = len.getOrDefault(x - 1, 0);
            int right = len.getOrDefault(x + 1, 0);
            int total = left + right + 1;
            len.put(x, total);
            len.put(x - left, total);                    // left end of merged run
            len.put(x + right, total);                   // right end of merged run
            best = Math.max(best, total);
        }
        return best;
    }

    // ---------------------------------------------------------------------------------
    // APPROACH 5: Union-Find (DSU) - the "tag" in the problem statement
    // ---------------------------------------------------------------------------------
    // Union x with x+1 if both exist; answer = largest component size.
    // Time : O(n * alpha(n)) ~ O(n)     Space: O(n)
    // Overkill here, but the same idea powers 721, 547, 684, 990, 1101 (pure DSU problems).
    static int unionFind(int[] nums) {
        Map<Integer, Integer> parent = new HashMap<>(), size = new HashMap<>();
        for (int x : nums) { parent.put(x, x); size.put(x, 1); }
        int best = nums.length == 0 ? 0 : 1;
        for (int x : parent.keySet().toArray(new Integer[0])) {
            if (parent.containsKey(x + 1)) {
                int a = find(parent, x), b = find(parent, x + 1);
                if (a != b) {
                    parent.put(a, b);
                    size.put(b, size.get(a) + size.get(b));
                    best = Math.max(best, size.get(b));
                }
            }
        }
        return best;
    }

    private static int find(Map<Integer, Integer> p, int x) {
        while (p.get(x) != x) {
            p.put(x, p.get(p.get(x)));                   // path halving
            x = p.get(x);
        }
        return x;
    }

    /*
     * -------------------------------------------------------------------------------
     * TIPS & TRICKS
     * -------------------------------------------------------------------------------
     *  - "O(n) but data is unsorted" => hash set. Replace "sort then neighbours" with
     *    "check neighbours in a set".
     *  - The one-liner that makes it O(n): `if (set.contains(x-1)) continue;`
     *    Without it the algorithm silently degrades to O(n^2) on [1..n].
     *  - Iterate over the SET, not the array: an array with n copies of the same start
     *    would re-walk the run n times.
     *  - Related: 298 Binary Tree Longest Consecutive, 674 Longest Continuous Increasing
     *    Subsequence, 1218 (hash + DP on value), 1101 / 721 (Union-Find).
     */

    public static void main(String[] args) {
        int[][] tests = {{100, 4, 200, 1, 3, 2}, {0, 3, 7, 2, 5, 8, 4, 6, 0, 1}, {}, {5}, {1, 2, 0, 1},
            {-1, -2, -3, 10, 11}, {9, 1, 4, 7, 3, -1, 0, 5, 8, -1, 6}, {Integer.MIN_VALUE + 1, Integer.MIN_VALUE + 2}};
        int[] exp = {4, 9, 0, 1, 3, 3, 7, 2};
        for (int i = 0; i < tests.length; i++) {
            int[] t = tests[i];
            expect("bruteForce", exp[i], bruteForce(t));
            expect("sorting", exp[i], sorting(t));
            expect("hashSet", exp[i], hashSet(t));
            expect("boundaryMap", exp[i], boundaryMap(t));
            expect("unionFind", exp[i], unionFind(t));
        }
        System.out.println("LC 128: all approaches passed");
    }

    private static void expect(String name, int exp, int got) {
        if (exp != got) throw new AssertionError(name + " expected " + exp + " got " + got);
    }
}
