package com.kv.roadmaptracker.d12_greedy_bits_math;

// ROADMAP: Day 12 · Greedy, bits, math, matrix · Core 9 of 10

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * =====================================================================================
 * Q095 | LeetCode 54 - Spiral Matrix   [Medium]
 * Topics: Array, Matrix, Simulation
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 54 - Spiral Matrix)
 *   https://leetcode.com/problems/spiral-matrix/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an m x n matrix, return all elements of the matrix in spiral order.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: matrix = [[1,2,3],[4,5,6],[7,8,9]]
 *   Output: [1,2,3,6,9,8,7,4,5]
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: matrix = [[1,2,3,4],[5,6,7,8],[9,10,11,12]]
 *   Output: [1,2,3,4,8,12,11,10,9,5,6,7]
 *
 *   Constraints:
 *
 *   - m == matrix.length
 *   - n == matrix[i].length
 *   - 1 <= m, n <= 10
 *   - -100 <= matrix[i][j] <= 100
 *
 * PROBLEM
 *   Return all elements of an m x n matrix in spiral (clockwise) order.
 *   [[1,2,3],[4,5,6],[7,8,9]] -> [1,2,3,6,9,8,7,4,5]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- pure SIMULATION
 *   Three standard ways to implement the walk, from "obviously correct" to "no extra memory":
 *     (a) walk with a DIRECTION vector (right, down, left, up); turn when the next cell is out of range or
 *         already visited (needs a visited matrix)
 *     (b) shrink four BOUNDARIES (top, bottom, left, right) after finishing each side - no visited array
 *     (c) peel LAYERS: for layer k traverse the rectangle ring; guard the degenerate rings (single row /
 *         single column) so nothing is read twice.
 *
 * STEP 2: EDGE CASES
 *   - single row / single column ; 1x1 ; empty matrix
 *   - non-square (3x4, 4x3) - the classic duplicate-element bug appears when only one row/column remains
 *   - after traversing top and right sides, check top <= bottom / left <= right BEFORE bottom and left
 */
public class C09_LC0054_SpiralMatrix {

    // APPROACH 1: Direction vectors + visited matrix.
    // Time O(m*n)   Space O(m*n)
    static List<Integer> directionVisited(int[][] m) {
        List<Integer> res = new ArrayList<>();
        if (m.length == 0) return res;
        int R = m.length, C = m[0].length, r = 0, c = 0, d = 0;
        int[] dr = {0, 1, 0, -1}, dc = {1, 0, -1, 0};
        boolean[][] seen = new boolean[R][C];
        for (int i = 0; i < R * C; i++) {
            res.add(m[r][c]);
            seen[r][c] = true;
            int nr = r + dr[d], nc = c + dc[d];
            if (nr < 0 || nc < 0 || nr >= R || nc >= C || seen[nr][nc]) {      // turn clockwise
                d = (d + 1) % 4;
                nr = r + dr[d];
                nc = c + dc[d];
            }
            r = nr;
            c = nc;
        }
        return res;
    }

    // APPROACH 2 (OPTIMAL, standard): Shrinking boundaries.
    // Time O(m*n)   Space O(1) besides output
    static List<Integer> boundaries(int[][] m) {
        List<Integer> res = new ArrayList<>();
        if (m.length == 0) return res;
        int top = 0, bottom = m.length - 1, left = 0, right = m[0].length - 1;
        while (top <= bottom && left <= right) {
            for (int c = left; c <= right; c++) res.add(m[top][c]);            // top side, left -> right
            for (int r = top + 1; r <= bottom; r++) res.add(m[r][right]);      // right side, top -> bottom
            if (top < bottom && left < right) {                                // otherwise these would repeat
                for (int c = right - 1; c >= left; c--) res.add(m[bottom][c]); // bottom side, right -> left
                for (int r = bottom - 1; r > top; r--) res.add(m[r][left]);    // left side, bottom -> top
            }
            top++; bottom--; left++; right--;
        }
        return res;
    }

    // APPROACH 3: Layer by layer with explicit ring bounds (same thing in "onion" form).
    // Time O(m*n)   Space O(1) besides output
    static List<Integer> layers(int[][] m) {
        List<Integer> res = new ArrayList<>();
        if (m.length == 0) return res;
        int R = m.length, C = m[0].length;
        for (int k = 0; k < (Math.min(R, C) + 1) / 2; k++) {
            int r1 = k, r2 = R - 1 - k, c1 = k, c2 = C - 1 - k;
            for (int c = c1; c <= c2; c++) res.add(m[r1][c]);
            for (int r = r1 + 1; r <= r2; r++) res.add(m[r][c2]);
            if (r1 < r2 && c1 < c2) {
                for (int c = c2 - 1; c > c1; c--) res.add(m[r2][c]);
                for (int r = r2; r > r1; r--) res.add(m[r][c1]);
            }
        }
        return res;
    }

    /*
     * TIPS & TRICKS
     *  - Boundary-shrinking is the least error-prone: after each side, adjust the corresponding boundary.
     *  - The guard `top < bottom && left < right` (or re-check inside) stops a single row/column from being
     *    traversed twice.
     *  - Direction arrays {0,1,0,-1}/{1,0,-1,0} + "turn when blocked" generalise to 59 Spiral Matrix II,
     *    885 Spiral Matrix III, 2326 Spiral Matrix IV, 498 Diagonal Traverse.
     *  - Related: 48 Rotate Image, 73 Set Matrix Zeroes, 6 Zigzag Conversion, 289 Game of Life.
     */

    public static void main(String[] args) {
        int[][][] t = {
            {{1, 2, 3}, {4, 5, 6}, {7, 8, 9}}, {{1, 2, 3, 4}, {5, 6, 7, 8}, {9, 10, 11, 12}}, {{1}}, {{1, 2, 3}}, {{1}, {2}, {3}},
            {{1, 2}, {3, 4}, {5, 6}}, {{1, 2, 3}, {4, 5, 6}, {7, 8, 9}, {10, 11, 12}}, {}
        };
        String[] e = {"[1, 2, 3, 6, 9, 8, 7, 4, 5]", "[1, 2, 3, 4, 8, 12, 11, 10, 9, 5, 6, 7]", "[1]", "[1, 2, 3]", "[1, 2, 3]", "[1, 2, 4, 6, 5, 3]",
            "[1, 2, 3, 6, 9, 12, 11, 10, 7, 4, 5, 8]", "[]"};
        for (int i = 0; i < t.length; i++) {
            ck("directionVisited", e[i], directionVisited(t[i]));
            ck("boundaries", e[i], boundaries(t[i]));
            ck("layers", e[i], layers(t[i]));
        }
        System.out.println("LC 54: all approaches passed");
    }

    private static void ck(String n, String e, List<Integer> g) { if (!e.equals(g.toString())) throw new AssertionError(n + " expected " + e + " got " + g); }
}
