package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

/**
 * =====================================================================================
 * Q205 | LeetCode 3420 - Count Non-Decreasing Subarrays After K Operations   [Hard]
 * Topics: Array, Stack, Segment Tree, Queue, Monotonic Stack, Sliding Window
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 3420 - Count Non-Decreasing Subarrays After K Operations)
 *   https://leetcode.com/problems/count-non-decreasing-subarrays-after-k-operations/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an array nums of n integers and an integer k.
 *
 *   For each subarray of nums, you can apply up to k operations on it. In each operation, you increment any element of the
 *   subarray by 1.
 *
 *   Note that each subarray is considered independently, meaning changes made to one subarray do not persist to another.
 *
 *   Return the number of subarrays that you can make non-decreasing ​​​​​after performing at most k operations.
 *
 *   An array is said to be non-decreasing if each element is greater than or equal to its previous element, if it exists.
 *
 *   Example 1:
 *
 *   Input: nums = [6,3,1,2,4,4], k = 7
 *
 *   Output: 17
 *
 *   Explanation:
 *
 *   Out of all 21 possible subarrays of nums, only the subarrays [6, 3, 1], [6, 3, 1, 2], [6, 3, 1, 2, 4] and [6, 3, 1, 2,
 *   4, 4] cannot be made non-decreasing after applying up to k = 7 operations. Thus, the number of non-decreasing
 *   subarrays is 21 - 4 = 17.
 *
 *   Example 2:
 *
 *   Input: nums = [6,3,1,3,6], k = 4
 *
 *   Output: 12
 *
 *   Explanation:
 *
 *   The subarray [3, 1, 3, 6] along with all subarrays of nums with three or fewer elements, except [6, 3, 1], can be made
 *   non-decreasing after k operations. There are 5 subarrays of a single element, 4 subarrays of two elements, and 2
 *   subarrays of three elements except [6, 3, 1], so there are 1 + 5 + 4 + 2 = 12 subarrays that can be made non-
 *   decreasing.
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 10^5
 *   - 1 <= nums[i] <= 10^9
 *   - 1 <= k <= 10^9
 *
 * PROBLEM  (checked against the official statement above)
 *   nums (length n) and an integer k. For EACH subarray you may apply at most k operations, where one operation
 *   INCREMENTS one element of that subarray by 1 (each subarray is considered independently - changes are not kept).
 *   Return the number of subarrays that can be made NON-DECREASING.   nums=[6,3,1,2,4,4], k=7 -> 17
 *
 * STEP 1: RECOGNISE THE PATTERN  -- minimum cost of a window + monotone two pointers
 *   To make a window non-decreasing with increments the cheapest way raises every element to the PREFIX MAXIMUM of the
 *   window:   cost(l..r) = sum over i in [l, r] of (max(a[l..i]) - a[i]).
 *   Cost only GROWS when the window is extended to the left (prefix maxima can only rise) or to the right. So for a
 *   fixed left end l the valid right ends are a prefix [l, R(l)], and R(l) is non-decreasing as l moves RIGHT (i.e.
 *   non-increasing as l moves left). Sweep l from n-1 down to 0 while shrinking r:
 *     - adding a[l] at the FRONT lifts the prefix maxima of the elements it dominates; keep the window's prefix-maximum
 *       structure as a stack of SEGMENTS (value m, count c) = "c consecutive elements whose prefix max is m" so the
 *       cost change is  sum c * (a[l] - m)  over the segments it swallows (amortised O(1): each segment is merged once)
 *     - removing a[r] from the BACK reduces the LAST segment: cost -= (m_last - a[r])
 *   Count r - l + 1 valid subarrays for each l. Overall O(n).
 *
 * STEP 2: EDGE CASES
 *   - k = 0 -> count subarrays that are already non-decreasing ; k huge -> n(n+1)/2
 *   - equal values (a front segment with value == a[l] merges at zero cost) ; strictly decreasing arrays
 *   - costs exceed int (use long) ; the answer is up to n(n+1)/2 ~ 5 * 10^9 -> long
 *   - the window [l, l] always has cost 0, so r never drops below l
 */
