package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * Q074 | LeetCode 1970 - Last Day Where You Can Still Cross   [Hard]
 * Topics: Array, Binary Search, DFS, BFS, Union-Find, Matrix
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1970 - Last Day Where You Can Still Cross)
 *   https://leetcode.com/problems/last-day-where-you-can-still-cross/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   There is a 1-based binary matrix where 0 represents land and 1 represents water. You are given integers row and col
 *   representing the number of rows and columns in the matrix, respectively.
 *
 *   Initially on day 0, the entire matrix is land. However, each day a new cell becomes flooded with water. You are given
 *   a 1-based 2D array cells, where cells[i] = [r_i, c_i] represents that on the i^th day, the cell on the r_i^th row and
 *   c_i^th column (1-based coordinates) will be covered with water (i.e., changed to 1).
 *
 *   You want to find the last day that it is possible to walk from the top to the bottom by only walking on land cells.
 *   You can start from any cell in the top row and end at any cell in the bottom row. You can only travel in the four
 *   cardinal directions (left, right, up, and down).
 *
 *   Return the last day where it is possible to walk from the top to the bottom by only walking on land cells.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: row = 2, col = 2, cells = [[1,1],[2,1],[1,2],[2,2]]
 *   Output: 2
 *   Explanation: The above image depicts how the matrix changes each day starting from day 0.
 *   The last day where it is possible to cross from top to bottom is on day 2.
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: row = 2, col = 2, cells = [[1,1],[1,2],[2,1],[2,2]]
 *   Output: 1
 *   Explanation: The above image depicts how the matrix changes each day starting from day 0.
 *   The last day where it is possible to cross from top to bottom is on day 1.
 *
 *   Example 3:
 *
 *   [image on LeetCode]
 *
 *   Input: row = 3, col = 3, cells = [[1,2],[2,1],[3,3],[2,2],[1,1],[1,3],[2,3],[3,2],[3,1]]
 *   Output: 3
 *   Explanation: The above image depicts how the matrix changes each day starting from day 0.
 *   The last day where it is possible to cross from top to bottom is on day 3.
 *
 *   Constraints:
 *
 *   - 2 <= row, col <= 2 * 10^4
 *   - 4 <= row * col <= 2 * 10^4
 *   - cells.length == row * col
 *   - 1 <= r_i <= row
 *   - 1 <= c_i <= col
 *   - All the values of cells are unique.
 *
 * PROBLEM
 *   row x col grid, all land on day 0. Each day cells[day] = [r, c] (1-indexed) becomes WATER. Find the
 *   last day on which you can walk from ANY cell in the top row to ANY cell in the bottom row over land
 *   (4-directional).    row=2,col=2, cells=[[1,1],[2,1],[1,2],[2,2]] -> 2
 *
 * STEP 1: RECOGNISE THE PATTERN  -- MONOTONICITY => BINARY SEARCH  (or REVERSE TIME => UNION-FIND)
 *   If you can cross on day d you could also cross on day d-1 (less water). So "crossable(d)" is
 *   TRUE...TRUE FALSE...FALSE -> binary search the last true day, with a BFS/DFS check on the grid
 *   flooded by the first d cells.
 *   Reverse-time trick: instead of ADDING water (breaking connectivity - hard for DSU), run time
 *   BACKWARDS and ADD land (merging components - easy for DSU). The first backward step where the top
 *   and bottom are connected gives the answer.
 *
 * STEP 2: EDGE CASES
 *   - convert the 1-indexed cells ; the answer day is the count of flooded cells
 *   - virtual TOP and BOTTOM nodes in DSU (avoids pairwise row checks)
 *   - one-column / one-row grids ; crossing possible only on day 0 etc.
 */
public class Q074_LC1970_LastDayWhereYouCanStillCross {

    private static final int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    // APPROACH 1: Brute force - flood day by day, BFS each time, stop at the first day with no path.
    // Time O(days * R * C)   Space O(R * C)
    static int dayByDay(int row, int col, int[][] cells) {
        for (int day = 1; day <= cells.length; day++) if (!canCross(row, col, cells, day)) return day - 1;
        return cells.length;
    }

