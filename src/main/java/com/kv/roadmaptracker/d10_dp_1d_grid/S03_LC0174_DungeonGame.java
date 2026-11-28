package com.kv.roadmaptracker.d10_dp_1d_grid;

// ROADMAP: Day 10 · DP: 1-D, grid, knapsack · Stretch 3 of 3

import java.util.Arrays;

/**
 * =====================================================================================
 * Q128 | LeetCode 174 - Dungeon Game   [Hard]
 * Topics: Array, Dynamic Programming, Matrix
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 174 - Dungeon Game)
 *   https://leetcode.com/problems/dungeon-game/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   The demons had captured the princess and imprisoned her in the bottom-right corner of a dungeon. The dungeon consists
 *   of m x n rooms laid out in a 2D grid. Our valiant knight was initially positioned in the top-left room and must fight
 *   his way through dungeon to rescue the princess.
 *
 *   The knight has an initial health point represented by a positive integer. If at any point his health point drops to 0
 *   or below, he dies immediately.
 *
 *   Some of the rooms are guarded by demons (represented by negative integers), so the knight loses health upon entering
 *   these rooms; other rooms are either empty (represented as 0) or contain magic orbs that increase the knight's health
 *   (represented by positive integers).
 *
 *   To reach the princess as quickly as possible, the knight decides to move only rightward or downward in each step.
 *
 *   Return the knight's minimum initial health so that he can rescue the princess.
 *
 *   Note that any room can contain threats or power-ups, even the first room the knight enters and the bottom-right room
 *   where the princess is imprisoned.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: dungeon = [[-2,-3,3],[-5,-10,1],[10,30,-5]]
 *   Output: 7
 *   Explanation: The initial health of the knight must be at least 7 if he follows the optimal path: RIGHT-> RIGHT -> DOWN
 *   -> DOWN.
 *
 *   Example 2:
 *
 *   Input: dungeon = [[0]]
 *   Output: 1
 *
 *   Constraints:
 *
 *   - m == dungeon.length
 *   - n == dungeon[i].length
 *   - 1 <= m, n <= 200
 *   - -1000 <= dungeon[i][j] <= 1000
 *
 * PROBLEM
 *   dungeon[r][c] > 0 heals, < 0 damages. The knight starts at the top-left with some initial health, moves
 *   only RIGHT or DOWN, and dies if health drops to 0 or below at ANY moment. Return the minimum initial
 *   health to reach the bottom-right princess.   [[-2,-3,3],[-5,-10,1],[10,30,-5]] -> 7
 *
 * STEP 1: RECOGNISE THE PATTERN  -- DP BACKWARDS (from the target)
 *   A forward DP that tracks "best current health" fails: maximising the running health at a cell does not
 *   minimise the START requirement (a low-health path may be forced to pick up a big heal later). Reverse
 *   the question: need[r][c] = the MINIMUM health the knight must have when ARRIVING at (r, c).
 *        need[r][c] = max(1, min(need[r+1][c], need[r][c+1]) - dungeon[r][c])
 *   Base: the princess cell: need = max(1, 1 - dungeon[R-1][C-1]).  Answer = need[0][0].
 *   "Work backwards from the goal when the constraint is on the PREFIX (health must stay >= 1)".
 *
 * STEP 2: EDGE CASES
 *   - 1x1 dungeon (positive or negative) ; a dungeon of all positives -> answer 1 (minimum is 1)
 *   - the max(1, ...) clamp (health must never be < 1 on entry)
 *   - single row / single column (only one neighbour)
 *   - use INF padding for the cells outside the grid
 */
public class S03_LC0174_DungeonGame {

    // APPROACH 1: Plain recursion backwards (from each cell, what must I have on entry).
    // Time O(2^(R+C))   Space O(R + C)
    static int recursion(int[][] d) { return rec(d, 0, 0); }

