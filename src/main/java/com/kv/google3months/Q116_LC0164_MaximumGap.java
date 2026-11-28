package com.kv.google3months;

import java.util.Arrays;
import java.util.Random;

/**
 * =====================================================================================
 * Q116 | LeetCode 164 - Maximum Gap   [Medium]
 * Topics: Array, Sorting, Bucket Sort, Radix Sort
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 164 - Maximum Gap)
 *   https://leetcode.com/problems/maximum-gap/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an integer array nums, return the maximum difference between two successive elements in its sorted form. If the
 *   array contains less than two elements, return 0.
 *
 *   You must write an algorithm that runs in linear time and uses linear extra space.
 *
 *   Example 1:
 *
 *   Input: nums = [3,6,9,1]
 *   Output: 3
 *   Explanation: The sorted form of the array is [1,3,6,9], either (3,6) or (6,9) has the maximum difference 3.
 *
 *   Example 2:
 *
 *   Input: nums = [10]
 *   Output: 0
 *   Explanation: The array contains less than 2 elements, therefore return 0.
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 10^5
 *   - 0 <= nums[i] <= 10^9
 *
 * PROBLEM
 *   Return the maximum difference between SUCCESSIVE elements of the SORTED form of nums (0 if fewer than
 *   2 elements) in LINEAR time and space.   [3,6,9,1] -> 3      [10] -> 0
 *
 * STEP 1: RECOGNISE THE PATTERN  -- PIGEONHOLE / BUCKET GAP
 *   Sorting is O(n log n). To get O(n): with n numbers spanning [min, max] the AVERAGE gap is
 *   (max - min) / (n - 1), so the MAXIMUM gap is AT LEAST that. Split the range into buckets of size
 *   floor((max-min)/(n-1)) (>= 1): the maximum gap can NOT lie inside a bucket (it is at least the bucket
 *   size, strictly bigger than any within-bucket difference...), so it appears BETWEEN the max of one
 *   non-empty bucket and the min of the NEXT non-empty bucket. Store only min and max per bucket.
 *   Alternative linear approach: RADIX SORT (base 10 / 2^k passes), then scan.
 *
 * STEP 2: EDGE CASES
 *   - n < 2 -> 0 ; all equal (max == min) -> 0 (avoid dividing by zero)
 *   - bucket size at least 1 ; bucket index = (x - min) / size, the max element lands in index n-1 (or
 *     size + 1 buckets - use (max-min)/size + 1)
 *   - empty buckets must be skipped (compare against the LAST NON-EMPTY bucket's max)
 *   - large values near Integer.MAX_VALUE -> long arithmetic
 */
public class Q116_LC0164_MaximumGap {

    // APPROACH 1: Sort and scan adjacent pairs.
    // Time O(n log n)   Space O(1)/O(n)
    static int sorting(int[] nums) {
        if (nums.length < 2) return 0;
        int[] a = nums.clone();
        Arrays.sort(a);
        int best = 0;
        for (int i = 1; i < a.length; i++) best = Math.max(best, a[i] - a[i - 1]);
        return best;
    }

    // APPROACH 2 (OPTIMAL): Bucket / pigeonhole - keep only min and max per bucket.
    // Time O(n)   Space O(n)
    static int bucketGap(int[] nums) {
        int n = nums.length;
        if (n < 2) return 0;
        int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
        for (int x : nums) { min = Math.min(min, x); max = Math.max(max, x); }
        if (min == max) return 0;
        long size = Math.max(1, ((long) max - min) / (n - 1));                 // bucket width (floor of the average gap)
        int buckets = (int) (((long) max - min) / size) + 1;
        int[] bMin = new int[buckets], bMax = new int[buckets];
        boolean[] used = new boolean[buckets];
        for (int x : nums) {
            int b = (int) (((long) x - min) / size);
            bMin[b] = used[b] ? Math.min(bMin[b], x) : x;
            bMax[b] = used[b] ? Math.max(bMax[b], x) : x;
            used[b] = true;
        }
        int best = 0, prevMax = min;
        for (int b = 0; b < buckets; b++) {
            if (!used[b]) continue;
            best = Math.max(best, bMin[b] - prevMax);                          // gap between consecutive non-empty buckets
            prevMax = bMax[b];
        }
        return best;
    }

    // APPROACH 3: LSD radix sort (base 256, 4 passes for 32-bit non-negative ints) + scan.
    // Time O(4 * (n + 256)) = O(n)   Space O(n)
    static int radixSort(int[] nums) {
        int n = nums.length;
        if (n < 2) return 0;
        int[] a = nums.clone(), tmp = new int[n];
        for (int shift = 0; shift < 32; shift += 8) {
            int[] count = new int[257];
            for (int x : a) count[((x >>> shift) & 0xFF) + 1]++;
            for (int i = 0; i < 256; i++) count[i + 1] += count[i];
            for (int x : a) tmp[count[(x >>> shift) & 0xFF]++] = x;
            int[] t = a; a = tmp; tmp = t;
        }
        int best = 0;
        for (int i = 1; i < n; i++) best = Math.max(best, a[i] - a[i - 1]);
        return best;
    }

    /*
     * TIPS & TRICKS
     *  - "Linear time answer about SORTED order" => bucket sort with the pigeonhole principle: the answer
     *    cannot be inside a bucket, so store only (min, max) per bucket.
     *  - Bucket width = max(1, (max - min) / (n - 1)).
     *  - Radix sort is the second linear option for bounded-width integers (non-negative here).
     *  - Related: 220 Contains Duplicate III (buckets of width t+1), 347 / 451 (bucket by frequency), 75
     *    Sort Colors (counting), 912, 561, 539 Minimum Time Difference, 628, 2126.
     */

    public static void main(String[] args) {
        int[][] t = {{3, 6, 9, 1}, {10}, {}, {1, 1, 1, 1}, {1, 10000000}, {100, 3, 2, 1}, {1, 3, 100}, {0, Integer.MAX_VALUE}, {5, 5, 6, 6, 7}, {9, 3, 1, 10}};
        int[] e = {3, 0, 0, 0, 9999999, 97, 97, Integer.MAX_VALUE, 1, 6};
        for (int i = 0; i < t.length; i++) {
            ck("sorting", e[i], sorting(t[i]));
            ck("bucketGap", e[i], bucketGap(t[i]));
            ck("radixSort", e[i], radixSort(t[i]));
        }
        Random rnd = new Random(8);
        for (int it = 0; it < 2000; it++) {
            int[] a = new int[rnd.nextInt(60)];
            int bound = 1 + rnd.nextInt(rnd.nextBoolean() ? 100 : 1000000000);
            for (int i = 0; i < a.length; i++) a[i] = rnd.nextInt(bound);
            int s = sorting(a);
            ck("random bucket", s, bucketGap(a));
            ck("random radix", s, radixSort(a));
        }
        System.out.println("LC 164: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
