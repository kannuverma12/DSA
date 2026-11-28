package com.kv.google3months;

import java.util.Arrays;
import java.util.Random;

/**
 * =====================================================================================
 * Q175 | LeetCode 3625 - Count Number of Trapezoids II   [Hard]
 * Topics: Geometry, Hash Table, Counting, Math (gcd)
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 3625 - Count Number of Trapezoids II)
 *   https://leetcode.com/problems/count-number-of-trapezoids-ii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given a 2D integer array points where points[i] = [x_i, y_i] represents the coordinates of the i^th point on
 *   the Cartesian plane.
 *
 *   Return the number of unique trapezoids that can be formed by choosing any four distinct points from points.
 *
 *   A trapezoid is a convex quadrilateral with at least one pair of parallel sides. Two lines are parallel if and only if
 *   they have the same slope.
 *
 *   Example 1:
 *
 *   Input: points = [[-3,2],[3,0],[2,3],[3,2],[2,-3]]
 *
 *   Output: 2
 *
 *   Explanation:
 *
 *   [image on LeetCode] [image on LeetCode]
 *
 *   There are two distinct ways to pick four points that form a trapezoid:
 *
 *   - The points [-3,2], [2,3], [3,2], [2,-3] form one trapezoid.
 *   - The points [2,3], [3,2], [3,0], [2,-3] form another trapezoid.
 *
 *   Example 2:
 *
 *   Input: points = [[0,0],[1,0],[0,1],[2,1]]
 *
 *   Output: 1
 *
 *   Explanation:
 *
 *   [image on LeetCode]
 *
 *   There is only one trapezoid which can be formed.
 *
 *   Constraints:
 *
 *   - 4 <= points.length <= 500
 *   - –1000 <= x_i, y_i <= 1000
 *   - All points are pairwise distinct.
 *
 * PROBLEM
 *   Given up to 500 distinct points, count the sets of four points that form a TRAPEZOID: a convex quadrilateral with AT LEAST one
 *   pair of parallel sides (so parallelograms count, once each).
 *   [[-3,2],[3,0],[2,3],[3,2],[2,-3]] -> 2      [[0,0],[1,0],[0,1],[2,1]] -> 1
 *
 * STEP 1: RECOGNISE THE PATTERN  -- count PAIRS OF PARALLEL SEGMENTS, then fix the parallelogram double count
 *   There are only n(n-1)/2 <= 124,750 segments. A trapezoid is determined by two disjoint segments that are parallel and NOT on the
 *   same line (they are its two parallel sides; four such points are automatically in convex position).
 *     1) Normalise each segment's direction (dx, dy) / gcd with a fixed sign. Group by direction ("slope").
 *        pairs with equal slope = sum C(cnt, 2) ; pairs on the SAME line must be removed: group by (direction, line constant c) too, where
 *        c = dx*y - dy*x is identical for all points of one line.      parallelPairs = sum_slope C(cnt,2) - sum_line C(cnt,2)
 *     2) A PARALLELOGRAM has two pairs of parallel sides, so step 1 counts it TWICE. Count parallelograms once and subtract:
 *        its diagonals share a midpoint. pairs of segments with equal midpoint = sum_mid C(cnt,2), minus the ones that are collinear
 *        (equal midpoint AND equal direction):    parallelograms = sum_mid C(cnt,2) - sum_(mid,direction) C(cnt,2)
 *     answer = parallelPairs - parallelograms
 *   All counting is done by sorting packed long keys and measuring runs. O(n^2 log n) time, O(n^2) space.
 *
 * STEP 2: EDGE CASES
 *   - collinear points: parallel segments on the SAME line must not be counted (the line-constant subtraction)
 *   - the same direction written as (2,4) and (-1,-2): normalise by gcd and a sign rule (dx > 0, or dx == 0 and dy > 0)
 *   - parallelograms (counted twice before the midpoint correction) ; squares / rectangles / rhombi are parallelograms
 *   - key packing: |dx|,|dy| <= 2000 after the sign rule, c in about [-4*10^6, 4*10^6], midpoint sums in [-2000, 2000]
 */
public class Q175_LC3625_CountNumberOfTrapezoidsII {

    // APPROACH 1: Brute force - every 4-subset: reject 3 collinear points, require convex position and some parallel pair of sides.
    // Time O(n^4)   Space O(1)
    static long bruteForce(int[][] p) {
        int n = p.length;
        long count = 0;
        for (int a = 0; a < n; a++)
            for (int b = a + 1; b < n; b++)
                for (int c = b + 1; c < n; c++)
                    for (int d = c + 1; d < n; d++) {
                        int[][] q = {p[a], p[b], p[c], p[d]};
                        if (anyThreeCollinear(q) || !convex(q)) continue;
                        if (par(q[0], q[1], q[2], q[3]) || par(q[0], q[2], q[1], q[3]) || par(q[0], q[3], q[1], q[2])) count++;
                    }
        return count;
    }

    private static long cross(int[] o, int[] a, int[] b) { return (long) (a[0] - o[0]) * (b[1] - o[1]) - (long) (a[1] - o[1]) * (b[0] - o[0]); }

    private static boolean anyThreeCollinear(int[][] q) {
        for (int i = 0; i < 4; i++)
            for (int j = i + 1; j < 4; j++)
                for (int k = j + 1; k < 4; k++) if (cross(q[i], q[j], q[k]) == 0) return true;
        return false;
    }