    private static int rec(int[][] d, int r, int c) {
        int R = d.length, C = d[0].length;
        if (r == R - 1 && c == C - 1) return Math.max(1, 1 - d[r][c]);
        int next = Math.min(r + 1 < R ? rec(d, r + 1, c) : Integer.MAX_VALUE, c + 1 < C ? rec(d, r, c + 1) : Integer.MAX_VALUE);
        return Math.max(1, next - d[r][c]);
    }

    // APPROACH 2: Top-down memoisation.
    // Time O(R*C)   Space O(R*C)
    static int memo(int[][] d) {
        int[][] m = new int[d.length][d[0].length];
        for (int[] row : m) Arrays.fill(row, -1);
        return top(d, 0, 0, m);
    }

    private static int top(int[][] d, int r, int c, int[][] m) {
        int R = d.length, C = d[0].length;
        if (m[r][c] != -1) return m[r][c];
        if (r == R - 1 && c == C - 1) return m[r][c] = Math.max(1, 1 - d[r][c]);
        int next = Math.min(r + 1 < R ? top(d, r + 1, c, m) : Integer.MAX_VALUE, c + 1 < C ? top(d, r, c + 1, m) : Integer.MAX_VALUE);
        return m[r][c] = Math.max(1, next - d[r][c]);
    }

    // APPROACH 3: Bottom-up 2D table filled from the bottom-right corner.
    // Time O(R*C)   Space O(R*C)
    static int dp2D(int[][] d) {
        int R = d.length, C = d[0].length;
        int[][] need = new int[R + 1][C + 1];
        for (int[] row : need) Arrays.fill(row, Integer.MAX_VALUE);
        need[R][C - 1] = need[R - 1][C] = 1;                              // virtual cells next to the princess: needs 1
        for (int r = R - 1; r >= 0; r--)
            for (int c = C - 1; c >= 0; c--)
                need[r][c] = Math.max(1, Math.min(need[r + 1][c], need[r][c + 1]) - d[r][c]);
        return need[0][0];
    }

    // APPROACH 4 (OPTIMAL space): One rolling row.
    // Time O(R*C)   Space O(C)
    static int dp1D(int[][] d) {
        int R = d.length, C = d[0].length;
        int[] need = new int[C + 1];
        Arrays.fill(need, Integer.MAX_VALUE);
        need[C - 1] = 1;
        for (int r = R - 1; r >= 0; r--)
            for (int c = C - 1; c >= 0; c--)
                need[c] = Math.max(1, Math.min(need[c], need[c + 1]) - d[r][c]);   // need[c] currently holds the cell below
        return need[0];
    }

    /*
     * TIPS & TRICKS
     *  - Constraint "never drop below X along the path" => DP BACKWARDS: compute the minimum health needed on
     *    ENTRY to each cell. Forward DP loses information because two different histories are not comparable.
     *  - Clamp with max(1, ...) at every cell; the answer's minimum is 1.
     *  - Pad with INF so border cells have only one real neighbour (min picks the real one).
     *  - Related: 64 Minimum Path Sum, 62/63 Unique Paths, 120 Triangle, 931, 741 Cherry Pickup, 1301, 2304.
     */

    public static void main(String[] args) {
        int[][][] t = {
            {{-2, -3, 3}, {-5, -10, 1}, {10, 30, -5}}, {{0}}, {{100}}, {{-3, 5}}, {{1, -3, 3}, {0, -2, 0}, {-3, -3, -3}}, {{-5}}, {{2}, {-3}, {1}}, {{1, 2, 3}, {4, 5, 6}}
        };
        int[] e = {7, 1, 1, 4, 3, 6, 2, 1};
        for (int i = 0; i < t.length; i++) {
            ck("recursion", e[i], recursion(t[i]));
            ck("memo", e[i], memo(t[i]));
            ck("dp2D", e[i], dp2D(t[i]));
            ck("dp1D", e[i], dp1D(t[i]));
        }
        System.out.println("LC 174: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
