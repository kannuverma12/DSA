package com.kv.roadmaptracker.d01_arr_hashmap;

// ROADMAP: Day 1 · Arrays, hashing, prefix sums, two pointers · Core 9 of 10

/**
 * =====================================================================================
 * Q022 | LeetCode 11 - Container With Most Water   [Medium]
 * Topics: Array, Two Pointers, Greedy
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 11 - Container With Most Water)
 *   https://leetcode.com/problems/container-with-most-water/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an integer array height of length n. There are n vertical lines drawn such that the two endpoints of the
 *   i^th line are (i, 0) and (i, height[i]).
 *
 *   Find two lines that together with the x-axis form a container, such that the container contains the most water.
 *
 *   Return the maximum amount of water a container can store.
 *
 *   Notice that you may not slant the container.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: height = [1,8,6,2,5,4,8,3,7]
 *   Output: 49
 *   Explanation: The above vertical lines are represented by array [1,8,6,2,5,4,8,3,7]. In this case, the max area of
 *   water (blue section) the container can contain is 49.
 *
 *   Example 2:
 *
 *   Input: height = [1,1]
 *   Output: 1
 *
 *   Constraints:
 *
 *   - n == height.length
 *   - 2 <= n <= 10^5
 *   - 0 <= height[i] <= 10^4
 *
 * PROBLEM
 *   height[i] are vertical lines at x = i. Pick two lines forming a container; maximise water:
 *   area = (j - i) * min(height[i], height[j]).      [1,8,6,2,5,4,8,3,7] -> 49
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   Start with the WIDEST container (l=0, r=n-1). Shrinking width can only help if the height
 *   (limited by the SHORTER wall) increases. So move the pointer at the shorter wall inward;
 *   moving the taller one can never improve (width shrinks, min height stays <= the short wall).
 *   This "discard the dominated choice" argument makes the greedy two-pointer sweep correct.
 *
 * STEP 2: EDGE CASES
 *   - two lines only; equal heights (move either); zeros
 *   - strictly increasing / decreasing
 *   - the area can exceed int for big inputs -> long (here 1e4 * 1e5 fits int, but be careful)
 */
public class C09_LC0011_ContainerWithMostWater {

    // APPROACH 1: Brute force over all pairs.
    // Time O(n^2)   Space O(1)
    static long bruteForce(int[] h) {
        long best = 0;
        for (int i = 0; i < h.length; i++)
            for (int j = i + 1; j < h.length; j++)
                best = Math.max(best, (long) (j - i) * Math.min(h[i], h[j]));
        return best;
    }

    // APPROACH 2 (OPTIMAL): Two pointers, always advance the shorter side.
    // Time O(n)   Space O(1)
    static long twoPointers(int[] h) {
        int l = 0, r = h.length - 1;
        long best = 0;
        while (l < r) {
            best = Math.max(best, (long) (r - l) * Math.min(h[l], h[r]));
            if (h[l] < h[r]) l++; else r--;
        }
        return best;
    }

    // APPROACH 3: Two pointers + skip lines that are not taller than the one just evaluated.
    // Same O(n) worst case but faster in practice.
    static long twoPointersSkipping(int[] h) {
        int l = 0, r = h.length - 1;
        long best = 0;
        while (l < r) {
            int lh = h[l], rh = h[r];
            best = Math.max(best, (long) (r - l) * Math.min(lh, rh));
            if (lh < rh) { while (l < r && h[l] <= lh) l++; }
            else         { while (l < r && h[r] <= rh) r--; }
        }
        return best;
    }

    /*
     * TIPS & TRICKS
     *  - "Maximise f(i, j) over pairs where f depends on distance and min" => two pointers from the
     *    ends; move the limiting side. Prove it by showing the other move is dominated.
     *  - Compare with 42 Trapping Rain Water: there pointers move by the smaller max; here by the
     *    smaller current height.
     *  - Related: 167 Two Sum II, 15 3Sum, 1793, 84 Largest Rectangle in Histogram.
     */

    public static void main(String[] args) {
        int[][] a = {{1, 8, 6, 2, 5, 4, 8, 3, 7}, {1, 1}, {4, 3, 2, 1, 4}, {1, 2, 1}, {0, 0}, {2, 3, 4, 5, 18, 17, 6}, {1, 2, 3, 4, 5}};
        long[] e = {49, 1, 16, 2, 0, 17, 6};
        for (int i = 0; i < a.length; i++) {
            ck("bruteForce", e[i], bruteForce(a[i]));
            ck("twoPointers", e[i], twoPointers(a[i]));
            ck("skipping", e[i], twoPointersSkipping(a[i]));
        }
        System.out.println("LC 11: all approaches passed");
    }

    private static void ck(String n, long e, long g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
