package com.kv.roadmaptracker.d12_greedy_bits_math;

// ROADMAP: Day 12 · Greedy, bits, math, matrix · Stretch 7 of 12

import java.util.Arrays;

/**
 * =====================================================================================
 * Q060 | LeetCode 189 - Rotate Array   [Medium]
 * Topics: Array, Math, Two Pointers
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 189 - Rotate Array)
 *   https://leetcode.com/problems/rotate-array/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an integer array nums, rotate the array to the right by k steps, where k is non-negative.
 *
 *   Example 1:
 *
 *   Input: nums = [1,2,3,4,5,6,7], k = 3
 *   Output: [5,6,7,1,2,3,4]
 *   Explanation:
 *   rotate 1 steps to the right: [7,1,2,3,4,5,6]
 *   rotate 2 steps to the right: [6,7,1,2,3,4,5]
 *   rotate 3 steps to the right: [5,6,7,1,2,3,4]
 *
 *   Example 2:
 *
 *   Input: nums = [-1,-100,3,99], k = 2
 *   Output: [3,99,-1,-100]
 *   Explanation:
 *   rotate 1 steps to the right: [99,-1,-100,3]
 *   rotate 2 steps to the right: [3,99,-1,-100]
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 10^5
 *   - -2^31 <= nums[i] <= 2^31 - 1
 *   - 0 <= k <= 10^5
 *
 *   Follow up:
 *
 *   - Try to come up with as many solutions as you can. There are at least three different ways to solve this problem.
 *   - Could you do it in-place with O(1) extra space?
 *
 * PROBLEM
 *   Rotate nums to the RIGHT by k steps, in place if possible.   [1,2,3,4,5,6,7], k=3 -> [5,6,7,1,2,3,4]
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   Rotation = index remapping: the element at i moves to (i + k) mod n. First normalise k = k % n
 *   (k can exceed n; k % n == 0 means no change).
 *   Four classic solutions: extra array / repeated single rotations / CYCLIC REPLACEMENTS (juggling) /
 *   the THREE REVERSALS trick:  reverse(all), reverse(first k), reverse(last n-k).
 *
 * STEP 2: EDGE CASES
 *   - k = 0, k = n, k > n ; n = 1 ; negative k does not occur
 *   - cyclic replacement: when gcd(n, k) > 1 there are several cycles - start a new cycle after each
 *     returns to its start (count moves until n elements are placed)
 */
public class S07_LC0189_RotateArray {

    // APPROACH 1: Rotate by one, k times.
    // Time O(n * k)   Space O(1)
    static void rotateOneByOne(int[] a, int k) {
        int n = a.length;
        k %= n;
        for (int s = 0; s < k; s++) {
            int last = a[n - 1];
            for (int i = n - 1; i > 0; i--) a[i] = a[i - 1];
            a[0] = last;
        }
    }

    // APPROACH 2: Extra array, place each element at (i + k) % n.
    // Time O(n)   Space O(n)
    static void extraArray(int[] a, int k) {
        int n = a.length;
        int[] b = new int[n];
        for (int i = 0; i < n; i++) b[(i + k) % n] = a[i];
        System.arraycopy(b, 0, a, 0, n);
    }

    // APPROACH 3: Cyclic replacements (juggling) - move every element straight to its destination.
    // Time O(n)   Space O(1)
    static void cyclicReplacements(int[] a, int k) {
        int n = a.length, count = 0;
        k %= n;
        for (int start = 0; count < n; start++) {
            int cur = start, prev = a[start];
            do {
                int next = (cur + k) % n;
                int tmp = a[next];
                a[next] = prev;
                prev = tmp;
                cur = next;
                count++;
            } while (start != cur);
        }
    }

    // APPROACH 4 (OPTIMAL, easiest): Three reversals.
    // [1,2,3,4,5,6,7] -> reverse all: [7,6,5,4,3,2,1] -> reverse first k: [5,6,7,...] -> reverse rest: [5,6,7,1,2,3,4]
    // Time O(n)   Space O(1)
    static void threeReversals(int[] a, int k) {
        int n = a.length;
        k %= n;
        reverse(a, 0, n - 1);
        reverse(a, 0, k - 1);
        reverse(a, k, n - 1);
    }

    private static void reverse(int[] a, int l, int r) {
        while (l < r) { int t = a[l]; a[l++] = a[r]; a[r--] = t; }
    }

    /*
     * TIPS & TRICKS
     *  - ALWAYS k %= n first.
     *  - Rotate right by k = reverse all, then reverse the two blocks. (Rotate left: reverse blocks first.)
     *  - Reversal is the Swiss-army knife for "block swap" in O(1) space.
     *  - Related: 61 Rotate List, 48 Rotate Image, 796 Rotate String, 186 Reverse Words II, 151,
     *    189 variants on strings (e.g. left-rotate by k).
     */

    public static void main(String[] args) {
        int[][] in = {{1, 2, 3, 4, 5, 6, 7}, {-1, -100, 3, 99}, {1}, {1, 2}, {1, 2, 3, 4, 5, 6}, {1, 2, 3, 4, 5, 6, 7}, {1, 2, 3}};
        int[] k = {3, 2, 5, 3, 2, 0, 3};
        int[][] e = {{5, 6, 7, 1, 2, 3, 4}, {3, 99, -1, -100}, {1}, {2, 1}, {5, 6, 1, 2, 3, 4}, {1, 2, 3, 4, 5, 6, 7}, {1, 2, 3}};
        for (int i = 0; i < in.length; i++) {
            int[] a = in[i].clone();
            rotateOneByOne(a, k[i]); ck("oneByOne", e[i], a);
            a = in[i].clone(); extraArray(a, k[i]); ck("extraArray", e[i], a);
            a = in[i].clone(); cyclicReplacements(a, k[i]); ck("cyclic", e[i], a);
            a = in[i].clone(); threeReversals(a, k[i]); ck("threeReversals", e[i], a);
        }
        System.out.println("LC 189: all approaches passed");
    }

    private static void ck(String n, int[] e, int[] g) { if (!Arrays.equals(e, g)) throw new AssertionError(n + " expected " + Arrays.toString(e) + " got " + Arrays.toString(g)); }
}
