package com.kv.roadmaptracker.d02_slidingwindow_binsearch;

// ROADMAP: Day 2 · Sliding window, binary search · Stretch 1 of 1

import java.util.Arrays;

/**
 * =====================================================================================
 * LeetCode 4 - Median of Two Sorted Arrays   [Hard]
 * Topics: Array, Binary Search, Divide and Conquer
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 4 - Median of Two Sorted Arrays)
 *   https://leetcode.com/problems/median-of-two-sorted-arrays/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given two sorted arrays nums1 and nums2 of size m and n respectively, return the median of the two sorted arrays.
 *
 *   The overall run time complexity should be O(log (m+n)).
 *
 *   Example 1:
 *
 *   Input: nums1 = [1,3], nums2 = [2]
 *   Output: 2.00000
 *   Explanation: merged array = [1,2,3] and median is 2.
 *
 *   Example 2:
 *
 *   Input: nums1 = [1,2], nums2 = [3,4]
 *   Output: 2.50000
 *   Explanation: merged array = [1,2,3,4] and median is (2 + 3) / 2 = 2.5.
 *
 *   Constraints:
 *
 *   - nums1.length == m
 *   - nums2.length == n
 *   - 0 <= m <= 1000
 *   - 0 <= n <= 1000
 *   - 1 <= m + n <= 2000
 *   - -10^6 <= nums1[i], nums2[i] <= 10^6
 *
 * PROBLEM
 *   Two sorted arrays nums1 (size m) and nums2 (size n). Return the median of the merged
 *   array in O(log(m+n)).      [1,3],[2] -> 2.0        [1,2],[3,4] -> 2.5
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   "Sorted" + "log time" => binary search. But on WHAT? Not on values - on a PARTITION.
 *   A median splits all elements into a LEFT half and a RIGHT half of equal size (left has the
 *   extra one when total is odd) such that  max(left) <= min(right).
 *   If we take i elements from A and j = half - i elements from B for the left half, the split
 *   is valid iff   A[i-1] <= B[j]   and   B[j-1] <= A[i].
 *   Binary-search i over the SHORTER array; j follows automatically.
 *
 * STEP 2: EDGE CASES
 *   - one array empty
 *   - total length odd vs even
 *   - partition at the very edges (i=0 / i=m): use -INF / +INF sentinels
 *   - ALWAYS binary search the shorter array (keeps j in range and gives log(min(m,n)))
 *   - duplicates / all elements of A smaller than all of B
 *   - overflow: use long or doubles when averaging
 */
public class S01_LC0004_MedianOfTwoSortedArrays {

    // APPROACH 1: Merge both arrays then take the middle.
    // Time O(m+n)   Space O(m+n)
    static double mergeAndPick(int[] a, int[] b) {
        int[] all = new int[a.length + b.length];
        System.arraycopy(a, 0, all, 0, a.length);
        System.arraycopy(b, 0, all, a.length, b.length);
        Arrays.sort(all);                                   // (a real merge would be O(m+n))
        int n = all.length;
        return n % 2 == 1 ? all[n / 2] : (all[n / 2 - 1] + (double) all[n / 2]) / 2.0;
    }

    // APPROACH 2: Walk with two pointers only up to the median (no extra array).
    // Time O(m+n)   Space O(1)
    static double twoPointerWalk(int[] a, int[] b) {
        int total = a.length + b.length, i = 0, j = 0, prev = 0, cur = 0;
        for (int step = 0; step <= total / 2; step++) {
            prev = cur;
            if (i < a.length && (j >= b.length || a[i] <= b[j])) cur = a[i++];
            else cur = b[j++];
        }
        return total % 2 == 1 ? cur : (prev + (double) cur) / 2.0;
    }

