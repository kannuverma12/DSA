package com.kv.google3months;

/**
 * =====================================================================================
 * Q104 | LeetCode 419 - Battleships in a Board   [Medium]
 * Topics: Array, DFS, Matrix
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 419 - Battleships in a Board)
 *   https://leetcode.com/problems/battleships-in-a-board/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an m x n matrix board where each cell is part of a battleship 'X' or empty '.', return the number of the
 *   battleships on board.
 *
 *   Battleships can only be placed horizontally or vertically on board. In other words, they can only be made of the shape
 *   1 x k (1 row, k columns) or k x 1 (k rows, 1 column), where k can be of any size. At least one horizontal or vertical
 *   cell separates between two battleships (i.e., there are no adjacent battleships).
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: board = [["X",".",".","X"],[".",".",".","X"],[".",".",".","X"]]
 *   Output: 2
 *
 *   Example 2:
 *
 *   Input: board = [["."]]
 *   Output: 0
 *
 *   Constraints:
 *
 *   - m == board.length
 *   - n == board[i].length
 *   - 1 <= m, n <= 200
 *   - board[i][j] is either '.' or 'X'.
 *
 *   Follow up: Could you do it in one-pass, using only O(1) extra memory and without modifying the values board?
 *
 * PROBLEM
 *   Board of 'X' (ship part) and '.' (water). Battleships are horizontal (1 x k) or vertical (k x 1) and are
 *   separated by at least one water cell (no two ships touch, not even diagonally). Count the ships.
 *   [["X",".",".","X"],[".",".",".","X"],[".",".",".","X"]] -> 2
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   Obvious: flood fill (count connected components of 'X') - same as Q015 Number of Islands, O(m*n) time.
 *   Follow-up asks for ONE PASS, O(1) extra memory and WITHOUT modifying the board.
 *   Key insight: ships never touch, so each ship has exactly ONE TOP-LEFT cell: an 'X' with no 'X' directly
 *   above it and no 'X' directly to its left. Count only those cells.
 *
 * STEP 2: EDGE CASES
 *   - single cell ; all water -> 0 ; one long ship along a border ; board edges (guard i-1 / j-1 indices)
 *   - vertical ship in the first column, horizontal ship in the first row
 *   - the non-touching guarantee is REQUIRED for the corner-counting trick
 */
public class Q104_LC0419_BattleshipsInABoard {

    // APPROACH 1: DFS flood fill on a copy of the board (sinking visited cells).
    // Time O(m*n)   Space O(m*n) recursion worst case
    static int floodFill(char[][] input) {
        char[][] b = new char[input.length][];
        for (int i = 0; i < input.length; i++) b[i] = input[i].clone();
        int ships = 0;
        for (int r = 0; r < b.length; r++)
            for (int c = 0; c < b[0].length; c++)
                if (b[r][c] == 'X') { ships++; sink(b, r, c); }
        return ships;
    }

    private static void sink(char[][] b, int r, int c) {
        if (r < 0 || c < 0 || r >= b.length || c >= b[0].length || b[r][c] != 'X') return;
        b[r][c] = '.';
        sink(b, r + 1, c); sink(b, r - 1, c); sink(b, r, c + 1); sink(b, r, c - 1);
    }

    // APPROACH 2 (OPTIMAL): Count ship "heads" - X cells with no X above and no X to the left.
    // Time O(m*n)   Space O(1)   (single pass, board untouched)
    static int countHeads(char[][] b) {
        int ships = 0;
        for (int r = 0; r < b.length; r++)
            for (int c = 0; c < b[0].length; c++) {
                if (b[r][c] != 'X') continue;
                if (r > 0 && b[r - 1][c] == 'X') continue;               // continuation of a vertical ship
                if (c > 0 && b[r][c - 1] == 'X') continue;               // continuation of a horizontal ship
                ships++;
            }
        return ships;
    }

    /*
     * TIPS & TRICKS
     *  - When the problem GUARANTEES a special structure (ships are straight and never touch), count a unique
     *    representative per object (its top-left corner) instead of traversing the object.
     *  - "Count components in one pass without extra memory" => look for a canonical cell per component.
     *  - Same idea: 463 Island Perimeter (count cells*4 minus shared edges), 695, 200, 1020, 1905.
     */

    private static char[][] grid(String... rows) {
        char[][] g = new char[rows.length][];
        for (int i = 0; i < rows.length; i++) g[i] = rows[i].toCharArray();
        return g;
    }

    public static void main(String[] args) {
        char[][][] t = {
            grid("X..X", "...X", "...X"), grid("."), grid("X"), grid("XXXX"), grid("X", "X", "X"), grid("X.X", "...", "X.X"),
            grid("XX.X", "...X", "X..X", "X..."), grid("....", "....")
        };
        int[] e = {2, 0, 1, 1, 1, 4, 3, 0};
        for (int i = 0; i < t.length; i++) {
            ck("floodFill", e[i], floodFill(t[i]));
            ck("countHeads", e[i], countHeads(t[i]));
        }
        System.out.println("LC 419: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
