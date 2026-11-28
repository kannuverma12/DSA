package com.kv.roadmaptracker.d08_unionfind_dijkstra;

// ROADMAP: Day 8 · Union-find, Dijkstra, backtracking intro · Core 6 of 8

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * =====================================================================================
 * Q051 | LeetCode 78 - Subsets   [Medium]
 * Topics: Array, Backtracking, Bit Manipulation
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 78 - Subsets)
 *   https://leetcode.com/problems/subsets/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an integer array nums of unique elements, return all possible subsets (the power set).
 *
 *   The solution set must not contain duplicate subsets. Return the solution in any order.
 *
 *   Example 1:
 *
 *   Input: nums = [1,2,3]
 *   Output: [[],[1],[2],[1,2],[3],[1,3],[2,3],[1,2,3]]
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
 *   - All the numbers of nums are unique.
 *
 * PROBLEM
 *   Return all subsets (the power set) of an array of DISTINCT integers. 2^n answers.
 *   [1,2,3] -> [], [1], [2], [1,2], [3], [1,3], [2,3], [1,2,3]
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   Every element has exactly TWO choices: in or out => 2^n leaves. Three equivalent generators:
 *     (a) BACKTRACKING "include / exclude" decision tree
 *     (b) BACKTRACKING "pick next element" (every node of the tree is an answer)
 *     (c) CASCADING: start with [[]]; for each x, copy every existing subset and append x
 *     (d) BITMASK: mask in [0, 2^n); bit i set => nums[i] included
 *   No algorithm can beat O(n * 2^n): that is the output size.
 *
 * STEP 2: EDGE CASES
 *   - empty array -> [[]] (not [])
 *   - single element -> [[], [x]]
 *   - copy the current list before storing it (new ArrayList<>(path)), otherwise all entries alias
 *   - duplicates in input are a DIFFERENT problem (90 Subsets II: sort + skip equal siblings)
 */
public class C06_LC0078_Subsets {

    // APPROACH 1: Backtracking - include / exclude each element.
    // Time O(n * 2^n)   Space O(n) recursion (excluding output)
    static List<List<Integer>> includeExclude(int[] a) {
        List<List<Integer>> res = new ArrayList<>();
        ie(a, 0, new ArrayList<>(), res);
        return res;
    }

    private static void ie(int[] a, int i, List<Integer> path, List<List<Integer>> res) {
        if (i == a.length) { res.add(new ArrayList<>(path)); return; }
        ie(a, i + 1, path, res);                 // exclude
        path.add(a[i]);
        ie(a, i + 1, path, res);                 // include
        path.remove(path.size() - 1);            // undo
    }

    // APPROACH 2 (canonical template): Backtracking with a start index - every node is an answer.
    // Time O(n * 2^n)   Space O(n)
    static List<List<Integer>> startIndexBacktracking(int[] a) {
        List<List<Integer>> res = new ArrayList<>();
        build(a, 0, new ArrayList<>(), res);
        return res;
    }

    private static void build(int[] a, int start, List<Integer> path, List<List<Integer>> res) {
        res.add(new ArrayList<>(path));
        for (int i = start; i < a.length; i++) {
            path.add(a[i]);
            build(a, i + 1, path, res);
            path.remove(path.size() - 1);
        }
    }

    // APPROACH 3: Iterative cascading (no recursion).
    // Time O(n * 2^n)   Space O(1) extra besides output
    static List<List<Integer>> cascading(int[] a) {
        List<List<Integer>> res = new ArrayList<>();
        res.add(new ArrayList<>());
        for (int x : a) {
            int size = res.size();
            for (int i = 0; i < size; i++) {
                List<Integer> next = new ArrayList<>(res.get(i));
                next.add(x);
                res.add(next);
            }
        }
        return res;
    }

    // APPROACH 4: Bitmask enumeration (n <= ~20).
    // Time O(n * 2^n)   Space O(1) extra
    static List<List<Integer>> bitmask(int[] a) {
        List<List<Integer>> res = new ArrayList<>();
        for (int mask = 0; mask < (1 << a.length); mask++) {
            List<Integer> s = new ArrayList<>();
            for (int i = 0; i < a.length; i++) if ((mask >> i & 1) == 1) s.add(a[i]);
            res.add(s);
        }
        return res;
    }

    /*
     * TIPS & TRICKS
     *  - Subsets / power set / combinations => backtracking with `start` index (never go backwards).
     *  - Template to memorise:  res.add(copy(path)); for (i = start..n) { add; recurse(i+1); remove; }
     *  - Bitmask: the i-th bit of the mask chooses element i - great when you need to iterate subsets
     *    inside DP (698, 1125, TSP).
     *  - Duplicates: sort, then `if (i > start && a[i] == a[i-1]) continue;` (90).
     *  - Related: 90, 77 Combinations, 39/40 Combination Sum, 46/47 Permutations, 131, 17, 22, 784.
     */

    private static Set<List<Integer>> asSet(List<List<Integer>> l) {
        Set<List<Integer>> s = new HashSet<>();
        for (List<Integer> x : l) { List<Integer> c = new ArrayList<>(x); java.util.Collections.sort(c); s.add(c); }
        return s;
    }

    public static void main(String[] args) {
        int[][] t = {{1, 2, 3}, {0}, {}, {5, -1}, {1, 2, 3, 4, 5, 6}};
        for (int[] a : t) {
            int size = 1 << a.length;
            Set<List<Integer>> ref = asSet(bitmask(a));
            if (ref.size() != size) throw new AssertionError("bitmask size " + Arrays.toString(a));
            for (List<List<Integer>> r : Arrays.asList(includeExclude(a), startIndexBacktracking(a), cascading(a))) {
                if (r.size() != size || !asSet(r).equals(ref)) throw new AssertionError("mismatch " + Arrays.toString(a));
            }
        }
        System.out.println("LC 78: all approaches passed");
    }
}
