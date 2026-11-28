package com.kv.google3months;

import java.util.Arrays;

/**
 * =====================================================================================
 * Q221 | LeetCode 37 - Sudoku Solver   [Hard]
 * Topics: Array, Hash Table, Backtracking, Matrix, Constraint Propagation
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 37 - Sudoku Solver)
 *   https://leetcode.com/problems/sudoku-solver/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Write a program to solve a Sudoku puzzle by filling the empty cells.
 *
 *   A sudoku solution must satisfy all of the following rules:
 *
 *   - Each of the digits 1-9 must occur exactly once in each row.
 *   - Each of the digits 1-9 must occur exactly once in each column.
 *   - Each of the digits 1-9 must occur exactly once in each of the 9 3x3 sub-boxes of the grid.
 *
 *   The '.' character indicates empty cells.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: board = [["5","3",".",".","7",".",".",".","."],["6",".",".","1","9","5",".",".","."],[".","9","8",".",".",".",".","6","."],["8",".",".",".","6",".",".",".","3"],["4",".",".","8",".","3",".",".","1"],["7",".",".",".","2",".",".",".","6"],[".","6",".",".",".",".","2","8","."],[".",".",".","4","1","9",".",".","5"],[".",".",".",".","8",".",".","7","9"]]
 *   Output: [["5","3","4","6","7","8","9","1","2"],["6","7","2","1","9","5","3","4","8"],["1","9","8","3","4","2","5","6","7"],["8","5","9","7","6","1","4","2","3"],["4","2","6","8","5","3","7","9","1"],["7","1","3","9","2","4","8","5","6"],["9","6","1","5","3","7","2","8","4"],["2","8","7","4","1","9","6","3","5"],["3","4","5","2","8","6","1","7","9"]]
 *   Explanation: The input board is shown above and the only valid solution is shown below:
 *
 *   Constraints:
 *
 *   - board.length == 9
 *   - board[i].length == 9
 *   - board[i][j] is a digit or '.'.
 *   - It is guaranteed that the input board has only one solution.
 *
 * PROBLEM
 *   Fill the empty cells ('.') of a 9x9 board so every row, every column and every 3x3 box contains the digits 1-9 exactly
 *   once. The input has exactly one solution. Modify the board in place.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- constraint-satisfaction BACKTRACKING (sibling of Q058 N-Queens)
 *   Choose an empty cell, try each digit that does not conflict, recurse; undo on failure. The only real decisions:
 *     (1) HOW to test a digit fast: three bitmask arrays rows[9], cols[9], boxes[9] (bit d set = digit d used) make the
 *         test O(1) and give the candidate set as ~(row | col | box) & 0x1FF.
 *     (2) WHICH cell to fill next: MRV ("minimum remaining values") = the cell with the FEWEST candidates; failures are
 *         detected earlier and the search tree shrinks dramatically.
 *
 * STEP 2: EDGE CASES
 *   - a cell with ZERO candidates -> backtrack immediately (dead end)
 *   - box index = (r / 3) * 3 + c / 3
 *   - undo EVERY mask and the board cell when backtracking
 *   - the board may be already complete (no empty cells)
 */
public class Q221_LC0037_SudokuSolver {