    // APPROACH 2 (standard): Binary search on the day + BFS check.
    // Time O(R * C * log(R * C))   Space O(R * C)
    static int binarySearchBfs(int row, int col, int[][] cells) {
        int lo = 0, hi = cells.length;                              // last day where canCross == true
        while (lo < hi) {
            int mid = lo + (hi - lo + 1) / 2;
            if (canCross(row, col, cells, mid)) lo = mid; else hi = mid - 1;
        }
        return lo;
    }

    private static boolean canCross(int row, int col, int[][] cells, int day) {
        boolean[][] water = new boolean[row][col];
        for (int i = 0; i < day; i++) water[cells[i][0] - 1][cells[i][1] - 1] = true;
        boolean[][] seen = new boolean[row][col];
        Deque<int[]> q = new ArrayDeque<>();
        for (int c = 0; c < col; c++) if (!water[0][c]) { q.add(new int[] {0, c}); seen[0][c] = true; }
        while (!q.isEmpty()) {
            int[] cur = q.poll();
            if (cur[0] == row - 1) return true;
            for (int[] d : D) {
                int r = cur[0] + d[0], c = cur[1] + d[1];
                if (r >= 0 && c >= 0 && r < row && c < col && !water[r][c] && !seen[r][c]) { seen[r][c] = true; q.add(new int[] {r, c}); }
            }
        }
        return false;
    }

    // APPROACH 3 (OPTIMAL): Reverse time + Union-Find with virtual top/bottom nodes.
    // Time O(R * C * alpha)   Space O(R * C)
    static int reverseUnionFind(int row, int col, int[][] cells) {
        int n = row * col, TOP = n, BOTTOM = n + 1;
        int[] parent = new int[n + 2];
        for (int i = 0; i < parent.length; i++) parent[i] = i;
        boolean[][] land = new boolean[row][col];
        for (int day = cells.length - 1; day >= 0; day--) {
            int r = cells[day][0] - 1, c = cells[day][1] - 1, id = r * col + c;
            land[r][c] = true;
            if (r == 0) union(parent, id, TOP);
            if (r == row - 1) union(parent, id, BOTTOM);
            for (int[] d : D) {
                int nr = r + d[0], nc = c + d[1];
                if (nr >= 0 && nc >= 0 && nr < row && nc < col && land[nr][nc]) union(parent, id, nr * col + nc);
            }
            if (find(parent, TOP) == find(parent, BOTTOM)) return day;     // cells[0..day-1] flooded => `day` days
        }
        return 0;
    }

    private static int find(int[] p, int x) { while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; } return x; }

    private static void union(int[] p, int a, int b) { p[find(p, a)] = find(p, b); }

    /*
     * TIPS & TRICKS
     *  - "Find the last time X is still true" with a monotone condition => binary search over time.
     *  - Union-Find supports MERGING only, so run deletions BACKWARDS as insertions ("reverse time").
     *  - Virtual source/sink nodes replace "any cell in the top row / bottom row".
     *  - Binary search for the LAST true: mid = (lo + hi + 1) / 2, lo = mid / hi = mid - 1.
     *  - Related: 778, 1631, 2812, 803 Bricks Falling When Hit (reverse DSU), 1102, 200, 695, 305.
     */

    public static void main(String[] args) {
        int[] rows = {2, 2, 3, 2, 3};
        int[] cols = {2, 2, 3, 1, 1};
        int[][][] cells = {
            {{1, 1}, {2, 1}, {1, 2}, {2, 2}}, {{1, 1}, {1, 2}, {2, 1}, {2, 2}},
            {{1, 2}, {2, 1}, {3, 3}, {2, 2}, {1, 1}, {1, 3}, {2, 3}, {3, 2}, {3, 1}}, {{1, 1}, {2, 1}}, {{2, 1}, {1, 1}, {3, 1}}
        };
        int[] e = {2, 1, 3, 0, 0};
        for (int i = 0; i < rows.length; i++) {
            ck("dayByDay", e[i], dayByDay(rows[i], cols[i], cells[i]));
            ck("binarySearchBfs", e[i], binarySearchBfs(rows[i], cols[i], cells[i]));
            ck("reverseUnionFind", e[i], reverseUnionFind(rows[i], cols[i], cells[i]));
        }
        System.out.println("LC 1970: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
