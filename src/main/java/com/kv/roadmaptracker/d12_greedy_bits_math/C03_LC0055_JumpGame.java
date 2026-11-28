package com.kv.roadmaptracker.d12_greedy_bits_math;

// ROADMAP: Day 12 · Greedy, bits, math, matrix · Core 3 of 10

/**
 * =====================================================================================
 * Q023 | LeetCode 55 - Jump Game   [Medium]
 * Topics: Array, Dynamic Programming, Greedy
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 55 - Jump Game)
 *   https://leetcode.com/problems/jump-game/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an integer array nums. You are initially positioned at the array's first index, and each element in the
 *   array represents your maximum jump length at that position.
 *
 *   Return true if you can reach the last index, or false otherwise.
 *
 *   Example 1:
 *
 *   Input: nums = [2,3,1,1,4]
 *   Output: true
 *   Explanation: Jump 1 step from index 0 to 1, then 3 steps to the last index.
 *
 *   Example 2:
 *
 *   Input: nums = [3,2,1,0,4]
 *   Output: false
 *   Explanation: You will always arrive at index 3 no matter what. Its maximum jump length is 0, which makes it impossible
 *   to reach the last index.
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 10^4
 *   - 0 <= nums[i] <= 10^5
 *
 * PROBLEM
 *   nums[i] = maximum jump length from index i. Start at 0; can you reach the last index?
 *   [2,3,1,1,4] -> true     [3,2,1,0,4] -> false (stuck at the 0 at index 3)
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   "Reachability with a max step" => GREEDY on the FARTHEST reachable index.
 *   Sweep i from left to right keeping `far = max(i + nums[i])`. If i > far, we are stranded.
 *   Equivalent backward view: keep `goal` = leftmost index known to reach the end; if i + nums[i]
 *   >= goal then goal = i. Answer is goal == 0.
 *   DP/backtracking are the stepping stones that show WHY greedy is enough (reachable set is a prefix).
 *
 * STEP 2: EDGE CASES
 *   - single element -> true
 *   - starts with 0 and length > 1 -> false
 *   - zeros in the middle that can be hopped over vs. a zero "trap"
 *   - big jumps beyond the array end
 */
public class C03_LC0055_JumpGame {

    // APPROACH 1: Backtracking - try every jump length from each index.
    // Time O(2^n) worst   Space O(n) recursion
    static boolean backtracking(int[] a) { return bt(a, 0); }

    private static boolean bt(int[] a, int i) {
        if (i >= a.length - 1) return true;
        for (int step = Math.min(a[i], a.length - 1 - i); step >= 1; step--)
            if (bt(a, i + step)) return true;
        return false;
    }

    // APPROACH 2: Top-down DP with memo (state: index -> can reach end).
    // Time O(n^2)   Space O(n)
    static boolean memoDp(int[] a) { return memo(a, 0, new Boolean[a.length]); }

    private static boolean memo(int[] a, int i, Boolean[] m) {
        if (i >= a.length - 1) return true;
        if (m[i] != null) return m[i];
        for (int step = Math.min(a[i], a.length - 1 - i); step >= 1; step--)
            if (memo(a, i + step, m)) return m[i] = true;
        return m[i] = false;
    }

    // APPROACH 3: Bottom-up DP from the right.
    // Time O(n^2)   Space O(n)
    static boolean bottomUpDp(int[] a) {
        int n = a.length;
        boolean[] good = new boolean[n];
        good[n - 1] = true;
        for (int i = n - 2; i >= 0; i--)
            for (int j = i + 1; j <= Math.min(i + a[i], n - 1); j++)
                if (good[j]) { good[i] = true; break; }
        return good[0];
    }

    // APPROACH 4 (OPTIMAL): Greedy - track the farthest reachable index.
    // Time O(n)   Space O(1)
    static boolean greedyFarthest(int[] a) {
        int far = 0;
        for (int i = 0; i < a.length; i++) {
            if (i > far) return false;
            far = Math.max(far, i + a[i]);
            if (far >= a.length - 1) return true;
        }
        return true;
    }

    // APPROACH 5 (OPTIMAL): Greedy from the end - move the "goal" leftwards.
    // Time O(n)   Space O(1)
    static boolean greedyGoal(int[] a) {
        int goal = a.length - 1;
        for (int i = a.length - 2; i >= 0; i--) if (i + a[i] >= goal) goal = i;
        return goal == 0;
    }

    /*
     * TIPS & TRICKS
     *  - Reachability where reachable indices form a CONTIGUOUS range => track the max reach.
     *  - Ladder: recursion -> memo -> table -> O(1) greedy (a classic "DP that collapses").
     *  - Related: 45 Jump Game II (min jumps - BFS levels / greedy window), 1306 Jump Game III (BFS),
     *    1345, 1696, 134 Gas Station (greedy reachability), 1871.
     */

    public static void main(String[] args) {
        int[][] a = {{2, 3, 1, 1, 4}, {3, 2, 1, 0, 4}, {0}, {0, 1}, {1, 0, 1}, {2, 0, 0}, {1, 1, 1, 1}, {5, 0, 0, 0, 0, 0}, {2, 5, 0, 0}};
        boolean[] e = {true, false, true, false, false, true, true, true, true};
        for (int i = 0; i < a.length; i++) {
            ck("backtracking", e[i], backtracking(a[i]));
            ck("memoDp", e[i], memoDp(a[i]));
            ck("bottomUpDp", e[i], bottomUpDp(a[i]));
            ck("greedyFarthest", e[i], greedyFarthest(a[i]));
            ck("greedyGoal", e[i], greedyGoal(a[i]));
        }
        System.out.println("LC 55: all approaches passed");
    }

    private static void ck(String n, boolean e, boolean g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