public class Q205_LC3420_CountNonDecreasingSubarraysAfterKOperations {

    // APPROACH 1: Brute force - every subarray, cost = sum(prefix max - value), compare with k.
    // Time O(n^2)   Space O(1)
    static long bruteForce(int[] a, long k) {
        long count = 0;
        for (int l = 0; l < a.length; l++) {
            long cost = 0;
            int max = a[l];
            for (int r = l; r < a.length; r++) {
                max = Math.max(max, a[r]);
                cost += max - a[r];
                if (cost > k) break;                                        // cost never decreases as r grows
                count++;
            }
        }
        return count;
    }

    // APPROACH 2 (OPTIMAL): Sweep l right-to-left, maintain a deque of (prefixMax, count) segments, shrink r from the back.
    // Time O(n)   Space O(n)
    static long segmentDeque(int[] a, long k) {
        int n = a.length;
        Deque<long[]> seg = new ArrayDeque<>();                              // front = nearest to l ; each entry {value, count}
        long cost = 0, total = 0;
        int r = n - 1;
        for (int l = n - 1; l >= 0; l--) {
            long cnt = 1;
            while (!seg.isEmpty() && seg.peekFirst()[0] <= a[l]) {          // a[l] becomes the prefix max of these elements
                long[] s = seg.pollFirst();
                cost += s[1] * (a[l] - s[0]);
                cnt += s[1];
            }
            seg.addFirst(new long[] {a[l], cnt});
            while (cost > k) {                                               // shrink the window from the right until it fits
                long[] last = seg.peekLast();
                cost -= last[0] - a[r];
                if (--last[1] == 0) seg.pollLast();
                r--;
            }
            total += r - l + 1;
        }
        return total;
    }

    /*
     * TIPS & TRICKS
     *  - "Count subarrays whose COST (to fix them) is <= k" with a cost that is MONOTONE in both window ends => two
     *    pointers; the whole difficulty is maintaining the cost under "add at the front / remove at the back".
     *  - Cost to make a sequence non-decreasing with +1 operations = sum (prefix max - value). Maintain the prefix maxima as
     *    a MONOTONIC STACK of runs (value, length) so a new front element merges the runs it dominates in amortised O(1).
     *  - Use a deque: the front handles insertions at the left end, the back handles shrinking from the right.
     *  - Validate such delicate amortised algorithms against a brute force on thousands of random arrays (done in main).
     *  - Related: Q020 239 (monotonic deque), Q033 84, 907 Sum of Subarray Minimums, 1574, 2398, 1438, 2762 Continuous
     *    Subarrays, 3113 (counting with monotonic stacks).
     */

    public static void main(String[] args) {
        ck("example", 17, segmentDeque(new int[] {6, 3, 1, 2, 4, 4}, 7));
        ck("example brute", 17, bruteForce(new int[] {6, 3, 1, 2, 4, 4}, 7));
        ck("example 2", 12, segmentDeque(new int[] {6, 3, 1, 3, 6}, 4));
        ck("k=0 increasing", 6, segmentDeque(new int[] {1, 2, 3}, 0));
        ck("k=0 decreasing", 3, segmentDeque(new int[] {3, 2, 1}, 0));
        ck("all equal", 10, segmentDeque(new int[] {5, 5, 5, 5}, 0));
        Random rnd = new Random(88);
        for (int it = 0; it < 20000; it++) {
            int[] a = new int[1 + rnd.nextInt(12)];
            for (int i = 0; i < a.length; i++) a[i] = 1 + rnd.nextInt(8);
            long k = rnd.nextInt(30);
            ck("random", bruteForce(a, k), segmentDeque(a, k));
        }
        System.out.println("LC 3420: all approaches passed");
    }

    private static void ck(String n, long e, long g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
