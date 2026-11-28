package com.kv.roadmaptracker.d03_binarysearch_stack;

// ROADMAP: Day 3 · Binary search on the answer, stacks · Core 5 of 8

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * =====================================================================================
 * LeetCode 739 - Daily Temperatures   [Medium]
 * Topics: Array, Stack, Monotonic Stack
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 739 - Daily Temperatures)
 *   https://leetcode.com/problems/daily-temperatures/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an array of integers temperatures represents the daily temperatures, return an array answer such that answer[i]
 *   is the number of days you have to wait after the i^th day to get a warmer temperature. If there is no future day for
 *   which this is possible, keep answer[i] == 0 instead.
 *
 *   Example 1:
 *
 *   Input: temperatures = [73,74,75,71,69,72,76,73]
 *   Output: [1,1,4,2,1,1,0,0]
 *
 *   Example 2:
 *
 *   Input: temperatures = [30,40,50,60]
 *   Output: [1,1,1,0]
 *
 *   Example 3:
 *
 *   Input: temperatures = [30,60,90]
 *   Output: [1,1,0]
 *
 *   Constraints:
 *
 *   - 1 <= temperatures.length <= 10^5
 *   - 30 <= temperatures[i] <= 100
 *
 * PROBLEM
 *   For each day, how many days until a WARMER temperature? 0 if none.
 *   [73,74,75,71,69,72,76,73] -> [1,1,4,2,1,1,0,0]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "NEXT GREATER ELEMENT"
 *   "For each element, find the nearest element to the right that is bigger/smaller"
 *   => MONOTONIC STACK. Keep a stack of indices whose answers are still unknown; their
 *   temperatures are non-increasing from bottom to top. When a warmer day arrives, it is the
 *   answer for every colder index on top of the stack: pop them and fill ans[idx] = i - idx.
 *
 * STEP 2: EDGE CASES
 *   - strictly decreasing array -> all zeros
 *   - strictly increasing -> all ones (except last = 0)
 *   - equal temperatures are NOT warmer (use strict >)
 *   - single element, duplicates
 */
public class C05_LC0739_DailyTemperatures {

    // APPROACH 1: Brute force - for each day scan forward for the first warmer day.
    // Time O(n^2) (decreasing input)   Space O(1) besides output
    static int[] bruteForce(int[] t) {
        int[] ans = new int[t.length];
        for (int i = 0; i < t.length; i++)
            for (int j = i + 1; j < t.length; j++)
                if (t[j] > t[i]) { ans[i] = j - i; break; }
        return ans;
    }

    // APPROACH 2 (OPTIMAL, canonical): Monotonic decreasing stack of indices.
    // Each index is pushed once and popped once.
    // Time O(n)   Space O(n)
    static int[] monotonicStack(int[] t) {
        int[] ans = new int[t.length];
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < t.length; i++) {
            while (!st.isEmpty() && t[i] > t[st.peek()]) {
                int idx = st.pop();
                ans[idx] = i - idx;
            }
            st.push(i);
        }
        return ans;
    }

    // APPROACH 3 (OPTIMAL, O(1) extra space): iterate from the right and JUMP using the
    // answers already computed. If t[j] <= t[i], the next warmer than j is j + ans[j], so skip.
    // Time O(n) amortised (each jump chain only moves forward)   Space O(1) besides output
    static int[] jumpFromRight(int[] t) {
        int n = t.length;
        int[] ans = new int[n];
        for (int i = n - 2; i >= 0; i--) {
            int j = i + 1;
            while (j < n && t[j] <= t[i]) {
                if (ans[j] == 0) { j = n; break; }      // nothing warmer beyond j either
                j += ans[j];
            }
            ans[i] = j < n ? j - i : 0;
        }
        return ans;
    }

    /*
     * TIPS & TRICKS
     *  - "next greater/smaller to the right (or left)" => monotonic stack, store INDICES.
     *  - Which direction of monotonicity?  Next GREATER -> stack decreasing (pop while new > top).
     *    Next SMALLER -> stack increasing (pop while new < top).
     *  - To handle circular arrays (503), loop i in [0, 2n) and use i % n.
     *  - Related: 496/503 Next Greater Element, 84 Largest Rectangle, 85 Maximal Rectangle,
     *    901 Online Stock Span, 1944 Visible People in a Queue, 402 Remove K Digits,
     *    42 Trapping Rain Water (stack variant), 316 / 1081 Smallest Subsequence.
     */

    public static void main(String[] args) {
        int[][] in = {{73, 74, 75, 71, 69, 72, 76, 73}, {30, 40, 50, 60}, {30, 60, 90}, {90, 80, 70}, {5}, {50, 50, 50}, {89, 62, 70, 58, 47, 47, 46, 76, 100, 70}};
        int[][] e = {{1, 1, 4, 2, 1, 1, 0, 0}, {1, 1, 1, 0}, {1, 1, 0}, {0, 0, 0}, {0}, {0, 0, 0}, {8, 1, 5, 4, 3, 2, 1, 1, 0, 0}};
        for (int i = 0; i < in.length; i++) {
            ck("bruteForce", e[i], bruteForce(in[i]));
            ck("monotonicStack", e[i], monotonicStack(in[i]));
            ck("jumpFromRight", e[i], jumpFromRight(in[i]));
        }
        System.out.println("LC 739: all approaches passed");
    }

    private static void ck(String n, int[] e, int[] g) { if (!Arrays.equals(e, g)) throw new AssertionError(n + " expected " + Arrays.toString(e) + " got " + Arrays.toString(g)); }
}
