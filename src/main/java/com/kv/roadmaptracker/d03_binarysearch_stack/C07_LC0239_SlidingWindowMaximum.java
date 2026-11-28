package com.kv.roadmaptracker.d03_binarysearch_stack;

// ROADMAP: Day 3 · Binary search on the answer, stacks · Core 7 of 8

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * Q020 | LeetCode 239 - Sliding Window Maximum   [Hard]
 * Topics: Array, Queue, Sliding Window, Heap, Monotonic Deque
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 239 - Sliding Window Maximum)
 *   https://leetcode.com/problems/sliding-window-maximum/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an array of integers nums, there is a sliding window of size k which is moving from the very left of the
 *   array to the very right. You can only see the k numbers in the window. Each time the sliding window moves right by one
 *   position.
 *
 *   Return the max sliding window.
 *
 *   Example 1:
 *
 *   Input: nums = [1,3,-1,-3,5,3,6,7], k = 3
 *   Output: [3,3,5,5,6,7]
 *   Explanation:
 *   Window position                Max
 *   ---------------               -----
 *   [1  3  -1] -3  5  3  6  7       3
 *    1 [3  -1  -3] 5  3  6  7       3
 *    1  3 [-1  -3  5] 3  6  7       5
 *    1  3  -1 [-3  5  3] 6  7       5
 *    1  3  -1  -3 [5  3  6] 7       6
 *    1  3  -1  -3  5 [3  6  7]      7
 *
 *   Example 2:
 *
 *   Input: nums = [1], k = 1
 *   Output: [1]
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 10^5
 *   - -10^4 <= nums[i] <= 10^4
 *   - 1 <= k <= nums.length
 *
 * PROBLEM
 *   Window of size k slides over nums. Return the max of each window.
 *   [1,3,-1,-3,5,3,6,7], k=3 -> [3,3,5,5,6,7]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "MONOTONIC DEQUE"
 *   Fixed window + an aggregate (max) that is hard to "remove from". Keep a deque of INDICES
 *   whose values are strictly decreasing; front = current max.
 *     - new element x: pop from BACK while back value <= x (they can never be max again:
 *       x is bigger AND outlives them)
 *     - pop from FRONT when its index left the window (index <= i - k)
 *
 * STEP 2: EDGE CASES
 *   - k == 1 -> the array itself ; k == n -> single value
 *   - negatives, duplicates (<= when popping keeps the newest equal)
 *   - store INDICES, not values (needed for the expiry check)
 */
public class C07_LC0239_SlidingWindowMaximum {

    // APPROACH 1: Brute force - scan each window.
    // Time O(n*k)   Space O(1) besides output
    static int[] bruteForce(int[] a, int k) {
        int[] res = new int[a.length - k + 1];
        for (int i = 0; i < res.length; i++) {
            int m = a[i];
            for (int j = i; j < i + k; j++) m = Math.max(m, a[j]);
            res[i] = m;
        }
        return res;
    }

    // APPROACH 2: Max-heap with lazy deletion ([value, index]; discard expired tops).
    // Time O(n log n)   Space O(n)
    static int[] heap(int[] a, int k) {
        PriorityQueue<int[]> pq = new PriorityQueue<>((x, y) -> y[0] - x[0]);
        int[] res = new int[a.length - k + 1];
        for (int i = 0; i < a.length; i++) {
            pq.add(new int[] {a[i], i});
            if (i >= k - 1) {
                while (pq.peek()[1] <= i - k) pq.poll();
                res[i - k + 1] = pq.peek()[0];
            }
        }
        return res;
    }

    // APPROACH 3: Block decomposition - prefix max / suffix max inside blocks of size k.
    // max(window [i, i+k-1]) = max(suffixMax[i], prefixMax[i+k-1]) (window spans at most 2 blocks).
    // Time O(n)   Space O(n)
    static int[] blockPrefixSuffix(int[] a, int k) {
        int n = a.length;
        int[] left = new int[n], right = new int[n];
        for (int i = 0; i < n; i++) left[i] = i % k == 0 ? a[i] : Math.max(left[i - 1], a[i]);
        for (int i = n - 1; i >= 0; i--) right[i] = (i == n - 1 || (i + 1) % k == 0) ? a[i] : Math.max(right[i + 1], a[i]);
        int[] res = new int[n - k + 1];
        for (int i = 0; i + k <= n; i++) res[i] = Math.max(right[i], left[i + k - 1]);
        return res;
    }

    // APPROACH 4 (OPTIMAL, expected): Monotonic decreasing deque of indices.
    // Each index is added and removed once.
    // Time O(n)   Space O(k)
    static int[] monotonicDeque(int[] a, int k) {
        int[] res = new int[a.length - k + 1];
        Deque<Integer> dq = new ArrayDeque<>();
        for (int i = 0; i < a.length; i++) {
            if (!dq.isEmpty() && dq.peekFirst() <= i - k) dq.pollFirst();      // expired
            while (!dq.isEmpty() && a[dq.peekLast()] <= a[i]) dq.pollLast();   // dominated
            dq.addLast(i);
            if (i >= k - 1) res[i - k + 1] = a[dq.peekFirst()];
        }
        return res;
    }

    /*
     * TIPS & TRICKS
     *  - "Max/min of every window" => monotonic deque. Decreasing deque for MAX, increasing for MIN.
     *  - Two eviction rules: front (expired) and back (dominated). Memorise both.
     *  - Heap is easier to think of; deque is O(n).
     *  - Same tool: 1438 Longest Subarray with Limit, 862 Shortest Subarray Sum >= K,
     *    1696 Jump Game VI, 1425 Constrained Subsequence Sum, 918 Circular Subarray.
     */

    public static void main(String[] args) {
        int[][] a = {{1, 3, -1, -3, 5, 3, 6, 7}, {1}, {1, -1}, {9, 11}, {4, -2}, {7, 2, 4}, {5, 5, 5, 5}, {1, 2, 3, 4, 5, 6}, {6, 5, 4, 3, 2, 1}};
        int[] k = {3, 1, 1, 2, 2, 2, 3, 4, 2};
        for (int i = 0; i < a.length; i++) {
            int[] e = bruteForce(a[i], k[i]);
            ck("heap", e, heap(a[i], k[i]));
            ck("block", e, blockPrefixSuffix(a[i], k[i]));
            ck("deque", e, monotonicDeque(a[i], k[i]));
        }
        ck("known", new int[] {3, 3, 5, 5, 6, 7}, monotonicDeque(a[0], 3));
        System.out.println("LC 239: all approaches passed");
    }

    private static void ck(String n, int[] e, int[] g) { if (!Arrays.equals(e, g)) throw new AssertionError(n + " expected " + Arrays.toString(e) + " got " + Arrays.toString(g)); }
}
