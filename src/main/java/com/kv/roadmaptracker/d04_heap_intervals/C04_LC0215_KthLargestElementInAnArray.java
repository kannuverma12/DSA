package com.kv.roadmaptracker.d04_heap_intervals;

// ROADMAP: Day 4 · Heap, intervals, linked-list basics · Core 4 of 9

import java.util.Arrays;
import java.util.PriorityQueue;
import java.util.Random;

/**
 * =====================================================================================
 * Q047 | LeetCode 215 - Kth Largest Element in an Array   [Medium]
 * Topics: Array, Divide and Conquer, Sorting, Heap, Quickselect
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 215 - Kth Largest Element in an Array)
 *   https://leetcode.com/problems/kth-largest-element-in-an-array/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an integer array nums and an integer k, return the k^th largest element in the array.
 *
 *   Note that it is the k^th largest element in the sorted order, not the k^th distinct element.
 *
 *   Can you solve it without sorting?
 *
 *   Example 1:
 *
 *   Input: nums = [3,2,1,5,6,4], k = 2
 *   Output: 5
 *
 *   Example 2:
 *
 *   Input: nums = [3,2,3,1,2,4,5,5,6], k = 4
 *   Output: 4
 *
 *   Constraints:
 *
 *   - 1 <= k <= nums.length <= 10^5
 *   - -10^4 <= nums[i] <= 10^4
 *
 * PROBLEM
 *   Return the k-th LARGEST element (in sorted order, not the k-th distinct).
 *   [3,2,1,5,6,4], k=2 -> 5        [3,2,3,1,2,4,5,5,6], k=4 -> 4
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   "k-th largest/smallest" => selection problem. Ladder of solutions:
 *     sort                       O(n log n)
 *     min-heap of size k         O(n log k)      (good for streams, 703)
 *     QUICKSELECT                O(n) average    (partition like quicksort, recurse into ONE side)
 *   k-th largest == index (n - k) in ascending order.
 *
 * STEP 2: EDGE CASES
 *   - k = 1 (max) and k = n (min) ; single element
 *   - many duplicates -> plain Lomuto partition degrades to O(n^2): use 3-WAY partition / random pivot
 *   - negative numbers ; sorted / reverse-sorted input (bad pivot choice if pivot is fixed)
 */
public class C04_LC0215_KthLargestElementInAnArray {

    // APPROACH 1: Sort and index.
    // Time O(n log n)   Space O(1) / O(log n)
    static int sorting(int[] a, int k) {
        int[] c = a.clone();
        Arrays.sort(c);
        return c[c.length - k];
    }

    // APPROACH 2: Min-heap holding the k largest seen so far; the root is the answer.
    // Time O(n log k)   Space O(k)
    static int minHeap(int[] a, int k) {
        PriorityQueue<Integer> pq = new PriorityQueue<>();
        for (int x : a) {
            pq.add(x);
            if (pq.size() > k) pq.poll();
        }
        return pq.peek();
    }

    // APPROACH 3 (OPTIMAL average): Quickselect with random pivot and 3-way partition.
    // Time O(n) average, O(n^2) worst (astronomically unlikely)   Space O(1)
    static int quickSelect(int[] a, int k) {
        int[] c = a.clone();
        int target = c.length - k, lo = 0, hi = c.length - 1;
        Random rnd = new Random();
        while (lo < hi) {
            int pivot = c[lo + rnd.nextInt(hi - lo + 1)];
            int lt = lo, gt = hi, i = lo;                 // [lo,lt) < pivot, [lt,i) == pivot, (gt,hi] > pivot
            while (i <= gt) {
                if (c[i] < pivot) swap(c, lt++, i++);
                else if (c[i] > pivot) swap(c, i, gt--);
                else i++;
            }
            if (target < lt) hi = lt - 1;
            else if (target > gt) lo = gt + 1;
            else return c[target];                         // landed inside the "== pivot" block
        }
        return c[lo];
    }

    private static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    // APPROACH 4: Counting array (valid when values lie in a small known range, e.g. [-10^4, 10^4]).
    // Time O(n + range)   Space O(range)
    static int countingSort(int[] a, int k) {
        int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
        for (int x : a) { min = Math.min(min, x); max = Math.max(max, x); }
        int[] cnt = new int[max - min + 1];
        for (int x : a) cnt[x - min]++;
        for (int v = cnt.length - 1; v >= 0; v--) { k -= cnt[v]; if (k <= 0) return v + min; }
        throw new IllegalArgumentException();
    }

    /*
     * TIPS & TRICKS
     *  - k-th largest = min-heap of size k (root = the k-th); k-th smallest = max-heap of size k.
     *  - Quickselect = quicksort that recurses into ONE side. Use random pivots + 3-way partition.
     *  - "Top k" (347, 692, 973) and "k-th" are the same family; streaming => heap.
     *  - Related: 703 Kth Largest in a Stream, 347, 973, 378, 295 Median of Stream, 4, 462.
     */

    public static void main(String[] args) {
        int[][] a = {{3, 2, 1, 5, 6, 4}, {3, 2, 3, 1, 2, 4, 5, 5, 6}, {1}, {-1, -1}, {7, 7, 7, 7, 7}, {5, 4, 3, 2, 1}, {1, 2, 3, 4, 5}, {2, 1}};
        int[] k = {2, 4, 1, 2, 3, 5, 1, 2};
        int[] e = {5, 4, 1, -1, 7, 1, 5, 1};
        for (int i = 0; i < a.length; i++) {
            ck("sorting", e[i], sorting(a[i], k[i]));
            ck("minHeap", e[i], minHeap(a[i], k[i]));
            ck("quickSelect", e[i], quickSelect(a[i], k[i]));
            ck("countingSort", e[i], countingSort(a[i], k[i]));
        }
        System.out.println("LC 215: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
