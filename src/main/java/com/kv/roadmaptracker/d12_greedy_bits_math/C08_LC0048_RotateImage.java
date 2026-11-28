package com.kv.roadmaptracker.d12_greedy_bits_math;

// ROADMAP: Day 12 · Greedy, bits, math, matrix · Core 8 of 10

import java.util.Arrays;

/**
 * =====================================================================================
 * Q159 | LeetCode 48 - Rotate Image   [Medium]
 * Topics: Array, Math, Matrix
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 48 - Rotate Image)
 *   https://leetcode.com/problems/rotate-image/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an n x n 2D matrix representing an image, rotate the image by 90 degrees (clockwise).
 *
 *   You have to rotate the image in-place, which means you have to modify the input 2D matrix directly. DO NOT allocate
 *   another 2D matrix and do the rotation.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: matrix = [[1,2,3],[4,5,6],[7,8,9]]
 *   Output: [[7,4,1],[8,5,2],[9,6,3]]
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: matrix = [[5,1,9,11],[2,4,8,10],[13,3,6,7],[15,14,12,16]]
 *   Output: [[15,13,2,5],[14,3,4,1],[12,6,8,9],[16,7,10,11]]
 *
 *   Constraints:
 *
 *   - n == matrix.length == matrix[i].length
 *   - 1 <= n <= 20
 *   - -1000 <= matrix[i][j] <= 1000
 *
 * PROBLEM
 *   Rotate an n x n matrix 90 degrees CLOCKWISE, IN PLACE (do not allocate another matrix).
 *   [[1,2,3],[4,5,6],[7,8,9]] -> [[7,4,1],[8,5,2],[9,6,3]]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- index mapping, then decompose into simpler in-place operations
 *   Clockwise rotation maps cell (r, c) -> (c, n-1-r). Doing that directly overwrites cells before they are read.
 *   Three in-place strategies:
 *     (a) TRANSPOSE then REVERSE EACH ROW:   (r,c) -> (c,r) -> (c, n-1-r)   <- easiest to remember
 *     (b) FOUR-WAY CYCLE SWAP: process the matrix ring by ring; each group of four cells
 *         (r,c) -> (c,n-1-r) -> (n-1-r,n-1-c) -> (n-1-c,r) rotates in one go
 *     (c) REVERSE UP-DOWN then TRANSPOSE (the same result)
 *   Counter-clockwise = reverse each row first, then transpose (or transpose then reverse columns).
 *
 * STEP 2: EDGE CASES
 *   - 1x1 (nothing to do) ; 2x2 ; odd n (the center cell stays fixed)
 *   - transposing must visit only the upper triangle (c > r) or you swap twice and undo the work
 *   - four-way swap loop bounds: rows 0..n/2-1, columns r..n-r-2 (avoid revisiting the 4 cells)
 */
public class C08_LC0048_RotateImage {

    // APPROACH 1: Allocate a new matrix and copy with the mapping (violates the in-place rule - shows the formula).
    // Time O(n^2)   Space O(n^2)
    static void extraMatrix(int[][] m) {
        int n = m.length;
        int[][] copy = new int[n][n];
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) copy[c][n - 1 - r] = m[r][c];
        for (int r = 0; r < n; r++) System.arraycopy(copy[r], 0, m[r], 0, n);
    }

    // APPROACH 2 (OPTIMAL, easiest): Transpose, then reverse every row.
    // Time O(n^2)   Space O(1)
    static void transposeAndReverse(int[][] m) {
        int n = m.length;
        for (int r = 0; r < n; r++)
            for (int c = r + 1; c < n; c++) { int t = m[r][c]; m[r][c] = m[c][r]; m[c][r] = t; }
        for (int[] row : m) for (int i = 0, j = n - 1; i < j; i++, j--) { int t = row[i]; row[i] = row[j]; row[j] = t; }
    }

    // APPROACH 3 (OPTIMAL, one pass): Rotate four cells at a time, ring by ring.
    // Time O(n^2)   Space O(1)
    static void fourWayCycle(int[][] m) {
        int n = m.length;
        for (int r = 0; r < n / 2; r++)
            for (int c = r; c < n - 1 - r; c++) {
                int tmp = m[r][c];
                m[r][c] = m[n - 1 - c][r];                         // left column goes to the top row
                m[n - 1 - c][r] = m[n - 1 - r][n - 1 - c];         // bottom row goes to the left column
                m[n - 1 - r][n - 1 - c] = m[c][n - 1 - r];         // right column goes to the bottom row
                m[c][n - 1 - r] = tmp;                             // top row goes to the right column
            }
    }

    // APPROACH 4: Reverse the rows top-to-bottom, then transpose.
    // Time O(n^2)   Space O(1)
    static void reverseRowsAndTranspose(int[][] m) {
        int n = m.length;
        for (int i = 0, j = n - 1; i < j; i++, j--) { int[] t = m[i]; m[i] = m[j]; m[j] = t; }
        for (int r = 0; r < n; r++)
            for (int c = r + 1; c < n; c++) { int t = m[r][c]; m[r][c] = m[c][r]; m[c][r] = t; }
    }

    /*
     * TIPS & TRICKS
     *  - Rotations/reflections compose from TRANSPOSE (swap across the diagonal) and REVERSAL:
     *      clockwise 90 = transpose + reverse each row ; counter-clockwise 90 = transpose + reverse each column
     *      180 = reverse rows + reverse columns.
     *  - Transpose only the upper triangle (c > r).
     *  - Four-way swap derivation: write (r, c) -> (c, n-1-r) four times to find the cycle.
     *  - Related: 54 Spiral Matrix (Q095), 867 Transpose Matrix, 189 Rotate Array (reversal trick), 835 Image Overlap
     *    (Q093), 1886 Determine Whether Matrix Can Be Obtained By Rotation, 2022.
     */

    private static int[][] sample(int n) {
        int[][] m = new int[n][n];
        int k = 1;
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) m[r][c] = k++;
        return m;
    }

    public static void main(String[] args) {
        for (int n = 1; n <= 7; n++) {
            int[][] e = sample(n);
            extraMatrix(e);
            int[][] a = sample(n); transposeAndReverse(a); ck("transposeAndReverse", e, a);
            int[][] b = sample(n); fourWayCycle(b); ck("fourWayCycle", e, b);
            int[][] c = sample(n); reverseRowsAndTranspose(c); ck("reverseRowsAndTranspose", e, c);
            int[][] d = sample(n);                                          // four rotations return the original
            for (int i = 0; i < 4; i++) fourWayCycle(d);
            ck("360 degrees", sample(n), d);
        }
        int[][] known = {{1, 2, 3}, {4, 5, 6}, {7, 8, 9}};
        transposeAndReverse(known);
        ck("known 3x3", new int[][] {{7, 4, 1}, {8, 5, 2}, {9, 6, 3}}, known);
        System.out.println("LC 48: all approaches passed");
    }

    private static void ck(String n, int[][] e, int[][] g) { if (!Arrays.deepEquals(e, g)) throw new AssertionError(n + " expected " + Arrays.deepToString(e) + " got " + Arrays.deepToString(g)); }
}