    // APPROACH 3 (OPTIMAL): Binary search on the partition of the shorter array.
    // Time O(log(min(m, n)))   Space O(1)
    static double binarySearchPartition(int[] a, int[] b) {
        if (a.length > b.length) return binarySearchPartition(b, a);   // make `a` the shorter
        int m = a.length, n = b.length, half = (m + n + 1) / 2;       // left size (extra on left if odd)
        int lo = 0, hi = m;
        while (lo <= hi) {
            int i = lo + (hi - lo) / 2, j = half - i;
            int aLeft  = i == 0 ? Integer.MIN_VALUE : a[i - 1];
            int aRight = i == m ? Integer.MAX_VALUE : a[i];
            int bLeft  = j == 0 ? Integer.MIN_VALUE : b[j - 1];
            int bRight = j == n ? Integer.MAX_VALUE : b[j];
            if (aLeft <= bRight && bLeft <= aRight) {                   // valid partition
                if ((m + n) % 2 == 1) return Math.max(aLeft, bLeft);
                return (Math.max(aLeft, bLeft) + (double) Math.min(aRight, bRight)) / 2.0;
            } else if (aLeft > bRight) hi = i - 1;                      // took too many from A
            else lo = i + 1;                                            // took too few from A
        }
        throw new IllegalArgumentException("inputs must be sorted");
    }

    // APPROACH 4: Generalised "k-th smallest of two sorted arrays" by discarding k/2 each round.
    // Compare a[k/2-1] and b[k/2-1]; the smaller one's first k/2 elements can never be the k-th.
    // Time O(log(m+n))   Space O(1) iterative
    static double kthElement(int[] a, int[] b) {
        int total = a.length + b.length;
        if (total % 2 == 1) return kth(a, b, total / 2 + 1);
        return (kth(a, b, total / 2) + (double) kth(a, b, total / 2 + 1)) / 2.0;
    }

    private static int kth(int[] a, int[] b, int k) {
        int i = 0, j = 0;
        while (true) {
            if (i == a.length) return b[j + k - 1];
            if (j == b.length) return a[i + k - 1];
            if (k == 1) return Math.min(a[i], b[j]);
            int half = k / 2;
            int ni = Math.min(i + half, a.length) - 1, nj = Math.min(j + half, b.length) - 1;
            if (a[ni] <= b[nj]) { k -= ni - i + 1; i = ni + 1; }
            else                { k -= nj - j + 1; j = nj + 1; }
        }
    }

    /*
     * TIPS & TRICKS
     *  - "Median / k-th of two sorted things in log" => binary search the CUT, not the value.
     *  - Left-half size = (m+n+1)/2 handles odd and even with one formula.
     *  - Sentinels (+/- INF) remove all edge-case ifs.
     *  - Always swap so you search the shorter array.
     *  - Related: 215 Kth Largest, 719 K-th Smallest Pair Distance, 378 K-th in sorted matrix,
     *    295 Find Median from Data Stream (two heaps).
     */

    public static void main(String[] args) {
        int[][][] t = {{{1, 3}, {2}}, {{1, 2}, {3, 4}}, {{}, {1}}, {{2}, {}}, {{0, 0}, {0, 0}}, {{1, 2, 3, 4, 5}, {6, 7, 8}},
            {{-5, 3, 6, 12, 15}, {-12, -10, -6, -3, 4, 10}}, {{1, 1, 1}, {1, 1}}};
        double[] e = {2.0, 2.5, 1.0, 2.0, 0.0, 4.5, 3.0, 1.0};
        for (int i = 0; i < t.length; i++) {
            ck("merge", e[i], mergeAndPick(t[i][0], t[i][1]));
            ck("walk", e[i], twoPointerWalk(t[i][0], t[i][1]));
            ck("partition", e[i], binarySearchPartition(t[i][0], t[i][1]));
            ck("kth", e[i], kthElement(t[i][0], t[i][1]));
        }
        System.out.println("LC 4: all approaches passed");
    }

    private static void ck(String n, double e, double g) { if (Math.abs(e - g) > 1e-9) throw new AssertionError(n + " expected " + e + " got " + g); }
}
