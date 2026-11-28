package com.kv.roadmaptracker.d02_slidingwindow_binsearch;

// ROADMAP: Day 2 · Sliding window, binary search · Core 4 of 9

/**
 * =====================================================================================
 * Q176 | LeetCode 209 - Minimum Size Subarray Sum   [Medium]
 * Topics: Array, Binary Search, Sliding Window, Prefix Sum
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 209 - Minimum Size Subarray Sum)
 *   https://leetcode.com/problems/minimum-size-subarray-sum/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an array of positive integers nums and a positive integer target, return the minimal length of a subarray whose
 *   sum is greater than or equal to target. If there is no such subarray, return 0 instead.
 *
 *   Example 1:
 *
 *   Input: target = 7, nums = [2,3,1,2,4,3]
 *   Output: 2
 *   Explanation: The subarray [4,3] has the minimal length under the problem constraint.
 *
 *   Example 2:
 *
 *   Input: target = 4, nums = [1,4,4]
 *   Output: 1
 *
 *   Example 3:
 *
 *   Input: target = 11, nums = [1,1,1,1,1,1,1,1]
 *   Output: 0
 *
 *   Constraints:
 *
 *   - 1 <= target <= 10^9
 *   - 1 <= nums.length <= 10^5
 *   - 1 <= nums[i] <= 10^4
 *
 *   Follow up: If you have figured out the O(n) solution, try coding another solution of which the time complexity is O(n
 *   log(n)).
 *
 * PROBLEM
 *   Positive integers nums and a target. Return the MINIMAL LENGTH of a contiguous subarray whose sum is >= target,
 *   or 0 if none exists.   target=7, [2,3,1,2,4,3] -> 2 ([4,3])      target=4, [1,4,4] -> 1
 *   target=11, [1,1,1,1,1,1,1,1] -> 0
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the SHORTEST-window sliding window (contrast with Q001 "longest")
 *   All numbers are POSITIVE, so extending a window can only increase its sum and shrinking can only decrease it
 *   (monotone). Expand `right` until sum >= target, then SHRINK from the left while the window is STILL valid,
 *   recording the length INSIDE the shrink loop (for a shortest window you record while valid; for a longest
 *   window you record after repairing). Each element enters and leaves once: O(n).
 *   Alternative: prefix sums are increasing, so for each start `i` binary-search the first end with
 *   prefix[end] - prefix[i] >= target: O(n log n) (the follow-up the problem mentions).
 *
 * STEP 2: EDGE CASES
 *   - no valid window -> 0 (not MAX_VALUE) ; a single element >= target -> 1
 *   - the whole array needed ; target larger than the total sum
 *   - zeros are impossible (positive numbers) - with zeros / negatives sliding window breaks (use prefix + deque, LC 862)
 *   - use long for sums if values and n are large
 */
public class C04_LC0209_MinimumSizeSubarraySum {

    // APPROACH 1: Brute force - every start, extend until the sum reaches the target.
    // Time O(n^2)   Space O(1)
    static int bruteForce(int target, int[] a) {
        int best = Integer.MAX_VALUE;
        for (int i = 0; i < a.length; i++) {
            long sum = 0;
            for (int j = i; j < a.length; j++) {
                sum += a[j];
                if (sum >= target) { best = Math.min(best, j - i + 1); break; }
            }
        }
        return best == Integer.MAX_VALUE ? 0 : best;
    }

    // APPROACH 2: Prefix sums + binary search for the earliest end of each start.
    // Time O(n log n)   Space O(n)
    static int prefixBinarySearch(int target, int[] a) {
        int n = a.length;
        long[] prefix = new long[n + 1];
        for (int i = 0; i < n; i++) prefix[i + 1] = prefix[i] + a[i];
        int best = Integer.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            long need = prefix[i] + target;
            int lo = i + 1, hi = n + 1;                                    // first index with prefix >= need
            while (lo < hi) { int mid = lo + (hi - lo) / 2; if (prefix[mid] >= need) hi = mid; else lo = mid + 1; }
            if (lo <= n) best = Math.min(best, lo - i);
        }
        return best == Integer.MAX_VALUE ? 0 : best;
    }

    // APPROACH 3 (OPTIMAL): Sliding window, shrink while the window is still valid.
    // Time O(n)   Space O(1)
    static int slidingWindow(int target, int[] a) {
        int left = 0, best = Integer.MAX_VALUE;
        long sum = 0;
        for (int right = 0; right < a.length; right++) {
            sum += a[right];
            while (sum >= target) {                                        // valid: record, then try to shrink
                best = Math.min(best, right - left + 1);
                sum -= a[left++];
            }
        }
        return best == Integer.MAX_VALUE ? 0 : best;
    }

    /*
     * TIPS & TRICKS
     *  - SHORTEST window => record the answer INSIDE the shrink loop (`while (valid) { record; shrink; }`).
     *    LONGEST window => record AFTER restoring validity.
     *  - Works only for POSITIVE numbers. With negatives use prefix sums + monotonic deque (862 Shortest Subarray with
     *    Sum at Least K).
     *  - Prefix sums are monotone when values are positive => binary search per start (the O(n log n) follow-up).
     *  - Related: 3 (Q001), 76 Minimum Window Substring, 713 (Q054), 904 (Q057), 1004 (Q078), 1658 (Q092),
     *    862, 560.
     */

    public static void main(String[] args) {
        int[] target = {7, 4, 11, 15, 3, 5, 100};
        int[][] a = {{2, 3, 1, 2, 4, 3}, {1, 4, 4}, {1, 1, 1, 1, 1, 1, 1, 1}, {1, 2, 3, 4, 5}, {1, 1}, {5}, {50, 50, 1}};
        int[] e = {2, 1, 0, 5, 0, 1, 2};
        e[4] = 0;
        for (int i = 0; i < a.length; i++) {
            ck("bruteForce", e[i], bruteForce(target[i], a[i]));
            ck("prefixBinarySearch", e[i], prefixBinarySearch(target[i], a[i]));
            ck("slidingWindow", e[i], slidingWindow(target[i], a[i]));
        }
        System.out.println("LC 209: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
