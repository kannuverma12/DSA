package com.kv.roadmaptracker.d07_graph_bfs_dfs;

// ROADMAP: Day 7 · Graphs: BFS / DFS, topological sort · Core 6 of 9

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * =====================================================================================
 * Q164 | LeetCode 130 - Surrounded Regions   [Medium]
 * Topics: Array, DFS, BFS, Union-Find, Matrix
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 130 - Surrounded Regions)
 *   https://leetcode.com/problems/surrounded-regions/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an m x n matrix board containing letters 'X' and 'O', capture regions that are surrounded:
 *
 *   - Connect: A cell is connected to adjacent cells horizontally or vertically.
 *   - Region: To form a region connect every 'O' cell.
 *   - Surround: A region is surrounded if none of the 'O' cells in that region are on the edge of the board. Such regions
 *     are completely enclosed by 'X' cells.
 *
 *   To capture a surrounded region, replace all 'O's with 'X's in-place within the original board. You do not need to
 *   return anything.
 *
 *   Example 1:
 *
 *   Input: board = [["X","X","X","X"],["X","O","O","X"],["X","X","O","X"],["X","O","X","X"]]
 *
 *   Output: [["X","X","X","X"],["X","X","X","X"],["X","X","X","X"],["X","O","X","X"]]
 *
 *   Explanation:
 *
 *   [image on LeetCode]
 *   In the above diagram, the bottom region is not captured because it is on the edge of the board and cannot be
 *   surrounded.
 *
 *   Example 2:
 *
 *   Input: board = [["X"]]
 *
 *   Output: [["X"]]
 *
 *   Constraints:
 *
 *   - m == board.length
 *   - n == board[i].length
 *   - 1 <= m, n <= 200
 *   - board[i][j] is 'X' or 'O'.
 *
 * PROBLEM
 *   board of 'X' and 'O'. Capture every region of 'O's that is completely SURROUNDED by 'X' (4-directionally) by
 *   flipping all its 'O's to 'X'. A region touching the BORDER is never surrounded.
 *   XXXX        XXXX
 *   XOOX   ->   XXXX
 *   XXOX        XXXX
 *   XOXX        XOXX     (the bottom 'O' is on the border -> stays)
 *
 * STEP 1: RECOGNISE THE PATTERN  -- THINK IN REVERSE: "which O's are SAFE?"
 *   Checking each region for a path to the border is awkward. Reverse it: every 'O' reachable from a BORDER 'O'
 *   (through other 'O's) is safe. Multi-source flood fill from all border O's marks the safe cells (say '#'); then
 *   one pass flips the remaining 'O' -> 'X' and restores '#' -> 'O'. The same "start from the boundary" idea as
 *   Q066 Pacific Atlantic.
 *
 * STEP 2: EDGE CASES
 *   - boards with fewer than 3 rows or columns -> nothing can be surrounded (all cells are on the border)
 *   - an 'O' region connected to the border by a single cell stays
 *   - all 'O' ; all 'X' ; deep recursion on a big board -> BFS / iterative
 *   - mutate in place (the problem asks for it) - tests copy the input
 */
public class C06_LC0130_SurroundedRegions {

    private static final int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    // APPROACH 1: DFS from the border cells (mark safe with '#'), then a final sweep.
    // Time O(R*C)   Space O(R*C) recursion worst case
    static void borderDfs(char[][] b) {
        int R = b.length, C = b[0].length;
        for (int r = 0; r < R; r++) { mark(b, r, 0); mark(b, r, C - 1); }
        for (int c = 0; c < C; c++) { mark(b, 0, c); mark(b, R - 1, c); }
        finish(b);
    }

    private static void mark(char[][] b, int r, int c) {
        if (r < 0 || c < 0 || r >= b.length || c >= b[0].length || b[r][c] != 'O') return;
        b[r][c] = '#';
        for (int[] d : D) mark(b, r + d[0], c + d[1]);
    }

