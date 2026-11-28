package com.kv.roadmaptracker.d09_backtracking_dp;

// ROADMAP: Day 9 · Backtracking, DP introduction · Stretch 1 of 1

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * =====================================================================================
 * Q058 | LeetCode 51 - N-Queens   [Hard]
 * Topics: Array, Backtracking
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 51 - N-Queens)
 *   https://leetcode.com/problems/n-queens/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   The n-queens puzzle is the problem of placing n queens on an n x n chessboard such that no two queens attack each
 *   other.
 *
 *   Given an integer n, return all distinct solutions to the n-queens puzzle. You may return the answer in any order.
 *
 *   Each solution contains a distinct board configuration of the n-queens' placement, where 'Q' and '.' both indicate a
 *   queen and an empty space, respectively.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: n = 4
 *   Output: [[".Q..","...Q","Q...","..Q."],["..Q.","Q...","...Q",".Q.."]]
 *   Explanation: There exist two distinct solutions to the 4-queens puzzle as shown above
 *
 *   Example 2:
 *
 *   Input: n = 1
 *   Output: [["Q"]]
 *
 *   Constraints:
 *
 *   - 1 <= n <= 9
 *
 * PROBLEM
 *   Place n queens on an n x n board so no two attack each other (same row, column or diagonal).
 *   Return ALL distinct boards ('Q' / '.').   n=4 -> 2 solutions.   Counts for n=1..9: 1,0,0,2,10,4,40,92,352
 *
 * STEP 1: RECOGNISE THE PATTERN  -- BACKTRACKING WITH CONSTRAINT PRUNING
 *   Exactly one queen per row => decide the COLUMN row by row. A placement (r, c) is legal iff:
 *       column c is free, diagonal (r - c) is free, anti-diagonal (r + c) is free.
 *   Track the three sets in O(1) lookups (boolean arrays or bitmasks) instead of scanning the board.
 *   Standard shape: place -> recurse(r + 1) -> un-place.
 *
 * STEP 2: EDGE CASES
 *   - n = 1 -> [["Q"]] ; n = 2, 3 -> [] ; large n only for counting (n = 9: 352 boards)
 *   - diagonal index: r - c can be negative -> add (n - 1)
 *   - snapshot the board when r == n (copy the strings, not a reference)
 */
public class S01_LC0051_NQueens {

    // APPROACH 1: Backtracking, legality checked by scanning the previous rows (slow check).
    // Time O(n! * n)   Space O(n)
    static List<List<String>> naiveScan(int n) {
        List<List<String>> res = new ArrayList<>();
        place(n, 0, new int[n], res);
        return res;
    }

    private static void place(int n, int row, int[] colOf, List<List<String>> res) {
        if (row == n) { res.add(render(colOf)); return; }
        for (int c = 0; c < n; c++) {
            boolean ok = true;
            for (int r = 0; r < row && ok; r++)
                if (colOf[r] == c || Math.abs(colOf[r] - c) == row - r) ok = false;     // same column or diagonal
            if (ok) { colOf[row] = c; place(n, row + 1, colOf, res); }
        }
    }

    // APPROACH 2 (standard): Backtracking with boolean arrays for columns / diagonals / anti-diagonals.
    // Time O(n!)   Space O(n)
    static List<List<String>> booleanArrays(int n) {
        List<List<String>> res = new ArrayList<>();
        solve(n, 0, new int[n], new boolean[n], new boolean[2 * n - 1], new boolean[2 * n - 1], res);
        return res;
    }

    private static void solve(int n, int r, int[] colOf, boolean[] col, boolean[] diag, boolean[] anti, List<List<String>> res) {
        if (r == n) { res.add(render(colOf)); return; }
        for (int c = 0; c < n; c++) {
            int d = r - c + n - 1, a = r + c;
            if (col[c] || diag[d] || anti[a]) continue;
            col[c] = diag[d] = anti[a] = true;
            colOf[r] = c;
            solve(n, r + 1, colOf, col, diag, anti, res);
            col[c] = diag[d] = anti[a] = false;                  // un-place
        }
    }

    // APPROACH 3 (OPTIMAL for counting): Bitmask backtracking - the fastest known simple approach.
    // `avail` = columns still safe in this row; lowest set bit = next candidate.
    // Time O(n!) with tiny constants   Space O(n)
    static int bitmaskCount(int n) { return count(n, 0, 0, 0, 0); }

    private static int count(int n, int row, int cols, int d1, int d2) {
        if (row == n) return 1;
        int total = 0, avail = ~(cols | d1 | d2) & ((1 << n) - 1);
        while (avail != 0) {
            int bit = avail & -avail;                             // pick the lowest available column
            avail -= bit;
            total += count(n, row + 1, cols | bit, (d1 | bit) << 1, (d2 | bit) >> 1);
        }
        return total;
    }

    private static List<String> render(int[] colOf) {
        int n = colOf.length;
        List<String> board = new ArrayList<>();
        for (int r = 0; r < n; r++) {
            char[] row = new char[n];
            Arrays.fill(row, '.');
            row[colOf[r]] = 'Q';
            board.add(new String(row));
        }
        return board;
    }

    /*
     * TIPS & TRICKS
     *  - Row-by-row placement + O(1) conflict checks is THE template for constraint problems
     *    (also 37 Sudoku Solver, 52 N-Queens II, 1239, 698).
     *  - Diagonal identities: cells on the same "\" diagonal share (r - c); on the same "/" share (r + c).
     *  - Symmetry: for counting you can solve the left half and double (minor speed-up).
     *  - Bitmask version: shift d1 left and d2 right when moving to the next row.
     *  - Related: 52, 37, 36 Valid Sudoku, 79 Word Search, 291, 980 Unique Paths III, 1307.
     */

    static boolean valid(List<String> b) {
        int n = b.size();
        int[] col = new int[n];
        for (int r = 0; r < n; r++) { if (b.get(r).indexOf('Q') != b.get(r).lastIndexOf('Q')) return false; col[r] = b.get(r).indexOf('Q'); if (col[r] < 0) return false; }
        for (int i = 0; i < n; i++) for (int j = i + 1; j < n; j++) if (col[i] == col[j] || Math.abs(col[i] - col[j]) == j - i) return false;
        return true;
    }

    public static void main(String[] args) {
        int[] expected = {1, 0, 0, 2, 10, 4, 40, 92, 352};
        for (int n = 1; n <= 9; n++) {
            int e = expected[n - 1];
            if (n <= 8) {
                List<List<String>> a = naiveScan(n), b = booleanArrays(n);
                if (a.size() != e || b.size() != e || !a.equals(b)) throw new AssertionError("boards n=" + n);
                for (List<String> board : b) if (!valid(board)) throw new AssertionError("invalid board n=" + n);
            }
            if (bitmaskCount(n) != e) throw new AssertionError("bitmask n=" + n);
        }
        if (!booleanArrays(4).get(0).equals(Arrays.asList(".Q..", "...Q", "Q...", "..Q."))) throw new AssertionError("n=4 first solution");
        System.out.println("LC 51: all approaches passed");
    }
}