    private static boolean convex(int[][] q) {                                    // no point strictly inside the triangle of the other three
        for (int i = 0; i < 4; i++) {
            int[][] t = new int[3][];
            for (int j = 0, m = 0; j < 4; j++) if (j != i) t[m++] = q[j];
            long s1 = Long.signum(cross(t[0], t[1], q[i])), s2 = Long.signum(cross(t[1], t[2], q[i])), s3 = Long.signum(cross(t[2], t[0], q[i]));
            if (s1 == s2 && s2 == s3) return false;
        }
        return true;
    }

    private static boolean par(int[] a, int[] b, int[] c, int[] d) {              // segment ab parallel to cd
        return (long) (b[0] - a[0]) * (d[1] - c[1]) - (long) (b[1] - a[1]) * (d[0] - c[0]) == 0;
    }

    // APPROACH 2 (OPTIMAL): parallel segment pairs on different lines, minus parallelograms (equal-midpoint segment pairs).
    // Time O(n^2 log n)   Space O(n^2)
    static long countByDirections(int[][] p) {
        int n = p.length, m = n * (n - 1) / 2;
        long[] slope = new long[m], line = new long[m], mid = new long[m], midSlope = new long[m];
        int t = 0;
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++) {
                int dx = p[j][0] - p[i][0], dy = p[j][1] - p[i][1];
                if (dx < 0 || (dx == 0 && dy < 0)) { dx = -dx; dy = -dy; }          // fixed sign: one representative per direction
                int g = gcd(dx, Math.abs(dy));
                dx /= g;
                dy /= g;
                long sk = (long) dx * 4001 + (dy + 2000);                           // direction id < 2^23
                long c = (long) dx * p[i][1] - (long) dy * p[i][0];                 // identical for every point on the same line
                long mk = (long) (p[i][0] + p[j][0] + 2000) * 4001 + (p[i][1] + p[j][1] + 2000);   // midpoint id < 2^24
                slope[t] = sk;
                line[t] = (sk << 24) | (c + (1 << 23));
                mid[t] = mk;
                midSlope[t] = (mk << 23) | sk;
                t++;
            }
        long parallelPairs = pairsOfEqual(slope) - pairsOfEqual(line);
        long parallelograms = pairsOfEqual(mid) - pairsOfEqual(midSlope);
        return parallelPairs - parallelograms;
    }

    private static long pairsOfEqual(long[] a) {                                  // sum over groups of equal keys of C(size, 2)
        Arrays.sort(a);
        long total = 0;
        for (int i = 0; i < a.length; ) {
            int j = i;
            while (j < a.length && a[j] == a[i]) j++;
            long s = j - i;
            total += s * (s - 1) / 2;
            i = j;
        }
        return total;
    }

    private static int gcd(int a, int b) { return b == 0 ? a : gcd(b, a % b); }

    /*
     * TIPS & TRICKS
     *  - "Count shapes defined by parallel sides" => normalise directions (gcd + sign) and group; pairs-in-groups is sum C(cnt, 2).
     *  - Same direction is not enough: also remove pairs on the SAME line (use the line constant dx*y - dy*x, or slope + intercept).
     *  - Inclusion-exclusion for shapes with two parallel pairs: a parallelogram is counted twice, subtract it once. Parallelogram <=>
     *    diagonals bisect each other <=> two segments with the same midpoint (and different lines).
     *  - Avoid floating point slopes; use integer (dx, dy) / gcd. Pack keys into one long and sort - much faster than HashMap<String, ...>.
     *  - Related: 3623 Count Number of Trapezoids I, 149 Max Points on a Line, 939 Minimum Area Rectangle, 963 Minimum Area Rectangle II, 447.
     */

    public static void main(String[] args) {
        int[][] p1 = {{-3, 2}, {3, 0}, {2, 3}, {3, 2}, {2, -3}};
        int[][] p2 = {{0, 0}, {1, 0}, {0, 1}, {2, 1}};
        ck("ex1", 2, countByDirections(p1));
        ck("ex2", 1, countByDirections(p2));
        ck("bf ex1", 2, bruteForce(p1));
        ck("bf ex2", 1, bruteForce(p2));
        int[][] square = {{0, 0}, {1, 0}, {0, 1}, {1, 1}};
        ck("square", 1, countByDirections(square));                               // a parallelogram counts once
        ck("collinear", 0, countByDirections(new int[][]{{0, 0}, {1, 0}, {2, 0}, {3, 0}}));
        int[][] grid = new int[9][];
        for (int i = 0; i < 9; i++) grid[i] = new int[]{i % 3, i / 3};
        ck("3x3 grid", bruteForce(grid), countByDirections(grid));
        Random rnd = new Random(175);
        for (int it = 0; it < 1500; it++) {
            int n = 4 + rnd.nextInt(7), span = 3 + rnd.nextInt(3);
            boolean[] used = new boolean[span * span];
            int[][] p = new int[Math.min(n, span * span)][];
            for (int i = 0; i < p.length; i++) {
                int cell;
                do cell = rnd.nextInt(span * span); while (used[cell]);
                used[cell] = true;
                p[i] = new int[]{cell % span - 1, cell / span - 1};
            }
            ck("random", bruteForce(p), countByDirections(p));
        }
        for (int it = 0; it < 6; it++) {                                           // sparse points, large coordinates (few degenerate cases)
            int n = 14;
            java.util.Set<Long> seen = new java.util.HashSet<>();
            int[][] p = new int[n][];
            for (int i = 0; i < n; ) {
                int x = rnd.nextInt(2001) - 1000, y = rnd.nextInt(2001) - 1000;
                if (seen.add((long) x * 5000 + y)) p[i++] = new int[]{x, y};
            }
            ck("random big", bruteForce(p), countByDirections(p));
        }
        System.out.println("LC 3625: all approaches passed");
    }

    private static void ck(String n, long e, long g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
