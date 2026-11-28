package com.kv.google3months;

import java.util.Arrays;
import java.util.Random;

/**
 * =====================================================================================
 * Q100 | LeetCode 912 - Sort an Array   [Medium]
 * Topics: Array, Divide and Conquer, Sorting, Heap, Merge Sort, Counting Sort
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 912 - Sort an Array)
 *   https://leetcode.com/problems/sort-an-array/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an array of integers nums, sort the array in ascending order and return it.
 *
 *   You must solve the problem without using any built-in functions in O(nlog(n)) time complexity and with the smallest
 *   space complexity possible.
 *
 *   Example 1:
 *
 *   Input: nums = [5,2,3,1]
 *   Output: [1,2,3,5]
 *   Explanation: After sorting the array, the positions of some numbers are not changed (for example, 2 and 3), while the
 *   positions of other numbers are changed (for example, 1 and 5).
 *
 *   Example 2:
 *
 *   Input: nums = [5,1,1,2,0,0]
 *   Output: [0,0,1,1,2,5]
 *   Explanation: Note that the values of nums are not necessarily unique.
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 5 * 10^4
 *   - -5 * 10^4 <= nums[i] <= 5 * 10^4
 *
 * PROBLEM
 *   Sort an integer array in ascending order WITHOUT built-in sort, in O(n log n) time and with the
 *   smallest space you can. (n up to 5*10^4, values in [-5*10^4, 5*10^4].)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- know the standard O(n log n) menu and its trade-offs
 *   merge sort   : stable, O(n log n) ALWAYS, O(n) extra space      (divide, sort halves, merge)
 *   quicksort    : in place, O(n log n) average, O(n^2) worst        (partition around a pivot; random pivot
 *                  + 3-way partition for duplicates)
 *   heap sort    : in place, O(n log n) always, not stable, poor cache behaviour
 *   counting sort: O(n + range) - beats comparison sorts when the VALUE RANGE is small (here 10^5)
 *   (insertion / bubble / selection sort are O(n^2): baselines only.)
 *
 * STEP 2: EDGE CASES
 *   - empty / single element ; already sorted ; reverse sorted ; all equal (quicksort O(n^2) with a naive
 *     Lomuto partition) ; negative numbers (offset in counting sort) ; duplicates
 *   - merge: use `<=` for stability ; mid = lo + (hi - lo) / 2
 */
public class Q100_LC0912_SortAnArray {

    // APPROACH 1: Insertion sort (baseline).
    // Time O(n^2)   Space O(1)
    static int[] insertionSort(int[] in) {
        int[] a = in.clone();
        for (int i = 1; i < a.length; i++) {
            int key = a[i], j = i - 1;
            while (j >= 0 && a[j] > key) { a[j + 1] = a[j]; j--; }
            a[j + 1] = key;
        }
        return a;
    }

    // APPROACH 2: Merge sort (top-down, stable).
    // Time O(n log n)   Space O(n)
    static int[] mergeSort(int[] in) {
        int[] a = in.clone();
        sortRange(a, new int[a.length], 0, a.length - 1);
        return a;
    }

    private static void sortRange(int[] a, int[] tmp, int lo, int hi) {
        if (lo >= hi) return;
        int mid = lo + (hi - lo) / 2;
        sortRange(a, tmp, lo, mid);
        sortRange(a, tmp, mid + 1, hi);
        int i = lo, j = mid + 1, k = lo;
        while (i <= mid && j <= hi) tmp[k++] = a[i] <= a[j] ? a[i++] : a[j++];      // `<=` keeps it stable
        while (i <= mid) tmp[k++] = a[i++];
        while (j <= hi) tmp[k++] = a[j++];
        System.arraycopy(tmp, lo, a, lo, hi - lo + 1);
    }

    // APPROACH 3: Quicksort - random pivot + 3-way (Dutch national flag) partition.
    // Time O(n log n) expected, handles many duplicates   Space O(log n) expected
    static int[] quickSort(int[] in) {
        int[] a = in.clone();
        quick(a, 0, a.length - 1, new Random());
        return a;
    }

