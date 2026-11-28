package com.kv.google3months;

import java.util.Arrays;
import java.util.Random;

/**
 * =====================================================================================
 * Q190 | LeetCode 1838 - Frequency of the Most Frequent Element   [Medium]
 * Topics: Array, Binary Search, Greedy, Sliding Window, Prefix Sum, Sorting
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1838 - Frequency of the Most Frequent Element)
 *   https://leetcode.com/problems/frequency-of-the-most-frequent-element/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   The frequency of an element is the number of times it occurs in an array.
 *
 *   You are given an integer array nums and an integer k. In one operation, you can choose an index of nums and increment
 *   the element at that index by 1.
 *
 *   Return the maximum possible frequency of an element after performing at most k operations.
 *
 *   Example 1:
 *
 *   Input: nums = [1,2,4], k = 5
 *   Output: 3
 *   Explanation: Increment the first element three times and the second element two times to make nums = [4,4,4].
 *   4 has a frequency of 3.
 *
 *   Example 2:
 *
 *   Input: nums = [1,4,8,13], k = 5
 *   Output: 2
 *   Explanation: There are multiple optimal solutions:
 *   - Increment the first element three times to make nums = [4,4,8,13]. 4 has a frequency of 2.
 *   - Increment the second element four times to make nums = [1,8,8,13]. 8 has a frequency of 2.
 *   - Increment the third element five times to make nums = [1,4,13,13]. 13 has a frequency of 2.
 *
 *   Example 3:
 *
 *   Input: nums = [3,9,6], k = 2
 *   Output: 1
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 10^5
 *   - 1 <= nums[i] <= 10^5
 *   - 1 <= k <= 10^5
 *
 * PROBLEM
 *   In one operation you may INCREMENT any element by 1; at most k operations in total. Return the maximum possible
 *   frequency of an element after the operations.   [1,2,4], k=5 -> 3 (make all three equal to 4)
 *   [1,4,8,13], k=5 -> 2      [3,9,6], k=2 -> 1
 *
 * STEP 1: RECOGNISE THE PATTERN  -- sort, then "raise a window to its maximum" (sliding window)
 *   Increments only go UP, so the value that a group is raised to is the MAXIMUM of that group; and the best group is
 *   a CONTIGUOUS window of the SORTED array that ends at that maximum (picking a non-contiguous set only wastes
 *   operations on the in-between elements). For a window [l, r] with target nums[r]:
 *        cost = nums[r] * (r - l + 1) - sum(window)       must be <= k
 *   Window cost is monotone in l (larger window -> larger cost), so SLIDE: extend r; while cost > k, advance l.
 *   Binary-search alternative: for each r find the smallest l with cost <= k using prefix sums.
 *
 * STEP 2: EDGE CASES
 *   - k = 0 -> the original maximum frequency (count of the most frequent value) ; a single element -> 1
 *   - duplicates ; huge values: nums[r] * length can reach 10^5 * 10^5 = 10^10 -> use LONG
 *   - sort first (the input is unsorted)
 */
public class Q190_LC1838_FrequencyOfTheMostFrequentElement {

    // APPROACH 1: Brute force - for each target index r, extend the window leftwards while the cost fits in k.
    // Time O(n^2) after sorting   Space O(1)
    static int bruteForce(int[] nums, int k) {
        int[] a = nums.clone();
        Arrays.sort(a);
        int best = 1;
        for (int r = 0; r < a.length; r++) {
            long cost = 0;
            int len = 1;
            for (int l = r - 1; l >= 0; l--) {
                cost += a[r] - a[l];
                if (cost > k) break;
                len++;
            }
            best = Math.max(best, len);
        }
        return best;
    }

    // APPROACH 2: Sort + prefix sums + binary search for the leftmost feasible l of each r.
    // Time O(n log n)   Space O(n)
    static int prefixBinarySearch(int[] nums, int k) {
        int[] a = nums.clone();
        Arrays.sort(a);
        int n = a.length;
        long[] prefix = new long[n + 1];
        for (int i = 0; i < n; i++) prefix[i + 1] = prefix[i] + a[i];
        int best = 1;
        for (int r = 0; r < n; r++) {
            int lo = 0, hi = r;                                          // smallest l with cost(l, r) <= k
            while (lo < hi) {
                int mid = lo + (hi - lo) / 2;
                long cost = (long) a[r] * (r - mid + 1) - (prefix[r + 1] - prefix[mid]);
                if (cost <= k) hi = mid; else lo = mid + 1;
            }
            best = Math.max(best, r - lo + 1);
        }
        return best;
    }

    // APPROACH 3 (OPTIMAL): Sort + sliding window with a running window sum.
    // Time O(n log n) (sorting dominates; the window is O(n))   Space O(1) besides the sort
    static int slidingWindow(int[] nums, int k) {
        int[] a = nums.clone();
        Arrays.sort(a);
        int left = 0, best = 1;
        long sum = 0;
        for (int right = 0; right < a.length; right++) {
            sum += a[right];
            while ((long) a[right] * (right - left + 1) - sum > k) sum -= a[left++];      // shrink until the cost fits
            best = Math.max(best, right - left + 1);
        }
        return best;
    }

    /*
     * TIPS & TRICKS
     *  - "Make many elements equal with increments only" => sort, window ending at the MAX of the group; cost =
     *    max * length - sum. (Decrements only: window starting at the min. Both directions: median, Q048.)
     *  - Window cost is monotone => two pointers (or binary search + prefix sums).
     *  - Use long for max * length.
     *  - Related: 2090, 2271 Maximum White Tiles, 1052, 1004 (Q078), 424 (Q025), 462 (Q048), 2333 (Q017), 1658.
     */

    public static void main(String[] args) {
        int[][] t = {{1, 2, 4}, {1, 4, 8, 13}, {3, 9, 6}, {5}, {1, 1, 1}, {7, 7, 9, 9, 9}, {100000, 100000, 1}, {1, 2, 3, 4, 5}};
        int[] k = {5, 5, 2, 10, 0, 1, 99999, 3};
        int[] e = {3, 2, 1, 1, 3, 4, 3, 3};
        e[5] = bruteForce(t[5], k[5]);
        e[7] = bruteForce(t[7], k[7]);
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i], k[i]));
            ck("prefixBinarySearch", e[i], prefixBinarySearch(t[i], k[i]));
            ck("slidingWindow", e[i], slidingWindow(t[i], k[i]));
        }
        Random rnd = new Random(41);
        for (int it = 0; it < 2000; it++) {
            int[] a = new int[1 + rnd.nextInt(12)];
            for (int i = 0; i < a.length; i++) a[i] = 1 + rnd.nextInt(20);
            int kk = rnd.nextInt(30);
            int b = bruteForce(a, kk);
            ck("random prefix", b, prefixBinarySearch(a, kk));
            ck("random window", b, slidingWindow(a, kk));
        }
        System.out.println("LC 1838: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
