package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * Q101 | LeetCode 302 - Smallest Rectangle Enclosing Black Pixels   [Hard]   (premium problem)
 * Topics: Array, Binary Search, DFS, BFS, Matrix
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 302 - Smallest Rectangle Enclosing Black Pixels)
 *   https://leetcode.com/problems/smallest-rectangle-enclosing-black-pixels/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   (LeetCode Premium - the statement is not publicly viewable; see the PROBLEM summary below.)
 *
 * PROBLEM
 *   Binary image of '0' (white) / '1' (black). All black pixels form ONE connected region. Given the
 *   location (x, y) of one black pixel, return the AREA of the smallest axis-aligned rectangle enclosing
 *   all black pixels.   [["0","0","1","0"],["0","1","1","0"],["0","1","0","0"]], x=0, y=2 -> 6
 *
 * STEP 1: RECOGNISE THE PATTERN  -- connectivity gives MONOTONICITY => binary search on the 4 borders
 *   Because the black region is CONNECTED, the rows containing black pixels form a CONTIGUOUS range that
 *   includes row x, and likewise for columns / y. So:
 *     top    = first row in [0, x] that contains a black pixel      (rows above it: all white, then black)
 *     bottom = last  row in [x, m-1] that contains a black pixel
 *     left / right similarly with columns.
 *   Each border is a binary search over a monotone predicate "row r contains a black pixel", and every
 *   predicate check scans one row/column. Total O(m log n + n log m) - better than touching every pixel.
 *
 * STEP 2: EDGE CASES
 *   - single black pixel -> area 1 ; region touching the image border ; whole image black
 *   - single row / single column image
 *   - the monotone property needs the connectedness guarantee - without it binary search is invalid
 */
public class Q101_LC0302_SmallestRectangleEnclosingBlackPixels {

    // APPROACH 1: Scan every pixel, track min/max row and column of the black ones.
    // Time O(m * n)   Space O(1)
    static int fullScan(char[][] img) {
        int top = Integer.MAX_VALUE, bottom = -1, left = Integer.MAX_VALUE, right = -1;
        for (int r = 0; r < img.length; r++)
            for (int c = 0; c < img[0].length; c++)
                if (img[r][c] == '1') { top = Math.min(top, r); bottom = Math.max(bottom, r); left = Math.min(left, c); right = Math.max(right, c); }
        return (bottom - top + 1) * (right - left + 1);
    }

    // APPROACH 2: BFS flood from (x, y) over the black region (does not rely on the single-region guarantee
    // for correctness of the region it reaches).
    // Time O(black pixels)   Space O(black pixels)
    static int bfs(char[][] img, int x, int y) {
        int m = img.length, n = img[0].length;
        boolean[][] seen = new boolean[m][n];
        Deque<int[]> q = new ArrayDeque<>();
        q.add(new int[] {x, y});
        seen[x][y] = true;
        int top = x, bottom = x, left = y, right = y;
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!q.isEmpty()) {
            int[] cur = q.poll();
            top = Math.min(top, cur[0]); bottom = Math.max(bottom, cur[0]);
            left = Math.min(left, cur[1]); right = Math.max(right, cur[1]);
            for (int[] d : dirs) {
                int r = cur[0] + d[0], c = cur[1] + d[1];
                if (r >= 0 && c >= 0 && r < m && c < n && !seen[r][c] && img[r][c] == '1') { seen[r][c] = true; q.add(new int[] {r, c}); }
            }
        }
        return (bottom - top + 1) * (right - left + 1);
    }

    // APPROACH 3 (OPTIMAL): Four binary searches on the borders.
    // Time O(m log n + n log m)   Space O(1)
    static int binarySearch(char[][] img, int x, int y) {
        int m = img.length, n = img[0].length;
        int top = firstRowWithBlack(img, 0, x);
        int bottom = lastRowWithBlack(img, x, m - 1);
        int left = firstColWithBlack(img, 0, y);
        int right = lastColWithBlack(img, y, n - 1);
        return (bottom - top + 1) * (right - left + 1);
    }

    private static boolean rowHasBlack(char[][] img, int r) { for (char ch : img[r]) if (ch == '1') return true; return false; }

    private static boolean colHasBlack(char[][] img, int c) { for (char[] row : img) if (row[c] == '1') return true; return false; }

    // in [lo, hi] the predicate is false...false true...true and hi is known to be true
    private static int firstRowWithBlack(char[][] img, int lo, int hi) {
        while (lo < hi) { int mid = lo + (hi - lo) / 2; if (rowHasBlack(img, mid)) hi = mid; else lo = mid + 1; }
        return lo;
    }

    // predicate true...true false...false and lo is known to be true
    private static int lastRowWithBlack(char[][] img, int lo, int hi) {
        while (lo < hi) { int mid = lo + (hi - lo + 1) / 2; if (rowHasBlack(img, mid)) lo = mid; else hi = mid - 1; }
        return lo;
    }

    private static int firstColWithBlack(char[][] img, int lo, int hi) {
        while (lo < hi) { int mid = lo + (hi - lo) / 2; if (colHasBlack(img, mid)) hi = mid; else lo = mid + 1; }
        return lo;
    }

    private static int lastColWithBlack(char[][] img, int lo, int hi) {
        while (lo < hi) { int mid = lo + (hi - lo + 1) / 2; if (colHasBlack(img, mid)) lo = mid; else hi = mid - 1; }
        return lo;
    }

    /*
     * TIPS & TRICKS
     *  - A promise like "one connected region" is a hint: it turns "contains black" into a MONOTONE
     *    predicate along rows/columns, so you can binary search the extent instead of scanning.
     *  - Border searches: "first true" (lo = mid + 1 / hi = mid) for the top/left, "last true" with the upper
     *    mid (mid = (lo + hi + 1) / 2) for the bottom/right.
     *  - Related: 74/240 Search a 2D Matrix, 162, 1901 Find a Peak II, 733 Flood Fill, 463 Island Perimeter,
     *    1314, 363 Max Sum of Rectangle No Larger Than K, 85 Maximal Rectangle.
     */

    private static char[][] grid(String... rows) {
        char[][] g = new char[rows.length][];
        for (int i = 0; i < rows.length; i++) g[i] = rows[i].toCharArray();
        return g;
    }

    public static void main(String[] args) {
        char[][][] img = {grid("0010", "0110", "0100"), grid("1"), grid("0000", "0100", "0000"), grid("1111", "1111"), grid("00000", "01110", "00100", "00000"),
            grid("0", "1", "1", "0"), grid("0110", "0110"), grid("1000", "1000", "1111")};
        int[][] xy = {{0, 2}, {0, 0}, {1, 1}, {0, 0}, {1, 2}, {1, 0}, {0, 1}, {2, 3}};
        int[] e = {6, 1, 1, 8, 6, 2, 4, 12};
        for (int i = 0; i < img.length; i++) {
            ck("fullScan", e[i], fullScan(img[i]));
            ck("bfs", e[i], bfs(img[i], xy[i][0], xy[i][1]));
            ck("binarySearch", e[i], binarySearch(img[i], xy[i][0], xy[i][1]));
        }
        System.out.println("LC 302: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
