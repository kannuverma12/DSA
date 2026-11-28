package com.kv.roadmaptracker.d04_heap_intervals;

// ROADMAP: Day 4 · Heap, intervals, linked-list basics · Core 3 of 9

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Random;

/**
 * =====================================================================================
 * LeetCode 347 - Top K Frequent Elements   [Medium]
 * Topics: Array, Hash Table, Heap, Bucket Sort, Quickselect
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 347 - Top K Frequent Elements)
 *   https://leetcode.com/problems/top-k-frequent-elements/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an integer array nums and an integer k, return the k most frequent elements. You may return the answer in any
 *   order.
 *
 *   Example 1:
 *
 *   Input: nums = [1,1,1,2,2,3], k = 2
 *
 *   Output: [1,2]
 *
 *   Example 2:
 *
 *   Input: nums = [1], k = 1
 *
 *   Output: [1]
 *
 *   Example 3:
 *
 *   Input: nums = [1,2,1,2,1,2,3,1,3,2], k = 2
 *
 *   Output: [1,2]
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 10^5
 *   - -10^4 <= nums[i] <= 10^4
 *   - k is in the range [1, the number of unique elements in the array].
 *   - It is guaranteed that the answer is unique.
 *
 *   Follow up: Your algorithm's time complexity must be better than O(n log n), where n is the array's size.
 *
 * PROBLEM
 *   Given int[] nums and int k, return the k most frequent elements (any order).
 *   [1,1,1,2,2,3], k=2 -> [1,2]        [1], k=1 -> [1]
 *   Guarantee: the answer is unique. Follow-up: better than O(n log n).
 *
 * -------------------------------------------------------------------------------------
 * STEP 1: RECOGNISE THE PATTERN
 * -------------------------------------------------------------------------------------
 *   "Top K ..." => one of three tools:
 *       (a) SORT everything                 O(n log n)
 *       (b) HEAP of size k                  O(n log k)
 *       (c) QUICKSELECT / BUCKET SORT       O(n) average / worst
 *   Always split the job in two phases:
 *       PHASE 1: COUNT   (HashMap value -> frequency)   O(n)
 *       PHASE 2: PICK TOP K by frequency
 *
 * STEP 2: EDGE CASES
 *   - k == number of distinct elements -> return all
 *   - single element / all same
 *   - negative numbers (so do NOT index an array by value directly)
 *   - ties are impossible at the k-th boundary (guaranteed unique answer)
 *
 * -------------------------------------------------------------------------------------
 * SOLUTIONS
 * -------------------------------------------------------------------------------------
 */
public class C03_LC0347_TopKFrequentElements {

    private static Map<Integer, Integer> count(int[] nums) {
        Map<Integer, Integer> freq = new HashMap<>();
        for (int x : nums) freq.merge(x, 1, Integer::sum);
        return freq;
    }

    // ---------------------------------------------------------------------------------
    // APPROACH 1: Count + sort all distinct values by frequency
    // ---------------------------------------------------------------------------------
    // Time : O(n + d log d) where d = distinct count (<= n)  => O(n log n)
    // Space: O(d)
    static int[] sortByFrequency(int[] nums, int k) {
        Map<Integer, Integer> freq = count(nums);
        List<Integer> keys = new ArrayList<>(freq.keySet());
        keys.sort((a, b) -> freq.get(b) - freq.get(a));
        int[] ans = new int[k];
        for (int i = 0; i < k; i++) ans[i] = keys.get(i);
        return ans;
    }

    // ---------------------------------------------------------------------------------
    // APPROACH 2: Min-heap of size k
    // ---------------------------------------------------------------------------------
    // Keep the k best seen so far; the WEAKEST of them sits at the top (min-heap),
    // so whenever size > k we pop the weakest.
    // Time : O(n + d log k)      Space: O(d + k)
    // Trick: "top k LARGEST => MIN-heap of size k" (and vice-versa).
    static int[] minHeap(int[] nums, int k) {
        Map<Integer, Integer> freq = count(nums);
        PriorityQueue<Integer> heap = new PriorityQueue<>((a, b) -> freq.get(a) - freq.get(b));
        for (int key : freq.keySet()) {
            heap.offer(key);
            if (heap.size() > k) heap.poll();
        }
        int[] ans = new int[k];
        for (int i = k - 1; i >= 0; i--) ans[i] = heap.poll();
        return ans;
    }