    // APPROACH 1: Plain backtracking; legality checked by scanning the row, column and box (81 digit lookups each time).
    // Time O(9^empty) worst   Space O(empty)
    static boolean naive(char[][] b) {
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++) {
                if (b[r][c] != '.') continue;
                for (char d = '1'; d <= '9'; d++) {
                    if (!legal(b, r, c, d)) continue;
                    b[r][c] = d;
                    if (naive(b)) return true;
                    b[r][c] = '.';
                }
                return false;                                                       // no digit fits this cell: dead end
            }
        return true;
    }

    private static boolean legal(char[][] b, int r, int c, char d) {
        for (int i = 0; i < 9; i++) {
            if (b[r][i] == d || b[i][c] == d) return false;
            if (b[r / 3 * 3 + i / 3][c / 3 * 3 + i % 3] == d) return false;
        }
        return true;
    }

    // APPROACH 2: Backtracking with bitmasks for O(1) legality tests (cells filled in reading order).
    // Time O(9^empty) worst but with a much smaller constant   Space O(81)
    static boolean bitmasks(char[][] b) {
        int[] rows = new int[9], cols = new int[9], boxes = new int[9];
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++)
                if (b[r][c] != '.') { int bit = 1 << (b[r][c] - '1'); rows[r] |= bit; cols[c] |= bit; boxes[r / 3 * 3 + c / 3] |= bit; }
        return fill(b, 0, rows, cols, boxes);
    }

    private static boolean fill(char[][] b, int pos, int[] rows, int[] cols, int[] boxes) {
        while (pos < 81 && b[pos / 9][pos % 9] != '.') pos++;
        if (pos == 81) return true;
        int r = pos / 9, c = pos % 9, bx = r / 3 * 3 + c / 3;
        int candidates = ~(rows[r] | cols[c] | boxes[bx]) & 0x1FF;
        while (candidates != 0) {
            int bit = candidates & -candidates;
            candidates -= bit;
            b[r][c] = (char) ('1' + Integer.numberOfTrailingZeros(bit));
            rows[r] |= bit; cols[c] |= bit; boxes[bx] |= bit;
            if (fill(b, pos + 1, rows, cols, boxes)) return true;
            rows[r] &= ~bit; cols[c] &= ~bit; boxes[bx] &= ~bit;                       // undo
            b[r][c] = '.';
        }
        return false;
    }

    // APPROACH 3 (OPTIMAL): Bitmasks + MRV - always fill the empty cell with the fewest candidates.
    // Time: far below the worst case in practice   Space O(81)
    static boolean mrv(char[][] b) {
        int[] rows = new int[9], cols = new int[9], boxes = new int[9];
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++)
                if (b[r][c] != '.') { int bit = 1 << (b[r][c] - '1'); rows[r] |= bit; cols[c] |= bit; boxes[r / 3 * 3 + c / 3] |= bit; }
        return solveMrv(b, rows, cols, boxes);
    }

    private static boolean solveMrv(char[][] b, int[] rows, int[] cols, int[] boxes) {
        int bestR = -1, bestC = -1, bestCount = 10, bestMask = 0;
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++) {
                if (b[r][c] != '.') continue;
                int mask = ~(rows[r] | cols[c] | boxes[r / 3 * 3 + c / 3]) & 0x1FF, count = Integer.bitCount(mask);
                if (count < bestCount) { bestCount = count; bestR = r; bestC = c; bestMask = mask; }
            }
        if (bestR == -1) return true;                                                  // no empty cell left: solved
        if (bestCount == 0) return false;                                              // a cell with no candidates: dead end
        int bx = bestR / 3 * 3 + bestC / 3;
        while (bestMask != 0) {
            int bit = bestMask & -bestMask;
            bestMask -= bit;
            b[bestR][bestC] = (char) ('1' + Integer.numberOfTrailingZeros(bit));
            rows[bestR] |= bit; cols[bestC] |= bit; boxes[bx] |= bit;
            if (solveMrv(b, rows, cols, boxes)) return true;
            rows[bestR] &= ~bit; cols[bestC] &= ~bit; boxes[bx] &= ~bit;
            b[bestR][bestC] = '.';
        }
        return false;
    }

    /*
     * TIPS & TRICKS
     *  - CSP template: pick a variable, try each consistent value, recurse, undo. Speed comes from (a) O(1) conflict tests
     *    with bitmasks and (b) choosing the MOST CONSTRAINED variable first (MRV).
     *  - Lowest set bit: `bit = mask & -mask`; its index: Integer.numberOfTrailingZeros(bit).
     *  - Box index = (r / 3) * 3 + c / 3. Candidates = ~(row | col | box) & 0x1FF.
     *  - Related: Q058 51 N-Queens (same style), 36 Valid Sudoku, 52, 980, 1240, Q187 1307 (cryptarithm), 79 (Q096).
     */

    private static char[][] puzzle() {
        String[] rows = {"53..7....", "6..195...", ".98....6.", "8...6...3", "4..8.3..1", "7...2...6", ".6....28.", "...419..5", "....8..79"};
        char[][] b = new char[9][];
        for (int i = 0; i < 9; i++) b[i] = rows[i].toCharArray();
        return b;
    }

    private static boolean valid(char[][] solved, char[][] original) {
        for (int i = 0; i < 9; i++) {
            int row = 0, col = 0, box = 0;
            for (int j = 0; j < 9; j++) {
                if (solved[i][j] < '1' || solved[i][j] > '9') return false;
                row |= 1 << (solved[i][j] - '1');
                col |= 1 << (solved[j][i] - '1');
                box |= 1 << (solved[i / 3 * 3 + j / 3][i % 3 * 3 + j % 3] - '1');
                if (original[i][j] != '.' && original[i][j] != solved[i][j]) return false;
            }
            if (row != 0x1FF || col != 0x1FF || box != 0x1FF) return false;
        }
        return true;
    }

    public static void main(String[] args) {
        char[][] original = puzzle();
        char[][] a = puzzle(), b = puzzle(), c = puzzle();
        if (!naive(a) || !bitmasks(b) || !mrv(c)) throw new AssertionError("a solver reported no solution");
        if (!valid(a, original)) throw new AssertionError("naive produced an invalid grid");
        if (!valid(b, original)) throw new AssertionError("bitmasks produced an invalid grid");
        if (!valid(c, original)) throw new AssertionError("mrv produced an invalid grid");
        if (!Arrays.deepEquals(a, b) || !Arrays.deepEquals(b, c)) throw new AssertionError("solutions differ (puzzle must be unique)");
        if (!new String(c[0]).equals("534678912") || !new String(c[8]).equals("345286179")) throw new AssertionError("known solution rows");
        char[][] harder = new char[9][];                                         // a puzzle with few givens: only the pruned solvers are fast
        String[] hr = {"..9748...", "7........", ".2.1.9...", "..7...24.", ".64.1.59.", ".98...3..", "...8.3.2.", "........6", "...2759.."};
        for (int i = 0; i < 9; i++) harder[i] = hr[i].toCharArray();
        char[][] h = new char[9][];
        for (int i = 0; i < 9; i++) h[i] = harder[i].clone();
        if (!mrv(h) || !valid(h, harder)) throw new AssertionError("mrv on the harder puzzle");
        System.out.println("LC 37: all approaches passed");
    }
}
