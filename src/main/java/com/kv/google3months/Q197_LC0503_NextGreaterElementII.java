package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.Random;

/**
 * =====================================================================================
 * Q197 | LeetCode 503 - Next Greater Element II   [Medium]
 * Topics: Array, Stack, Monotonic Stack
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 503 - Next Greater Element II)
 *   https://leetcode.com/problems/next-greater-element-ii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a circular integer array nums (i.e., the next element of nums[nums.length - 1] is nums[0]), return the next
 *   greater number for every element in nums.
 *
 *   The next greater number of a number x is the first greater number to its traversing-order next in the array, which
 *   means you could search circularly to find its next greater number. If it doesn't exist, return -1 for this number.
 *
 *   Example 1:
 *
 *   Input: nums = [1,2,1]
 *   Output: [2,-1,2]
 *   Explanation: The first 1's next greater number is 2;
 *   The number 2 can't find next greater number.
 *   The second 1's next greater number needs to search circularly, which is also 2.
 *
 *   Example 2:
 *
 *   Input: nums = [1,2,3,4,3]
 *   Output: [2,3,4,-1,4]
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 10^4
 *   - -10^9 <= nums[i] <= 10^9
 *
 * PROBLEM
 *   nums is CIRCULAR. For each element return the next STRICTLY greater element, searching forward and wrapping
 *   around; -1 if none.   [1,2,1] -> [2,-1,2]      [1,2,3,4,3] -> [2,3,4,-1,4]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- Q016 739 (monotonic stack) + circular indexing
 *   Process indices 0 .. 2n-1 using i % n. A decreasing stack of indices still waiting for their next greater element;
 *   a new value pops every smaller element and becomes their answer. Only push during the FIRST pass (i < n); the second
 *   pass exists just to resolve the elements that are still on the stack. Elements that remain unresolved are -1.
 *   (Equivalently run the loop from the right over 2n - 1 down to 0.)
 *
 * STEP 2: EDGE CASES
 *   - the maximum element (and its duplicates) -> -1 ; a single element -> [-1] ; all equal -> all -1
 *   - strictly greater (not >=): equal values do not resolve each other
 *   - do not push in the second pass (it would duplicate indices and break the stack invariant)
 */
public class Q197_LC0503_NextGreaterElementII {

    // APPROACH 1: Brute force - for each element scan the next n - 1 elements circularly.
    // Time O(n^2)   Space O(1) besides output
    static int[] bruteForce(int[] a) {
        int n = a.length;
        int[] res = new int[n];
        Arrays.fill(res, -1);
        for (int i = 0; i < n; i++)
            for (int step = 1; step < n; step++) {
                int v = a[(i + step) % n];
                if (v > a[i]) { res[i] = v; break; }
            }
        return res;
    }

    // APPROACH 2 (OPTIMAL): Left-to-right monotonic stack over a virtual doubled array.
    // Time O(n)   Space O(n)
    static int[] stackForward(int[] a) {
        int n = a.length;
        int[] res = new int[n];
        Arrays.fill(res, -1);
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < 2 * n; i++) {
            int v = a[i % n];
            while (!st.isEmpty() && a[st.peek()] < v) res[st.pop()] = v;
            if (i < n) st.push(i);                                       // only first-pass indices wait for an answer
        }
        return res;
    }

    // APPROACH 3: Right-to-left stack of VALUES over the doubled array (answers filled during the second sweep).
    // Time O(n)   Space O(n)
    static int[] stackBackward(int[] a) {
        int n = a.length;
        int[] res = new int[n];
        Deque<Integer> st = new ArrayDeque<>();                            // candidate greater values, decreasing from the top... top = nearest
        for (int i = 2 * n - 1; i >= 0; i--) {
            int v = a[i % n];
            while (!st.isEmpty() && st.peek() <= v) st.pop();
            if (i < n) res[i] = st.isEmpty() ? -1 : st.peek();
            st.push(v);
        }
        return res;
    }

    /*
     * TIPS & TRICKS
     *  - Circular array => iterate 2n (or n + n - 1) with i % n; treat it as the doubled array without allocating it.
     *  - Monotonic stack template: pop while top < current (strict for "next greater"); the popped index's answer is the
     *    current value. Use <= when popping in the backward-values variant to keep strictness right.
     *  - Push indices only once (first pass).
     *  - Related: 496 Next Greater Element I, Q016 739, Q033 84, Q039 1944, 901, 456 132 Pattern, 962, 1019.
     */

    public static void main(String[] args) {
        int[][] t = {{1, 2, 1}, {1, 2, 3, 4, 3}, {5}, {2, 2, 2}, {3, 1, 2}, {5, 4, 3, 2, 1}, {1, 5, 3, 4, 2}, {-1, 0, -1}};
        int[][] e = {{2, -1, 2}, {2, 3, 4, -1, 4}, {-1}, {-1, -1, -1}, {-1, 2, 3}, {-1, 5, 5, 5, 5}, {5, -1, 4, 5, 5}, {0, -1, 0}};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i]));
            ck("stackForward", e[i], stackForward(t[i]));
            ck("stackBackward", e[i], stackBackward(t[i]));
        }
        Random rnd = new Random(12);
        for (int it = 0; it < 3000; it++) {
            int[] a = new int[1 + rnd.nextInt(10)];
            for (int i = 0; i < a.length; i++) a[i] = rnd.nextInt(6);
            int[] b = bruteForce(a);
            ck("random forward", b, stackForward(a));
            ck("random backward", b, stackBackward(a));
        }
        System.out.println("LC 503: all approaches passed");
    }

    private static void ck(String n, int[] e, int[] g) { if (!Arrays.equals(e, g)) throw new AssertionError(n + " expected " + Arrays.toString(e) + " got " + Arrays.toString(g)); }
}
