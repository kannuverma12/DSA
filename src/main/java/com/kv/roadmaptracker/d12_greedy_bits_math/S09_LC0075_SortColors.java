package com.kv.roadmaptracker.d12_greedy_bits_math;

// ROADMAP: Day 12 · Greedy, bits, math, matrix · Stretch 9 of 12

import java.util.Arrays;
import java.util.Random;

/**
 * =====================================================================================
 * Q188 | LeetCode 75 - Sort Colors   [Medium]
 * Topics: Array, Two Pointers, Sorting (Dutch National Flag)
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 75 - Sort Colors)
 *   https://leetcode.com/problems/sort-colors/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an array nums with n objects colored red, white, or blue, sort them in-place so that objects of the same
 *   color are adjacent, with the colors in the order red, white, and blue.
 *
 *   We will use the integers 0, 1, and 2 to represent the color red, white, and blue, respectively.
 *
 *   You must solve this problem without using the library's sort function.
 *
 *   Example 1:
 *
 *   Input: nums = [2,0,2,1,1,0]
 *
 *   Output: [0,0,1,1,2,2]
 *
 *   Explanation:
 *
 *   The array has two 0s, two 1s, and two 2s. Sorting them in-place places all 0s first, then all 1s, then all 2s.
 *
 *   Example 2:
 *
 *   Input: nums = [2,0,1]
 *
 *   Output: [0,1,2]
 *
 *   Explanation:
 *
 *   The array has one each of 0, 1, and 2, arranged in-place in the order 0, 1, 2.
 *
 *   Constraints:
 *
 *   - n == nums.length
 *   - 1 <= n <= 300
 *   - nums[i] is either 0, 1, or 2.
 *
 *   Follow up: Could you come up with a one-pass algorithm using only constant extra space?
 *
 * PROBLEM
 *   nums contains only 0, 1 and 2 (red, white, blue). Sort it IN PLACE so equal colors are adjacent in the order
 *   0, 1, 2 - without the library sort. Follow-up: ONE pass and O(1) extra space.
 *   [2,0,2,1,1,0] -> [0,0,1,1,2,2]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- 3-way partitioning (Dijkstra's DUTCH NATIONAL FLAG)
 *   Maintain three zones with three pointers: [0, low) are 0s, [low, mid) are 1s, (high, n-1] are 2s, and [mid, high]
 *   is UNKNOWN. Look at nums[mid]:
 *       0 -> swap with nums[low], low++, mid++
 *       1 -> mid++
 *       2 -> swap with nums[high], high--   (do NOT advance mid: the swapped-in element is unexamined)
 *   One pass, O(1) space. The same partition is the engine of 3-way quicksort (Q100) and quickselect (Q047).
 *
 * STEP 2: EDGE CASES
 *   - already sorted ; reverse sorted ; all equal ; a single element ; no 1s ; arrays of length 2
 *   - the asymmetry: after swapping with `high` re-check the same mid; after swapping with `low` advance both
 */
public class S09_LC0075_SortColors {

    // APPROACH 1: Counting sort - count 0s, 1s, 2s then overwrite (two passes).
    // Time O(n)   Space O(1)
    static void countingSort(int[] a) {
        int[] cnt = new int[3];
        for (int x : a) cnt[x]++;
        int k = 0;
        for (int v = 0; v < 3; v++) while (cnt[v]-- > 0) a[k++] = v;
    }

    // APPROACH 2: Two-pointer partition done twice (first move the 0s to the front, then the 1s).
    // Time O(n) (two passes)   Space O(1)
    static void twoPartitions(int[] a) {
        int zero = 0;
        for (int i = 0; i < a.length; i++) if (a[i] == 0) swap(a, zero++, i);
        int one = zero;
        for (int i = zero; i < a.length; i++) if (a[i] == 1) swap(a, one++, i);
    }

    // APPROACH 3 (OPTIMAL): Dutch national flag - single pass, three pointers.
    // Time O(n)   Space O(1)
    static void dutchFlag(int[] a) {
        int low = 0, mid = 0, high = a.length - 1;
        while (mid <= high) {
            if (a[mid] == 0) swap(a, low++, mid++);
            else if (a[mid] == 1) mid++;
            else swap(a, mid, high--);                            // do not advance mid: the swapped-in value is unexamined
        }
    }

    private static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    /*
     * TIPS & TRICKS
     *  - Few distinct keys (here 3) => counting sort or a partition scheme beats comparison sorting.
     *  - Dutch flag invariant: [0..low) = 0, [low..mid) = 1, (high..end] = 2. Memorise the three cases and WHICH
     *    pointer advances (the asymmetry at the 2-case is the usual bug).
     *  - Same partition scheme: 3-way quicksort with duplicates (Q100 912), 215 quickselect (Q047), 324 Wiggle Sort II,
     *    905 Sort Array By Parity (two pointers), 922, 283 Move Zeroes.
     *  - Related: 148, 164 (Q116), 451 (Q186), 561.
     */

    public static void main(String[] args) {
        int[][] t = {{2, 0, 2, 1, 1, 0}, {2, 0, 1}, {0}, {1, 1, 1}, {2, 2, 1, 0, 0}, {0, 1, 2}, {2, 1, 0}, {1, 0}, {2, 2}};
        for (int[] a : t) {
            int[] e = a.clone();
            Arrays.sort(e);
            int[] x = a.clone(), y = a.clone(), z = a.clone();
            countingSort(x); twoPartitions(y); dutchFlag(z);
            ck("countingSort", e, x); ck("twoPartitions", e, y); ck("dutchFlag", e, z);
        }
        Random rnd = new Random(2);
        for (int it = 0; it < 2000; it++) {
            int[] a = new int[rnd.nextInt(15)];
            for (int i = 0; i < a.length; i++) a[i] = rnd.nextInt(3);
            int[] e = a.clone();
            Arrays.sort(e);
            int[] z = a.clone();
            dutchFlag(z);
            ck("random dutchFlag", e, z);
        }
        System.out.println("LC 75: all approaches passed");
    }

    private static void ck(String n, int[] e, int[] g) { if (!Arrays.equals(e, g)) throw new AssertionError(n + " expected " + Arrays.toString(e) + " got " + Arrays.toString(g)); }
}