    // APPROACH 2 (OPTIMAL, no recursion): Multi-source BFS from every border 'O'.
    // Time O(R*C)   Space O(R + C) frontier
    static void borderBfs(char[][] b) {
        int R = b.length, C = b[0].length;
        Deque<int[]> q = new ArrayDeque<>();
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++)
            if ((r == 0 || c == 0 || r == R - 1 || c == C - 1) && b[r][c] == 'O') { b[r][c] = '#'; q.add(new int[] {r, c}); }
        while (!q.isEmpty()) {
            int[] cur = q.poll();
            for (int[] d : D) {
                int nr = cur[0] + d[0], nc = cur[1] + d[1];
                if (nr >= 0 && nc >= 0 && nr < R && nc < C && b[nr][nc] == 'O') { b[nr][nc] = '#'; q.add(new int[] {nr, nc}); }
            }
        }
        finish(b);
    }

    // APPROACH 3: Union-Find with a DUMMY node representing "the border": every border O unions with it; an O that
    // ends in the dummy's set is safe.
    // Time O(R*C * alpha)   Space O(R*C)
    static void unionFind(char[][] b) {
        int R = b.length, C = b[0].length, dummy = R * C;
        int[] parent = new int[R * C + 1];
        for (int i = 0; i < parent.length; i++) parent[i] = i;
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++) {
                if (b[r][c] != 'O') continue;
                int id = r * C + c;
                if (r == 0 || c == 0 || r == R - 1 || c == C - 1) parent[find(parent, id)] = find(parent, dummy);
                if (r + 1 < R && b[r + 1][c] == 'O') parent[find(parent, id)] = find(parent, (r + 1) * C + c);
                if (c + 1 < C && b[r][c + 1] == 'O') parent[find(parent, id)] = find(parent, r * C + c + 1);
            }
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++)
                if (b[r][c] == 'O' && find(parent, r * C + c) != find(parent, dummy)) b[r][c] = 'X';
    }

    private static int find(int[] p, int x) { while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; } return x; }

    private static void finish(char[][] b) {
        for (char[] row : b) for (int c = 0; c < row.length; c++) row[c] = row[c] == '#' ? 'O' : row[c] == 'O' ? 'X' : row[c];
    }

    /*
     * TIPS & TRICKS
     *  - "Enclosed / surrounded / cannot escape" => flood from the BOUNDARY (the things that DO escape) and treat the
     *    rest as enclosed. Equivalent: DSU with a virtual "outside" node.
     *  - A temporary marker ('#') lets you do it in place with one extra pass.
     *  - Do not start a DFS from interior 'O's - the work is bounded by the border's reachable set.
     *  - Related: 200, 417 (Q066), 1020 Number of Enclaves, 1254 Number of Closed Islands, 695, 827 (Q163), 305.
     */

    private static char[][] grid(String... rows) {
        char[][] g = new char[rows.length][];
        for (int i = 0; i < rows.length; i++) g[i] = rows[i].toCharArray();
        return g;
    }

    public static void main(String[] args) {
        String[][] in = {{"XXXX", "XOOX", "XXOX", "XOXX"}, {"X"}, {"O"}, {"OOO", "OXO", "OOO"}, {"XXX", "XOX", "XXX"}, {"XOX", "OXO", "XOX"}, {"XXXXX", "XOOOX", "XOXOX", "XOOOX", "XXXXX"}, {"OOOO", "OOOO"}};
        String[][] e = {{"XXXX", "XXXX", "XXXX", "XOXX"}, {"X"}, {"O"}, {"OOO", "OXO", "OOO"}, {"XXX", "XXX", "XXX"}, {"XOX", "OXO", "XOX"}, {"XXXXX", "XXXXX", "XXXXX", "XXXXX", "XXXXX"}, {"OOOO", "OOOO"}};
        for (int i = 0; i < in.length; i++) {
            char[][] a = grid(in[i]), b = grid(in[i]), c = grid(in[i]);
            borderDfs(a); borderBfs(b); unionFind(c);
            char[][] exp = grid(e[i]);
            ck("borderDfs", exp, a);
            ck("borderBfs", exp, b);
            ck("unionFind", exp, c);
        }
        System.out.println("LC 130: all approaches passed");
    }

    private static void ck(String n, char[][] e, char[][] g) { if (!Arrays.deepEquals(e, g)) throw new AssertionError(n + " expected " + Arrays.deepToString(e) + " got " + Arrays.deepToString(g)); }
}
