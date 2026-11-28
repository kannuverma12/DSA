package com.kv.google3months;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * =====================================================================================
 * Q246 | LeetCode 47 - Permutations II   [Medium]
 * Topics: Array, Backtracking, Sorting
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 47 - Permutations II)
 *   https://leetcode.com/problems/permutations-ii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a collection of numbers, nums, that might contain duplicates, return all possible unique permutations in any
 *   order.
 *
 *   Example 1:
 *
 *   Input: nums = [1,1,2]
 *   Output:
 *   [[1,1,2],
 *    [1,2,1],
 *    [2,1,1]]
 *
 *   Example 2:
 *
 *   Input: nums = [1,2,3]
 *   Output: [[1,2,3],[1,3,2],[2,1,3],[2,3,1],[3,1,2],[3,2,1]]
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 8
 *   - -10 <= nums[i] <= 10
 *
 * PROBLEM
 *   nums may contain DUPLICATES. Return all UNIQUE permutations (any order).   [1,1,2] -> [[1,1,2],[1,2,1],[2,1,1]]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- Q238 Permutations + the "skip equal siblings" rule from Q178 / Q213
 *   Sort, then in the `used[]` backtracking skip a value that equals its LEFT neighbour when that neighbour is NOT used in the
 *   current path:   if (i > 0 && a[i] == a[i-1] && !used[i-1]) continue;
 *   This forces equal values to be consumed in LEFT-TO-RIGHT order, so each distinct arrangement is generated exactly once.
 *   Alternative that makes the rule unnecessary: backtrack over a FREQUENCY MAP of distinct values (choose a VALUE with count > 0 for
 *   the next slot) - duplicates cannot occur by construction.
 *
 * STEP 2: EDGE CASES
 *   - all elements equal -> exactly one permutation ; all distinct -> n! (same as Q238)
 *   - the condition is `!used[i-1]` (NOT `used[i-1]`): the wrong polarity silently loses permutations
 *   - input must be SORTED for the neighbour check to work
 *   - result count = n! / (c1! * c2! * ...)
 */
public class Q246_LC0047_PermutationsII {

    // APPROACH 1: Generate ALL n! permutations (swap-based) and de-duplicate with a Set.
    // Time O(n * n!)   Space O(n * n!)
    static List<List<Integer>> bruteWithSet(int[] nums) {
        Set<List<Integer>> out = new HashSet<>();
        permute(nums.clone(), 0, out);
        return new ArrayList<>(out);
    }

    private static void permute(int[] a, int k, Set<List<Integer>> out) {
        if (k == a.length) { List<Integer> p = new ArrayList<>(); for (int x : a) p.add(x); out.add(p); return; }
        for (int i = k; i < a.length; i++) {
            int t = a[k]; a[k] = a[i]; a[i] = t;
            permute(a, k + 1, out);
            t = a[k]; a[k] = a[i]; a[i] = t;
        }
    }

    // APPROACH 2 (OPTIMAL, canonical): Sort + used[] + skip equal siblings.
    // Time O(n * #unique)   Space O(n)
    static List<List<Integer>> sortedUsed(int[] nums) {
        int[] a = nums.clone();
        Arrays.sort(a);
        List<List<Integer>> res = new ArrayList<>();
        build(a, new boolean[a.length], new ArrayList<>(), res);
        return res;
    }

    private static void build(int[] a, boolean[] used, List<Integer> path, List<List<Integer>> res) {
        if (path.size() == a.length) { res.add(new ArrayList<>(path)); return; }
        for (int i = 0; i < a.length; i++) {
            if (used[i]) continue;
            if (i > 0 && a[i] == a[i - 1] && !used[i - 1]) continue;              // equal siblings must be taken left to right
            used[i] = true;
            path.add(a[i]);
            build(a, used, path, res);
            path.remove(path.size() - 1);
            used[i] = false;
        }
    }

    // APPROACH 3: Backtrack over a frequency map of distinct values (no duplicate rule needed).
    // Time O(n * #unique)   Space O(distinct)
    static List<List<Integer>> frequencyMap(int[] nums) {
        TreeMap<Integer, Integer> freq = new TreeMap<>();
        for (int x : nums) freq.merge(x, 1, Integer::sum);
        List<List<Integer>> res = new ArrayList<>();
        pick(freq, nums.length, new ArrayList<>(), res);
        return res;
    }

    private static void pick(TreeMap<Integer, Integer> freq, int n, List<Integer> path, List<List<Integer>> res) {
        if (path.size() == n) { res.add(new ArrayList<>(path)); return; }
        for (Map.Entry<Integer, Integer> e : freq.entrySet()) {
            if (e.getValue() == 0) continue;
            e.setValue(e.getValue() - 1);
            path.add(e.getKey());
            pick(freq, n, path, res);
            path.remove(path.size() - 1);
            e.setValue(e.getValue() + 1);
        }
    }

    /*
     * TIPS & TRICKS
     *  - Permutations with duplicates: sort + `i > 0 && a[i] == a[i-1] && !used[i-1]` -> skip. Subsets/combinations use
     *    `i > start` instead (Q178, Q213) because they carry a START index, permutations carry `used[]`.
     *  - Or iterate over (value, remaining count) pairs - structurally duplicate-free.
     *  - Count formula: n! / product(count_i!) - use it to sanity-check the size of your output.
     *  - Related: Q238 46, Q055 31 (next permutation produces unique permutations in sorted order), 60, 784, 996, 267.
     */

    public static void main(String[] args) {
        int[][] t = {{1, 1, 2}, {1, 2, 3}, {2, 2, 2}, {1}, {}, {1, 1, 2, 2}, {3, 3, 0, 3}, {1, 2, 2, 3, 3}};
        int[] sizes = {3, 6, 1, 1, 1, 6, 4, 30};
        for (int i = 0; i < t.length; i++) {
            Set<List<Integer>> ref = new HashSet<>(bruteWithSet(t[i]));
            if (ref.size() != sizes[i]) throw new AssertionError("size case " + i + " got " + ref.size());
            List<List<Integer>> a = sortedUsed(t[i]), b = frequencyMap(t[i]);
            if (a.size() != sizes[i] || !new HashSet<>(a).equals(ref)) throw new AssertionError("sortedUsed case " + i);
            if (b.size() != sizes[i] || !new HashSet<>(b).equals(ref)) throw new AssertionError("frequencyMap case " + i);
        }
        System.out.println("LC 47: all approaches passed");
    }
}
