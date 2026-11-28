package com.kv.roadmaptracker.d09_backtracking_dp;

// ROADMAP: Day 9 · Backtracking, DP introduction · Core 2 of 8

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * =====================================================================================
 * Q158 | LeetCode 39 - Combination Sum   [Medium]
 * Topics: Array, Backtracking
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 39 - Combination Sum)
 *   https://leetcode.com/problems/combination-sum/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an array of distinct integers candidates and a target integer target, return a list of all unique combinations
 *   of candidates where the chosen numbers sum to target. You may return the combinations in any order.
 *
 *   The same number may be chosen from candidates an unlimited number of times. Two combinations are unique if the
 *   frequency of at least one of the chosen numbers is different.
 *
 *   The test cases are generated such that the number of unique combinations that sum up to target is less than 150
 *   combinations for the given input.
 *
 *   Example 1:
 *
 *   Input: candidates = [2,3,6,7], target = 7
 *   Output: [[2,2,3],[7]]
 *   Explanation:
 *   2 and 3 are candidates, and 2 + 2 + 3 = 7. Note that 2 can be used multiple times.
 *   7 is a candidate, and 7 = 7.
 *   These are the only two combinations.
 *
 *   Example 2:
 *
 *   Input: candidates = [2,3,5], target = 8
 *   Output: [[2,2,2,2],[2,3,3],[3,5]]
 *
 *   Example 3:
 *
 *   Input: candidates = [2], target = 1
 *   Output: []
 *
 *   Constraints:
 *
 *   - 1 <= candidates.length <= 30
 *   - 2 <= candidates[i] <= 40
 *   - All elements of candidates are distinct.
 *   - 1 <= target <= 40
 *
 * PROBLEM
 *   Distinct positive integers `candidates` and a `target`. Return ALL unique combinations (multisets) of
 *   candidates that sum to target; each candidate may be used an UNLIMITED number of times.
 *   [2,3,6,7], 7 -> [[2,2,3],[7]]      [2,3,5], 8 -> [[2,2,2,2],[2,3,3],[3,5]]      [2], 1 -> []
 *
 * STEP 1: RECOGNISE THE PATTERN  -- backtracking with a START INDEX (no permutations)
 *   The same template as Subsets (Q051), with two differences:
 *     - recurse with `i` (NOT i + 1): a candidate can be reused
 *     - stop when the remaining sum hits 0 (record) or goes negative (prune)
 *   The start index guarantees non-decreasing candidate order inside a combination, so [2,3,2] is never
 *   generated as a different answer than [2,2,3]. SORTING the candidates lets you `break` (not `continue`)
 *   as soon as a candidate exceeds the remainder.
 *
 * STEP 2: EDGE CASES
 *   - target smaller than every candidate -> [] ; a candidate equal to the target ; target = 0 not in range
 *   - one candidate used many times ([2] for target 8) ; large depth when the smallest candidate is 1-2
 *   - copy the path when recording ; undo the choice after recursing
 */
public class C02_LC0039_CombinationSum {

    // APPROACH 1: Backtracking over ALL candidates every time + a Set to remove permutations (wasteful).
    // Time exponential, with big duplicate overhead   Space O(answers)
    static List<List<Integer>> bruteWithDedup(int[] c, int target) {
        Set<List<Integer>> out = new HashSet<>();
        naive(c, target, new ArrayList<>(), out);
        return new ArrayList<>(out);
    }

    private static void naive(int[] c, int rem, List<Integer> path, Set<List<Integer>> out) {
        if (rem == 0) { List<Integer> s = new ArrayList<>(path); java.util.Collections.sort(s); out.add(s); return; }
        if (rem < 0) return;
        for (int x : c) { path.add(x); naive(c, rem - x, path, out); path.remove(path.size() - 1); }
    }

    // APPROACH 2 (OPTIMAL, canonical): Backtracking with a start index and sorted pruning.
    // Time O(N^(T / minCandidate)) worst   Space O(T / minCandidate) recursion depth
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
            if (c[i] > rem) break;                                       // sorted: every later candidate is too big as well
            path.add(c[i]);
            dfs(c, i, rem - c[i], path, res);                            // `i`, not i + 1: reuse allowed
            path.remove(path.size() - 1);
        }
    }

    // APPROACH 3: Bottom-up DP - ways[s] = all combinations summing to s; process candidates one at a time
    // (the "coins outer, sums inner" loop order of Coin Change II keeps each combination unique).
    // Time O(T * N * answers)   Space O(T * answers)
    static List<List<Integer>> dp(int[] candidates, int target) {
        List<List<List<Integer>>> ways = new ArrayList<>();
        for (int s = 0; s <= target; s++) ways.add(new ArrayList<>());
        ways.get(0).add(new ArrayList<>());
        for (int coin : candidates)
            for (int s = coin; s <= target; s++)
                for (List<Integer> base : ways.get(s - coin)) {
                    List<Integer> next = new ArrayList<>(base);
                    next.add(coin);
                    ways.get(s).add(next);
                }
        return ways.get(target);
    }

    /*
     * TIPS & TRICKS
     *  - Subsets/combinations => backtracking with a START index; reuse allowed => recurse with i, no reuse =>
     *    i + 1 (Q-list 40 Combination Sum II adds "skip equal siblings": if (i > start && c[i] == c[i-1]) continue).
     *  - Sort candidates once; `break` when the candidate exceeds the remainder.
     *  - DP builds the same list but stores all partial answers; backtracking uses O(depth) memory.
     *  - Related: 40, 216 Combination Sum III, 377 Combination Sum IV (count permutations), 518 (Q148 count
     *    combinations), 77 Combinations, 78 (Q051), 90, 322.
     */

    private static Set<List<Integer>> sorted(List<List<Integer>> in) {
        Set<List<Integer>> s = new HashSet<>();
        for (List<Integer> l : in) { List<Integer> c = new ArrayList<>(l); java.util.Collections.sort(c); s.add(c); }
        return s;
    }

    public static void main(String[] args) {
        int[][] c = {{2, 3, 6, 7}, {2, 3, 5}, {2}, {1}, {7, 3, 2}, {8, 7, 4, 3}, {5, 10}};
        int[] t = {7, 8, 1, 3, 12, 11, 4};
        int[] sizes = {2, 3, 0, 1, 4, 3, 0};
        for (int i = 0; i < c.length; i++) {
            Set<List<Integer>> ref = sorted(backtracking(c[i], t[i]));
            if (ref.size() != sizes[i]) throw new AssertionError("size case " + i + " got " + ref.size());
            if (backtracking(c[i], t[i]).size() != ref.size()) throw new AssertionError("duplicates produced, case " + i);
            if (!ref.equals(sorted(bruteWithDedup(c[i], t[i])))) throw new AssertionError("brute case " + i);
            if (!ref.equals(sorted(dp(c[i], t[i])))) throw new AssertionError("dp case " + i);
        }
        System.out.println("LC 39: all approaches passed");
    }
}
