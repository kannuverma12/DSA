package com.kv.roadmaptracker.d09_backtracking_dp;

// ROADMAP: Day 9 · Backtracking, DP introduction · Core 3 of 8

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * =====================================================================================
 * Q213 | LeetCode 40 - Combination Sum II   [Medium]
 * Topics: Array, Backtracking
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 40 - Combination Sum II)
 *   https://leetcode.com/problems/combination-sum-ii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a collection of candidate numbers (candidates) and a target number (target), find all unique combinations in
 *   candidates where the candidate numbers sum to target.
 *
 *   Each number in candidates may only be used once in the combination.
 *
 *   Note: The solution set must not contain duplicate combinations.
 *
 *   Example 1:
 *
 *   Input: candidates = [10,1,2,7,6,1,5], target = 8
 *   Output:
 *   [
 *   [1,1,6],
 *   [1,2,5],
 *   [1,7],
 *   [2,6]
 *   ]
 *
 *   Example 2:
 *
 *   Input: candidates = [2,5,2,1,2], target = 5
 *   Output:
 *   [
 *   [1,2,2],
 *   [5]
 *   ]
 *
 *   Constraints:
 *
 *   - 1 <= candidates.length <= 100
 *   - 1 <= candidates[i] <= 50
 *   - 1 <= target <= 30
 *
 * PROBLEM
 *   candidates may contain DUPLICATES; each element can be used AT MOST ONCE. Return all UNIQUE combinations summing to
 *   target.   [10,1,2,7,6,1,5], 8 -> [[1,1,6],[1,2,5],[1,7],[2,6]]      [2,5,2,1,2], 5 -> [[1,2,2],[5]]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- Q158 Combination Sum + Q178 Subsets II rolled into one
 *   - single use per element  ->  recurse with i + 1 (not i)
 *   - duplicates in the input ->  SORT, then at the same recursion level skip an equal value that follows an
 *     already-considered one:  if (i > start && c[i] == c[i-1]) continue;
 *   - pruning: sorted candidates => `break` when c[i] > remaining.
 *   Alternative "frequency" formulation: compress the input into (value, count) pairs and for each distinct value choose
 *   how many copies (0..count) to use - duplicates cannot occur by construction.
 *
 * STEP 2: EDGE CASES
 *   - all candidates equal ([1,1,1,1], 2 -> [[1,1]]) ; target smaller than every element -> []
 *   - the `i > start` guard (NOT `i > 0`) ; copies of the same value are allowed together ([1,1,6] above)
 *   - results must not contain duplicate combinations
 */
public class C03_LC0040_CombinationSumII {

    // APPROACH 1: Generate every subset (bitmask), keep those with the right sum, de-duplicate with a Set of sorted lists.
    // Time O(2^n * n)   Space O(answers)
    static List<List<Integer>> bruteForce(int[] candidates, int target) {
        int[] c = candidates.clone();
        Arrays.sort(c);
        Set<List<Integer>> out = new HashSet<>();
        for (int mask = 0; mask < (1 << c.length); mask++) {
            int sum = 0;
            List<Integer> pick = new ArrayList<>();
            for (int i = 0; i < c.length; i++) if ((mask >> i & 1) == 1) { sum += c[i]; pick.add(c[i]); }
            if (sum == target) out.add(pick);
        }
        return new ArrayList<>(out);
    }

    // APPROACH 2 (OPTIMAL, canonical): Sort + backtracking that skips equal siblings.
    // Time O(2^n) worst   Space O(n)
    static List<List<Integer>> backtracking(int[] candidates, int target) {
        int[] c = candidates.clone();
        Arrays.sort(c);
        List<List<Integer>> res = new ArrayList<>();
        dfs(c, 0, target, new ArrayList<>(), res);
        return res;
    }

    private static void dfs(int[] c, int start, int rem, List<Integer> path, List<List<Integer>> res) {
        if (rem == 0) { res.add(new ArrayList<>(path)); return; }
        for (int i = start; i < c.length; i++) {
            if (c[i] > rem) break;
            if (i > start && c[i] == c[i - 1]) continue;                      // skip duplicate branches at this level
            path.add(c[i]);
            dfs(c, i + 1, rem - c[i], path, res);                             // i + 1: each element used once
            path.remove(path.size() - 1);
        }
    }

    // APPROACH 3: Frequency formulation - for each DISTINCT value choose 0..count copies.
    // Time O(product of (count + 1))   Space O(distinct values)
    static List<List<Integer>> frequencyBacktracking(int[] candidates, int target) {
        TreeMap<Integer, Integer> freq = new TreeMap<>();
        for (int x : candidates) freq.merge(x, 1, Integer::sum);
        List<int[]> items = new ArrayList<>();
        for (Map.Entry<Integer, Integer> e : freq.entrySet()) items.add(new int[] {e.getKey(), e.getValue()});
        List<List<Integer>> res = new ArrayList<>();
        pick(items, 0, target, new ArrayList<>(), res);
        return res;
    }

    private static void pick(List<int[]> items, int idx, int rem, List<Integer> path, List<List<Integer>> res) {
        if (rem == 0) { res.add(new ArrayList<>(path)); return; }
        if (idx == items.size() || rem < 0) return;
        int value = items.get(idx)[0], count = items.get(idx)[1];
        pick(items, idx + 1, rem, path, res);                                 // use 0 copies
        int used = 0;
        for (int k = 1; k <= count && k * value <= rem; k++) {
            path.add(value);
            used++;
            pick(items, idx + 1, rem - k * value, path, res);
        }
        for (int k = 0; k < used; k++) path.remove(path.size() - 1);          // undo all copies
    }

    /*
     * TIPS & TRICKS
     *  - Combination problems: duplicates -> SORT + `i > start && c[i] == c[i-1]` skip; reuse allowed -> recurse with i;
     *    single use -> recurse with i + 1.
     *  - The skip rule only applies among SIBLINGS (same loop); the same value may appear again deeper in the recursion.
     *  - Counting-based alternative (value, count) removes duplicates structurally.
     *  - Related: Q158 39, Q178 90, 216 Combination Sum III, 47 Permutations II, 377, 1239, 494.
     */

    private static Set<List<Integer>> canon(List<List<Integer>> l) {
        Set<List<Integer>> s = new HashSet<>();
        for (List<Integer> x : l) { List<Integer> c = new ArrayList<>(x); java.util.Collections.sort(c); s.add(c); }
        return s;
    }

    public static void main(String[] args) {
        int[][] c = {{10, 1, 2, 7, 6, 1, 5}, {2, 5, 2, 1, 2}, {1, 1, 1, 1}, {3}, {4, 5}, {2, 3, 6, 7}, {1, 2, 2, 2, 5}, {6, 3, 3, 2, 1, 1, 1}};
        int[] t = {8, 5, 2, 3, 4, 7, 6, 8};
        int[] sizes = {4, 2, 1, 1, 0, 1, 3, 0};
        for (int i = 0; i < c.length; i++) {
            Set<List<Integer>> ref = canon(bruteForce(c[i], t[i]));
            sizes[i] = ref.size();
            List<List<Integer>> a = backtracking(c[i], t[i]), b = frequencyBacktracking(c[i], t[i]);
            if (a.size() != ref.size() || !canon(a).equals(ref)) throw new AssertionError("backtracking case " + i);
            if (b.size() != ref.size() || !canon(b).equals(ref)) throw new AssertionError("frequency case " + i);
        }
        if (canon(backtracking(c[0], 8)).size() != 4 || canon(backtracking(c[1], 5)).size() != 2) throw new AssertionError("known sizes");
        System.out.println("LC 40: all approaches passed");
    }
}