    // ---------------------------------------------------------------------------------
    // APPROACH 3 (OPTIMAL, deterministic): Bucket sort by frequency
    // ---------------------------------------------------------------------------------
    // A frequency is in [1, n]. So make n+1 buckets: bucket[f] = values occurring f times.
    // Walk buckets from high to low collecting k values.
    // Time : O(n)    Space: O(n)
    // Trick: when the "key" you sort by is bounded by n (counts!), replace sorting
    //        with bucket/counting sort.
    @SuppressWarnings("unchecked")
    static int[] bucketSort(int[] nums, int k) {
        Map<Integer, Integer> freq = count(nums);
        List<Integer>[] bucket = new List[nums.length + 1];
        for (Map.Entry<Integer, Integer> e : freq.entrySet()) {
            int f = e.getValue();
            if (bucket[f] == null) bucket[f] = new ArrayList<>();
            bucket[f].add(e.getKey());
        }
        int[] ans = new int[k];
        int idx = 0;
        for (int f = bucket.length - 1; f >= 1 && idx < k; f--) {
            if (bucket[f] == null) continue;
            for (int v : bucket[f]) {
                if (idx == k) break;
                ans[idx++] = v;
            }
        }
        return ans;
    }

    // ---------------------------------------------------------------------------------
    // APPROACH 4 (OPTIMAL, average): Quickselect on distinct values
    // ---------------------------------------------------------------------------------
    // Partition the distinct values by frequency (like quicksort) but recurse into
    // only ONE side, until the k most frequent occupy the first k slots.
    // Time : O(n) average, O(d^2) worst (mitigated by a random pivot)   Space: O(d)
    // Same engine solves LC 215 (Kth Largest Element) - learn it once, reuse it.
    static int[] quickSelect(int[] nums, int k) {
        Map<Integer, Integer> freq = count(nums);
        int[] keys = new int[freq.size()];
        int i = 0;
        for (int key : freq.keySet()) keys[i++] = key;

        int lo = 0, hi = keys.length - 1, target = k - 1;   // want k largest -> indices 0..k-1
        Random rnd = new Random();
        while (lo < hi) {
            int p = partitionDesc(keys, freq, lo, hi, lo + rnd.nextInt(hi - lo + 1));
            if (p == target) break;
            if (p < target) lo = p + 1; else hi = p - 1;
        }
        return Arrays.copyOf(keys, k);
    }

    // Lomuto partition, descending by frequency. Returns final pivot position.
    private static int partitionDesc(int[] keys, Map<Integer, Integer> f, int lo, int hi, int pivotIdx) {
        int pivotFreq = f.get(keys[pivotIdx]);
        swap(keys, pivotIdx, hi);
        int store = lo;
        for (int i = lo; i < hi; i++) {
            if (f.get(keys[i]) > pivotFreq) swap(keys, store++, i);
        }
        swap(keys, store, hi);
        return store;
    }

    private static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    /*
     * -------------------------------------------------------------------------------
     * TIPS & TRICKS
     * -------------------------------------------------------------------------------
     *  - Interview ladder: sort (n log n) -> heap (n log k) -> bucket (n). Say all three.
     *  - k small vs n   => heap wins on space; k ~ n => bucket/quickselect.
     *  - Streaming data (can't hold everything)? Heap of size k is the only one that fits.
     *  - Same family: 215 Kth Largest, 692 Top K Frequent Words (tie-break lexicographic
     *    => comparator needs a 2nd key), 451 Sort Characters By Frequency (bucket sort),
     *    973 K Closest Points.
     */

    public static void main(String[] args) {
        int[][] nums = {{1, 1, 1, 2, 2, 3}, {1}, {4, 4, 4, 4, -1, -1, -1, 9, 9, 7}, {5, 3, 1, 1, 1, 3, 73, 1}};
        int[] ks     = {2, 1, 2, 2};
        for (int t = 0; t < nums.length; t++) {
            int[] expected = sortByFrequency(nums[t], ks[t]);
            Arrays.sort(expected);
            verify("minHeap", expected, minHeap(nums[t], ks[t]));
            verify("bucketSort", expected, bucketSort(nums[t], ks[t]));
            verify("quickSelect", expected, quickSelect(nums[t], ks[t]));
        }
        System.out.println("LC 347: all approaches passed");
    }

    private static void verify(String name, int[] expectedSorted, int[] got) {
        int[] g = got.clone();
        Arrays.sort(g);
        if (!Arrays.equals(expectedSorted, g)) {
            throw new AssertionError(name + " expected " + Arrays.toString(expectedSorted) + " got " + Arrays.toString(g));
        }
    }
}
