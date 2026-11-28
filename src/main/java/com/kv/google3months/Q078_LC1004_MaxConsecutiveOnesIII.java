package com.kv.google3months;

/**
 * =====================================================================================
 * Q078 | LeetCode 1004 - Max Consecutive Ones III   [Medium]
 * Topics: Array, Binary Search, Sliding Window, Prefix Sum
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1004 - Max Consecutive Ones III)
 *   https://leetcode.com/problems/max-consecutive-ones-iii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a binary array nums and an integer k, return the maximum number of consecutive 1's in the array if you can flip
 *   at most k 0's.
 *
 *   Example 1:
 *
 *   Input: nums = [1,1,1,0,0,0,1,1,1,1,0], k = 2
 *   Output: 6
 *   Explanation: [1,1,1,0,0,1,1,1,1,1,1]
 *   Bolded numbers were flipped from 0 to 1. The longest subarray is underlined.
 *
 *   Example 2:
 *
 *   Input: nums = [0,0,1,1,0,0,1,1,1,0,1,1,0,0,0,1,1,1,1], k = 3
 *   Output: 10
 *   Explanation: [0,0,1,1,1,1,1,1,1,1,1,1,0,0,0,1,1,1,1]
 *   Bolded numbers were flipped from 0 to 1. The longest subarray is underlined.
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 10^5
 *   - nums[i] is either 0 or 1.
 *   - 0 <= k <= nums.length
 *
 * PROBLEM
 *   Binary array nums, integer k. You may flip at most k zeros to ones. Return the length of the
 *   longest subarray of ones after flipping.   [1,1,1,0,0,0,1,1,1,1,0], k=2 -> 6
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   Rewrite: "longest subarray containing AT MOST k ZEROS". Longest window with a count constraint =>
 *   SLIDING WINDOW. zeros = number of zeros in [left, right]; while zeros > k shrink from the left.
 *   (Same skeleton as Q001, Q025, Q057.)
 *
 * STEP 2: EDGE CASES
 *   - k = 0 -> longest run of ones ; k >= number of zeros -> n ; all zeros with k = 0 -> 0
 *   - single element ; array of all ones
 *   - use `if` instead of `while` for the non-shrinking variant (window only slides)
 */
public class Q078_LC1004_MaxConsecutiveOnesIII {

    // APPROACH 1: Brute force - for each start extend until more than k zeros.
    // Time O(n^2)   Space O(1)
    static int bruteForce(int[] a, int k) {
        int best = 0;
        for (int i = 0; i < a.length; i++) {
            int zeros = 0;
            for (int j = i; j < a.length; j++) {
                if (a[j] == 0 && ++zeros > k) break;
                best = Math.max(best, j - i + 1);
            }
        }
        return best;
    }

    // APPROACH 2 (OPTIMAL): Classic sliding window with shrink loop.
    // Time O(n)   Space O(1)
    static int slidingWindow(int[] a, int k) {
        int left = 0, zeros = 0, best = 0;
        for (int right = 0; right < a.length; right++) {
            if (a[right] == 0) zeros++;
            while (zeros > k) if (a[left++] == 0) zeros--;
            best = Math.max(best, right - left + 1);
        }
        return best;
    }

    // APPROACH 3: Non-shrinking window - the window never gets smaller, so its final size is the answer.
    // (The window grows only when it finds a better answer; otherwise it just slides.)
    // Time O(n)   Space O(1)
    static int nonShrinkingWindow(int[] a, int k) {
        int left = 0;
        for (int right = 0; right < a.length; right++) {
            if (a[right] == 0) k--;
            if (k < 0 && a[left++] == 0) k++;
        }
        return a.length - left;
    }

    // APPROACH 4: Prefix sum of zeros + binary search for the farthest right end of each left.
    // zerosPrefix is non-decreasing => for each i find the largest j with zeros(i..j) <= k.
    // Time O(n log n)   Space O(n)
    static int prefixBinarySearch(int[] a, int k) {
        int n = a.length;
        int[] z = new int[n + 1];
        for (int i = 0; i < n; i++) z[i + 1] = z[i] + (a[i] == 0 ? 1 : 0);
        int best = 0;
        for (int i = 0; i < n; i++) {
            int lo = i + 1, hi = n;                              // largest end e with z[e] - z[i] <= k
            while (lo < hi) {
                int mid = lo + (hi - lo + 1) / 2;
                if (z[mid] - z[i] <= k) lo = mid; else hi = mid - 1;
            }
            if (z[lo] - z[i] <= k) best = Math.max(best, lo - i);
        }
        return best;
    }

    /*
     * TIPS & TRICKS
     *  - "Flip/replace at most k" => "at most k bad elements in the window".
     *  - Non-shrinking trick: the window never needs to shrink for a MAXIMUM; return n - left.
     *  - Prefix sum monotone => binary search is an alternative when the window property is hard to maintain.
     *  - Related: 424, 487 Max Consecutive Ones II, 485, 1493 Longest Subarray of 1's After Deleting One,
     *    1208 Get Equal Substrings Within Budget, 2024, 3, 904, 209.
     */

    public static void main(String[] args) {
        int[][] a = {{1, 1, 1, 0, 0, 0, 1, 1, 1, 1, 0}, {0, 0, 1, 1, 0, 0, 1, 1, 1, 0, 1, 1, 0, 0, 0, 1, 1, 1, 1}, {0, 0, 0}, {1, 1, 1}, {0}, {1, 0, 1, 0, 1}, {0, 0, 1, 1, 1}};
        int[] k = {2, 3, 0, 2, 1, 0, 1};
        for (int i = 0; i < a.length; i++) {
            int e = bruteForce(a[i], k[i]);
            ck("slidingWindow", e, slidingWindow(a[i], k[i]));
            ck("nonShrinkingWindow", e, nonShrinkingWindow(a[i], k[i]));
            ck("prefixBinarySearch", e, prefixBinarySearch(a[i], k[i]));
        }
        ck("known1", 6, slidingWindow(a[0], 2));
        ck("known2", 10, slidingWindow(a[1], 3));
        System.out.println("LC 1004: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
