package com.kv.roadmaptracker.d08_unionfind_dijkstra;

// ROADMAP: Day 8 · Union-find, Dijkstra, backtracking intro · Core 7 of 8

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * =====================================================================================
 * Q178 | LeetCode 90 - Subsets II   [Medium]
 * Topics: Array, Backtracking, Bit Manipulation
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 90 - Subsets II)
 *   https://leetcode.com/problems/subsets-ii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an integer array nums that may contain duplicates, return all possible subsets (the power set).
 *
 *   The solution set must not contain duplicate subsets. Return the solution in any order.
 *
 *   Example 1:
 *
 *   Input: nums = [1,2,2]
 *   Output: [[],[1],[1,2],[1,2,2],[2],[2,2]]
 *
 *   Example 2:
 *
 *   Input: nums = [0]
 *   Output: [[],[0]]
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 10
 *   - -10 <= nums[i] <= 10
 *
 * PROBLEM
 *   nums may contain DUPLICATES. Return all possible subsets (the power set) WITHOUT duplicate subsets.
 *   [1,2,2] -> [[],[1],[1,2],[1,2,2],[2],[2,2]]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- Q051 Subsets + "skip equal siblings"
 *   Sort the array so equal numbers sit together. In the start-index backtracking (every node is an answer), when
 *   you loop `for i in start..n`, SKIP a value that equals its LEFT neighbour IF that neighbour was skipped in
 *   this same loop level: `if (i > start && nums[i] == nums[i-1]) continue;`
 *   Meaning: at one recursion level, choosing "the first 2" and then "the second 2" as the NEXT element would
 *   create the same subset twice; choosing the 2nd while the 1st was not chosen at this level is the duplicate.
 *   (Repeating a value deeper in the recursion - [2,2] - is still allowed because i == start there.)
 *
 * STEP 2: EDGE CASES
 *   - empty array -> [[]] ; all equal values [2,2,2] -> 4 subsets ; no duplicates -> 2^n subsets
 *   - input NOT sorted (sorting is part of the algorithm)
 *   - `i > start` (not `i > 0`): the common bug that loses subsets like [2,2]
 */
public class C07_LC0090_SubsetsII {

    // APPROACH 1: Generate everything (even duplicates) via bitmask and de-duplicate with a HashSet of sorted lists.
    // Time O(n * 2^n)   Space O(n * 2^n)
    static List<List<Integer>> bitmaskWithSet(int[] nums) {
        int[] a = nums.clone();
        Arrays.sort(a);
        Set<List<Integer>> set = new HashSet<>();
        for (int mask = 0; mask < (1 << a.length); mask++) {
            List<Integer> s = new ArrayList<>();
            for (int i = 0; i < a.length; i++) if ((mask >> i & 1) == 1) s.add(a[i]);
            set.add(s);
        }
        return new ArrayList<>(set);
    }

    // APPROACH 2 (OPTIMAL, canonical): Sort + backtracking that skips equal siblings.
    // Time O(n * 2^n)   Space O(n) recursion
    static List<List<Integer>> backtracking(int[] nums) {
        int[] a = nums.clone();
        Arrays.sort(a);
        List<List<Integer>> res = new ArrayList<>();
        dfs(a, 0, new ArrayList<>(), res);
        return res;
    }

    private static void dfs(int[] a, int start, List<Integer> path, List<List<Integer>> res) {
        res.add(new ArrayList<>(path));
        for (int i = start; i < a.length; i++) {
            if (i > start && a[i] == a[i - 1]) continue;                   // same value at the same level = duplicate branch
            path.add(a[i]);
            dfs(a, i + 1, path, res);
            path.remove(path.size() - 1);
        }
    }

    // APPROACH 3: Iterative cascading - when the current value equals the previous one, only extend the subsets
    // created in the PREVIOUS round (not all existing ones).
    // Time O(n * 2^n)   Space O(1) besides the output
    static List<List<Integer>> cascading(int[] nums) {
        int[] a = nums.clone();
        Arrays.sort(a);
        List<List<Integer>> res = new ArrayList<>();
        res.add(new ArrayList<>());
        int prevStart = 0;
        for (int i = 0; i < a.length; i++) {
            int begin = (i > 0 && a[i] == a[i - 1]) ? prevStart : 0;       // duplicates extend only the last batch
            int size = res.size();
            for (int j = begin; j < size; j++) {
                List<Integer> next = new ArrayList<>(res.get(j));
                next.add(a[i]);
                res.add(next);
            }
            prevStart = size;
        }
        return res;
    }

    /*
     * TIPS & TRICKS
     *  - Duplicates in subsets/combinations/permutations => SORT first, then skip an element equal to the previous
     *    one when the previous one was NOT used at the current level: `i > start && a[i] == a[i-1]` (subsets,
     *    combinations: Q158 -> 40) or `i > 0 && a[i] == a[i-1] && !used[i-1]` (permutations 47).
     *  - Cascading trick: for a repeated value, append only to the subsets created by the previous value.
     *  - Number of distinct subsets = product of (count_i + 1) over distinct values.
     *  - Related: Q051 78, 40 Combination Sum II, 47 Permutations II, 491 Non-decreasing Subsequences, 1239.
     */

    private static Set<List<Integer>> asSet(List<List<Integer>> l) { return new HashSet<>(l); }

    public static void main(String[] args) {
        int[][] t = {{1, 2, 2}, {0}, {}, {2, 2, 2}, {4, 4, 4, 1, 4}, {1, 2, 3}, {3, 1, 2, 1}};
        int[] sizes = {6, 2, 1, 4, 10, 8, 12};
        for (int i = 0; i < t.length; i++) {
            Set<List<Integer>> ref = asSet(bitmaskWithSet(t[i]));
            List<List<Integer>> a = backtracking(t[i]), b = cascading(t[i]);
            if (ref.size() != sizes[i]) throw new AssertionError("expected size " + sizes[i] + " got " + ref.size() + " case " + i);
            if (a.size() != sizes[i] || !asSet(a).equals(ref)) throw new AssertionError("backtracking case " + i);
            if (b.size() != sizes[i] || !asSet(b).equals(ref)) throw new AssertionError("cascading case " + i);
        }
        System.out.println("LC 90: all approaches passed");
    }
}
