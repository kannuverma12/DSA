package com.kv.google3months;

/**
 * =====================================================================================
 * Q115 | LeetCode 74 - Search a 2D Matrix   [Medium]
 * Topics: Array, Binary Search, Matrix
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 74 - Search a 2D Matrix)
 *   https://leetcode.com/problems/search-a-2d-matrix/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an m x n integer matrix matrix with the following two properties:
 *
 *   - Each row is sorted in non-decreasing order.
 *   - The first integer of each row is greater than the last integer of the previous row.
 *
 *   Given an integer target, return true if target is in matrix or false otherwise.
 *
 *   You must write a solution in O(log(m * n)) time complexity.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: matrix = [[1,3,5,7],[10,11,16,20],[23,30,34,60]], target = 3
 *   Output: true
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: matrix = [[1,3,5,7],[10,11,16,20],[23,30,34,60]], target = 13
 *   Output: false
 *
 *   Constraints:
 *
 *   - m == matrix.length
 *   - n == matrix[i].length
 *   - 1 <= m, n <= 100
 *   - -10^4 <= matrix[i][j], target <= 10^4
 *
 * PROBLEM
 *   m x n matrix where every row is sorted ascending AND the first element of each row is greater than
 *   the last element of the previous row. Does `target` exist? Required: O(log(m * n)).
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the matrix is ONE sorted array in disguise
 *   Reading row by row gives a fully sorted sequence of m * n numbers. Binary search over the flat index
 *   [0, m*n) and translate an index to coordinates: row = idx / n, col = idx % n. No need to build the
 *   flattened array.
 *   (Different problem 240 "Search a 2D Matrix II" has rows AND columns sorted independently - there the
 *   O(m + n) STAIRCASE walk from the top-right corner is the answer. Know both.)
 *
 * STEP 2: EDGE CASES
 *   - 1 x 1 matrix ; single row / column ; target smaller than the first / larger than the last element
 *   - empty matrix (m = 0) or empty rows
 *   - use mid = lo + (hi - lo) / 2 ; m * n can approach 10^4 here but keep overflow in mind
 */
public class Q115_LC0074_SearchA2DMatrix {

    // APPROACH 1: Linear scan of all cells.
    // Time O(m * n)   Space O(1)
    static boolean linear(int[][] m, int target) {
        for (int[] row : m) for (int x : row) if (x == target) return true;
        return false;
    }

    // APPROACH 2: Binary search for the row (by first/last element), then binary search inside it.
    // Time O(log m + log n)   Space O(1)
    static boolean twoBinarySearches(int[][] m, int target) {
        if (m.length == 0 || m[0].length == 0) return false;
        int lo = 0, hi = m.length - 1, row = -1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (target < m[mid][0]) hi = mid - 1;
            else if (target > m[mid][m[mid].length - 1]) lo = mid + 1;
            else { row = mid; break; }
        }
        if (row == -1) return false;
        lo = 0;
        hi = m[row].length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            if (m[row][mid] == target) return true;
            if (m[row][mid] < target) lo = mid + 1; else hi = mid - 1;
        }
        return false;
    }

    // APPROACH 3 (OPTIMAL, elegant): One binary search over the virtual flattened array.
    // Time O(log(m * n))   Space O(1)
    static boolean flattenedBinarySearch(int[][] m, int target) {
        if (m.length == 0 || m[0].length == 0) return false;
        int cols = m[0].length, lo = 0, hi = m.length * cols - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2, v = m[mid / cols][mid % cols];
            if (v == target) return true;
            if (v < target) lo = mid + 1; else hi = mid - 1;
        }
        return false;
    }

    // APPROACH 4: Staircase from the top-right corner (works here AND for LC 240, but O(m + n)).
    // Time O(m + n)   Space O(1)
    static boolean staircase(int[][] m, int target) {
        if (m.length == 0 || m[0].length == 0) return false;
        int r = 0, c = m[0].length - 1;
        while (r < m.length && c >= 0) {
            if (m[r][c] == target) return true;
            if (m[r][c] > target) c--; else r++;                 // too big: drop the column; too small: drop the row
        }
        return false;
    }

    /*
     * TIPS & TRICKS
     *  - A matrix whose rows chain into one sorted order is a 1D sorted array: map idx -> (idx / cols,
     *    idx % cols) and run an ordinary binary search.
     *  - Only rows sorted AND columns sorted (240) => staircase from a corner: each step discards a whole
     *    row or column.
     *  - Which corner? One where moving in one direction increases and the other decreases (top-right or
     *    bottom-left), never top-left.
     *  - Related: 240, 378 Kth Smallest in a Sorted Matrix, 33, 34, 162, 1351, 2022 Convert 1D Array to 2D.
     */

    public static void main(String[] args) {
        int[][] m = {{1, 3, 5, 7}, {10, 11, 16, 20}, {23, 30, 34, 60}};
        for (int target = -5; target <= 70; target++) {
            boolean e = linear(m, target);
            ck("twoBinarySearches", e, twoBinarySearches(m, target));
            ck("flattened", e, flattenedBinarySearch(m, target));
            ck("staircase", e, staircase(m, target));
        }
        ck("target 3", true, flattenedBinarySearch(m, 3));
        ck("target 13", false, flattenedBinarySearch(m, 13));
        int[][][] edge = {{{1}}, {{1, 3}}, {{1}, {3}}, {{}}, {}};
        for (int[][] x : edge) for (int target = 0; target <= 4; target++) {
            boolean e = linear(x, target);
            ck("edge two", e, twoBinarySearches(x, target));
            ck("edge flat", e, flattenedBinarySearch(x, target));
            ck("edge stair", e, staircase(x, target));
        }
        System.out.println("LC 74: all approaches passed");
    }

    private static void ck(String n, boolean e, boolean g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
