package com.kv.roadmaptracker.d08_unionfind_dijkstra;

// ROADMAP: Day 8 · Union-find, Dijkstra, backtracking intro · Core 8 of 8

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * =====================================================================================
 * Q238 | LeetCode 46 - Permutations   [Medium]
 * Topics: Array, Backtracking
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 46 - Permutations)
 *   https://leetcode.com/problems/permutations/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an array nums of distinct integers, return all the possible permutations. You can return the answer in any
 *   order.
 *
 *   Example 1:
 *
 *   Input: nums = [1,2,3]
 *   Output: [[1,2,3],[1,3,2],[2,1,3],[2,3,1],[3,1,2],[3,2,1]]
 *
 *   Example 2:
 *
 *   Input: nums = [0,1]
 *   Output: [[0,1],[1,0]]
 *
 *   Example 3:
 *
 *   Input: nums = [1]
 *   Output: [[1]]
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 6
 *   - -10 <= nums[i] <= 10
 *   - All the integers of nums are unique.
 *
 * PROBLEM
 *   Return all permutations of an array of DISTINCT integers (any order).   [1,2,3] -> 6 permutations
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the backtracking template with a "used" state (cousin of Q051 subsets, Q158 combination sum)
 *   Position by position choose WHICH unused element goes next:
 *     - `used[]` array  : at each level loop over all elements, skip used ones, mark, recurse, unmark
 *     - SWAP in place   : at level k swap nums[k] with nums[i] (i >= k), recurse on k + 1, swap back - no extra array
 *   There are n! answers, so Omega(n * n!) time is unavoidable (copy of each answer).
 *   Iterative alternative: repeatedly apply the next-permutation algorithm (Q055 31) starting from the sorted array.
 *   With DUPLICATES (47 Permutations II) sort and skip `i > 0 && a[i] == a[i-1] && !used[i-1]`.
 *
 * STEP 2: EDGE CASES
 *   - n = 1 -> [[x]] ; empty input -> [[]] ; n up to 6 (720 results)
 *   - copy the working list/array when recording a result
 *   - undo every choice (unmark / swap back)
 */
public class C08_LC0046_Permutations {

    // APPROACH 1: Backtracking with a `used` array and a path list.
    // Time O(n * n!)   Space O(n) + output
    static List<List<Integer>> usedArray(int[] nums) {
        List<List<Integer>> res = new ArrayList<>();
        build(nums, new boolean[nums.length], new ArrayList<>(), res);
        return res;
    }

    private static void build(int[] nums, boolean[] used, List<Integer> path, List<List<Integer>> res) {
        if (path.size() == nums.length) { res.add(new ArrayList<>(path)); return; }
        for (int i = 0; i < nums.length; i++) {
            if (used[i]) continue;
            used[i] = true;
            path.add(nums[i]);
            build(nums, used, path, res);
            path.remove(path.size() - 1);
            used[i] = false;
        }
    }

    // APPROACH 2 (OPTIMAL space): In-place swapping.
    // Time O(n * n!)   Space O(n) recursion + output
    static List<List<Integer>> swapping(int[] nums) {
        List<List<Integer>> res = new ArrayList<>();
        permute(nums.clone(), 0, res);
        return res;
    }

    private static void permute(int[] a, int k, List<List<Integer>> res) {
        if (k == a.length) { List<Integer> p = new ArrayList<>(); for (int x : a) p.add(x); res.add(p); return; }
        for (int i = k; i < a.length; i++) {
            swap(a, k, i);
            permute(a, k + 1, res);
            swap(a, k, i);
        }
    }

    private static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    // APPROACH 3: Iterative - insert the next element into every position of every existing permutation.
    // Time O(n * n!)   Space O(n * n!)
    static List<List<Integer>> insertion(int[] nums) {
        List<List<Integer>> res = new ArrayList<>();
        res.add(new ArrayList<>());
        for (int x : nums) {
            List<List<Integer>> next = new ArrayList<>();
            for (List<Integer> p : res)
                for (int pos = 0; pos <= p.size(); pos++) { List<Integer> q = new ArrayList<>(p); q.add(pos, x); next.add(q); }
            res = next;
        }
        return res;
    }

    // APPROACH 4: Lexicographic generation with the next-permutation algorithm (see Q055). Output is in sorted order.
    // Time O(n * n!)   Space O(1) besides the output
    static List<List<Integer>> nextPermutationLoop(int[] nums) {
        int[] a = nums.clone();
        Arrays.sort(a);
        List<List<Integer>> res = new ArrayList<>();
        while (true) {
            List<Integer> p = new ArrayList<>();
            for (int x : a) p.add(x);
            res.add(p);
            int i = a.length - 2;
            while (i >= 0 && a[i] >= a[i + 1]) i--;
            if (i < 0) break;
            int j = a.length - 1;
            while (a[j] <= a[i]) j--;
            swap(a, i, j);
            for (int l = i + 1, r = a.length - 1; l < r; l++, r--) swap(a, l, r);
        }
        return res;
    }

    /*
     * TIPS & TRICKS
     *  - Permutation backtracking: choose an UNUSED element for the next position (used[] or swap with the unfixed suffix).
     *  - Subsets/combinations use a START index (never go back); permutations restart from 0 with a `used` guard.
     *  - Swap version: swap(k, i) -> recurse(k + 1) -> swap(k, i) back. It generates permutations without extra memory.
     *  - Duplicates (47): sort + skip equal siblings that are not "in use". k-permutations (P(n, k)): stop at depth k.
     *  - Related: Q055 31 Next Permutation, 47, 60 Permutation Sequence (factorial base), Q051 78, Q158 39, 784, 996.
     */

    public static void main(String[] args) {
        int[][] t = {{1, 2, 3}, {0, 1}, {1}, {}, {1, 2, 3, 4}, {5, 6, 7, 8, 9, 10}};
        int[] counts = {6, 2, 1, 1, 24, 720};
        for (int i = 0; i < t.length; i++) {
            Set<List<Integer>> a = new HashSet<>(usedArray(t[i]));
            if (a.size() != counts[i]) throw new AssertionError("size case " + i);
            for (List<List<Integer>> r : Arrays.asList(usedArray(t[i]), swapping(t[i]), insertion(t[i]), nextPermutationLoop(t[i])))
                if (r.size() != counts[i] || !new HashSet<>(r).equals(a)) throw new AssertionError("approach mismatch, case " + i);
        }
        if (!nextPermutationLoop(new int[] {3, 1, 2}).toString().equals("[[1, 2, 3], [1, 3, 2], [2, 1, 3], [2, 3, 1], [3, 1, 2], [3, 2, 1]]")) throw new AssertionError("lexicographic order");
        System.out.println("LC 46: all approaches passed");
    }
}
