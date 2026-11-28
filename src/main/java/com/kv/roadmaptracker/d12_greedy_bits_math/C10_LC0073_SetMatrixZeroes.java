package com.kv.roadmaptracker.d12_greedy_bits_math;

// ROADMAP: Day 12 · Greedy, bits, math, matrix · Core 10 of 10

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * =====================================================================================
 * Q202 | LeetCode 73 - Set Matrix Zeroes   [Medium]
 * Topics: Array, Hash Table, Matrix
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 73 - Set Matrix Zeroes)
 *   https://leetcode.com/problems/set-matrix-zeroes/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an m x n integer matrix matrix, if an element is 0, set its entire row and column to 0's.
 *
 *   You must do it in place.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: matrix = [[1,1,1],[1,0,1],[1,1,1]]
 *   Output: [[1,0,1],[0,0,0],[1,0,1]]
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: matrix = [[0,1,2,0],[3,4,5,2],[1,3,1,5]]
 *   Output: [[0,0,0,0],[0,4,5,0],[0,3,1,0]]
 *
 *   Constraints:
 *
 *   - m == matrix.length
 *   - n == matrix[0].length
 *   - 1 <= m, n <= 200
 *   - -2^31 <= matrix[i][j] <= 2^31 - 1
 *
 *   Follow up:
 *
 *   - A straightforward solution using O(mn) space is probably a bad idea.
 *   - A simple improvement uses O(m + n) space, but still not the best solution.
 *   - Could you devise a constant space solution?
 *
 * PROBLEM
 *   If an element of an m x n matrix is 0, set its ENTIRE row and column to 0. Do it IN PLACE.
 *   [[1,1,1],[1,0,1],[1,1,1]] -> [[1,0,1],[0,0,0],[1,0,1]]
 *   Follow-up: O(1) extra space.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- record first, modify later (never zero while scanning!)
 *   Zeroing a row immediately would create NEW zeros that you later mistake for original ones. So first RECORD which
 *   rows/columns contain a zero, then apply. Space ladder:
 *     O(m*n): copy of the matrix           O(m + n): two boolean arrays / sets
 *     O(1): use the FIRST ROW and FIRST COLUMN of the matrix itself as the marker arrays, plus two booleans remembering
 *           whether the first row / first column themselves contained a zero originally.
 *   Order for the O(1) version: (1) note the first row/col status, (2) mark through the inner cells, (3) zero the inner
 *   cells from the markers, (4) finally zero the first row / column if they were flagged.
 *
 * STEP 2: EDGE CASES
 *   - a zero in the first row or first column (the marker cells overlap with data - that is why step 1 exists)
 *   - 1xN or Nx1 matrices ; all zeros ; no zeros ; the zero at (0,0)
 *   - process the first row/column LAST (otherwise you destroy the markers)
 */
public class C10_LC0073_SetMatrixZeroes {

    // APPROACH 1: Copy the matrix; for each zero in the copy blank its row and column in the original.
    // Time O(m*n*(m+n))   Space O(m*n)
    static void bruteForce(int[][] m) {
        int R = m.length, C = m[0].length;
        int[][] copy = new int[R][];
        for (int i = 0; i < R; i++) copy[i] = m[i].clone();
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++)
                if (copy[r][c] == 0) { for (int k = 0; k < C; k++) m[r][k] = 0; for (int k = 0; k < R; k++) m[k][c] = 0; }
    }

    // APPROACH 2: Two sets (rows with a zero, columns with a zero).
    // Time O(m*n)   Space O(m + n)
    static void rowColSets(int[][] m) {
        int R = m.length, C = m[0].length;
        Set<Integer> rows = new HashSet<>(), cols = new HashSet<>();
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) if (m[r][c] == 0) { rows.add(r); cols.add(c); }
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) if (rows.contains(r) || cols.contains(c)) m[r][c] = 0;
    }

    // APPROACH 3 (OPTIMAL): O(1) space - the first row and first column store the flags.
    // Time O(m*n)   Space O(1)
    static void constantSpace(int[][] m) {
        int R = m.length, C = m[0].length;
        boolean firstRowZero = false, firstColZero = false;
        for (int c = 0; c < C; c++) if (m[0][c] == 0) firstRowZero = true;
        for (int r = 0; r < R; r++) if (m[r][0] == 0) firstColZero = true;
        for (int r = 1; r < R; r++)                                         // use row 0 / column 0 as markers
            for (int c = 1; c < C; c++) if (m[r][c] == 0) { m[r][0] = 0; m[0][c] = 0; }
        for (int r = 1; r < R; r++)                                         // apply the markers to the inner cells
            for (int c = 1; c < C; c++) if (m[r][0] == 0 || m[0][c] == 0) m[r][c] = 0;
        if (firstRowZero) for (int c = 0; c < C; c++) m[0][c] = 0;          // the first row / column LAST
        if (firstColZero) for (int r = 0; r < R; r++) m[r][0] = 0;
    }

    /*
     * TIPS & TRICKS
     *  - "Mark the whole row/column of every X" => first collect, then apply. Never apply while scanning.
     *  - O(1) space: reuse the first row/column as the storage for the marker arrays; save their own original state in
     *    two booleans and process them at the END.
     *  - Same "in-place bookkeeping inside the data" trick: 41 First Missing Positive (Q089), 442, 287 negation marks,
     *    289 Game of Life (encode old/new state in different bits).
     *  - Related: 48 Rotate Image (Q159), 54 Spiral Matrix (Q095), 289, 2397, 1861.
     */

    private static int[][] copy(int[][] m) { int[][] c = new int[m.length][]; for (int i = 0; i < m.length; i++) c[i] = m[i].clone(); return c; }

    public static void main(String[] args) {
        int[][][] in = {{{1, 1, 1}, {1, 0, 1}, {1, 1, 1}}, {{0, 1, 2, 0}, {3, 4, 5, 2}, {1, 3, 1, 5}}, {{0}}, {{1}}, {{1, 0}}, {{1}, {0}}, {{1, 2}, {3, 4}}, {{0, 0}, {0, 0}}, {{1, 2, 0}, {4, 5, 6}, {7, 8, 9}}, {{1, 1}, {0, 1}}};
        int[][][] e = {{{1, 0, 1}, {0, 0, 0}, {1, 0, 1}}, {{0, 0, 0, 0}, {0, 4, 5, 0}, {0, 3, 1, 0}}, {{0}}, {{1}}, {{0, 0}}, {{0}, {0}}, {{1, 2}, {3, 4}}, {{0, 0}, {0, 0}}, {{0, 0, 0}, {4, 5, 0}, {7, 8, 0}}, {{0, 1}, {0, 0}}};
        for (int i = 0; i < in.length; i++) {
            int[][] a = copy(in[i]), b = copy(in[i]), c = copy(in[i]);
            bruteForce(a); rowColSets(b); constantSpace(c);
            ck("bruteForce", e[i], a); ck("rowColSets", e[i], b); ck("constantSpace", e[i], c);
        }
        System.out.println("LC 73: all approaches passed");
    }

    private static void ck(String n, int[][] e, int[][] g) { if (!Arrays.deepEquals(e, g)) throw new AssertionError(n + " expected " + Arrays.deepToString(e) + " got " + Arrays.deepToString(g)); }
}