    private static void quick(int[] a, int lo, int hi, Random rnd) {
        while (lo < hi) {
            int pivot = a[lo + rnd.nextInt(hi - lo + 1)], lt = lo, gt = hi, i = lo;
            while (i <= gt) {
                if (a[i] < pivot) swap(a, lt++, i++);
                else if (a[i] > pivot) swap(a, i, gt--);
                else i++;
            }
            if (lt - lo < hi - gt) { quick(a, lo, lt - 1, rnd); lo = gt + 1; }      // recurse on the smaller part
            else { quick(a, gt + 1, hi, rnd); hi = lt - 1; }                        // (keeps stack depth O(log n))
        }
    }

    // APPROACH 4: Heap sort (in place, O(1) extra space, worst case O(n log n)).
    // Time O(n log n)   Space O(1)
    static int[] heapSort(int[] in) {
        int[] a = in.clone();
        int n = a.length;
        for (int i = n / 2 - 1; i >= 0; i--) siftDown(a, i, n);                    // build max-heap in O(n)
        for (int end = n - 1; end > 0; end--) { swap(a, 0, end); siftDown(a, 0, end); }
        return a;
    }

    private static void siftDown(int[] a, int i, int size) {
        while (true) {
            int l = 2 * i + 1, r = l + 1, big = i;
            if (l < size && a[l] > a[big]) big = l;
            if (r < size && a[r] > a[big]) big = r;
            if (big == i) return;
            swap(a, i, big);
            i = big;
        }
    }

    // APPROACH 5 (OPTIMAL for this constraint set): Counting sort - values in a small known range.
    // Time O(n + range)   Space O(range)
    static int[] countingSort(int[] in) {
        if (in.length == 0) return new int[0];
        int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
        for (int x : in) { min = Math.min(min, x); max = Math.max(max, x); }
        int[] cnt = new int[max - min + 1];
        for (int x : in) cnt[x - min]++;
        int[] out = new int[in.length];
        int k = 0;
        for (int v = 0; v < cnt.length; v++) while (cnt[v]-- > 0) out[k++] = v + min;
        return out;
    }

    private static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    /*
     * TIPS & TRICKS
     *  - Choose by constraints: guaranteed O(n log n) + stability -> merge sort; in place + fast average ->
     *    quicksort (random pivot, 3-way for duplicates); in place + worst-case guarantee -> heap sort;
     *    small value range -> counting / radix / bucket sort.
     *  - Merge sort also counts INVERSIONS during the merge (315, 493, 327, 775) - the most reusable idea.
     *  - Quickselect = quicksort recursing into one side (215, 347).
     *  - Java: Arrays.sort(int[]) is dual-pivot quicksort; objects use TimSort (stable).
     *  - Related: 148 Sort List, 75 Sort Colors (3-way partition), 164 Maximum Gap, 215, 252, 315, 493.
     */

    public static void main(String[] args) {
        Random rnd = new Random(123);
        for (int round = 0; round < 300; round++) {
            int n = round < 5 ? round : rnd.nextInt(200);
            int bound = 1 + rnd.nextInt(100);
            int[] a = new int[n];
            for (int i = 0; i < n; i++) a[i] = rnd.nextInt(2 * bound + 1) - bound;                 // negatives + duplicates
            int[] e = a.clone();
            Arrays.sort(e);
            ck("insertionSort", e, insertionSort(a));
            ck("mergeSort", e, mergeSort(a));
            ck("quickSort", e, quickSort(a));
            ck("heapSort", e, heapSort(a));
            ck("countingSort", e, countingSort(a));
        }
        int[] big = new int[50000];                                                                // the real constraint size
        for (int i = 0; i < big.length; i++) big[i] = rnd.nextInt(100001) - 50000;
        int[] e = big.clone();
        Arrays.sort(e);
        ck("mergeSort big", e, mergeSort(big));
        ck("quickSort big", e, quickSort(big));
        ck("heapSort big", e, heapSort(big));
        ck("countingSort big", e, countingSort(big));
        int[] same = new int[50000];                                                               // all equal: quicksort stress
        Arrays.fill(same, 7);
        ck("quickSort equal", same, quickSort(same));
        System.out.println("LC 912: all approaches passed");
    }

    private static void ck(String n, int[] e, int[] g) { if (!Arrays.equals(e, g)) throw new AssertionError(n + " produced a wrong order"); }
}
