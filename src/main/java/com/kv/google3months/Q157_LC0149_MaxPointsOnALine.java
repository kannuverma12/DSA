package com.kv.google3months;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * Q157 | LeetCode 149 - Max Points on a Line   [Hard]
 * Topics: Array, Hash Table, Math, Geometry
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 149 - Max Points on a Line)
 *   https://leetcode.com/problems/max-points-on-a-line/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an array of points where points[i] = [x_i, y_i] represents a point on the X-Y plane, return the maximum number
 *   of points that lie on the same straight line.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: points = [[1,1],[2,2],[3,3]]
 *   Output: 3
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: points = [[1,1],[3,2],[5,3],[4,1],[2,3],[1,4]]
 *   Output: 4
 *
 *   Constraints:
 *
 *   - 1 <= points.length <= 300
 *   - points[i].length == 2
 *   - -10^4 <= x_i, y_i <= 10^4
 *   - All the points are unique.
 *
 * PROBLEM
 *   Given distinct points on the plane, return the MAXIMUM number of points that lie on the same straight line.
 *   [[1,1],[2,2],[3,3]] -> 3      [[1,1],[3,2],[5,3],[4,1],[2,3],[1,4]] -> 4
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "fix an anchor, group the others by DIRECTION"
 *   Two points define a line. For a fixed anchor point A, every other point P lies on the same line through A as
 *   every other point with the SAME direction (slope) from A. So: for each anchor count points per slope in a
 *   hash map and keep the maximum (+1 for the anchor itself). O(n^2) time overall.
 *   FLOATING POINT SLOPES ARE WRONG (1/3 vs 2/6 are fine, but 1e-9 differences collide): represent the direction
 *   as the REDUCED fraction (dy/g, dx/g) with a canonical sign, g = gcd(|dx|, |dy|). Vertical lines are
 *   (1, 0)-style, horizontal (0, 1)-style - no division by zero.
 *
 * STEP 2: EDGE CASES
 *   - 1 or 2 points -> the count itself ; all points collinear ; vertical (dx = 0) and horizontal (dy = 0) lines
 *   - negative slopes: normalise the sign (make dx positive, or dx = 0 and dy positive) so (1,-1) == (-1,1)
 *   - duplicates are excluded by the problem (otherwise count them separately)
 *   - never use `double` slopes (precision) ; avoid int overflow in cross products (coordinates <= 10^4: fine)
 */
public class Q157_LC0149_MaxPointsOnALine {

    // APPROACH 1: Brute force - for every pair of points count all points collinear with them (cross product).
    // Time O(n^3)   Space O(1)
    static int bruteForce(int[][] p) {
        int n = p.length;
        if (n <= 2) return n;
        int best = 2;
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++) {
                int count = 2;
                for (int k = j + 1; k < n; k++)
                    if ((long) (p[j][0] - p[i][0]) * (p[k][1] - p[i][1]) == (long) (p[j][1] - p[i][1]) * (p[k][0] - p[i][0])) count++;
                best = Math.max(best, count);
            }
        return best;
    }

    // APPROACH 2 (OPTIMAL): Anchor + HashMap of reduced direction vectors.
    // Time O(n^2 log C) (gcd)   Space O(n)
    static int slopeMap(int[][] p) {
        int n = p.length;
        if (n <= 2) return n;
        int best = 1;
        for (int i = 0; i < n; i++) {
            Map<String, Integer> dirs = new HashMap<>();
            int localBest = 0;
            for (int j = i + 1; j < n; j++) {                           // only points AFTER i (earlier anchors already covered the rest)
                int dx = p[j][0] - p[i][0], dy = p[j][1] - p[i][1];
                int g = gcd(Math.abs(dx), Math.abs(dy));
                dx /= g;
                dy /= g;
                if (dx < 0 || (dx == 0 && dy < 0)) { dx = -dx; dy = -dy; }          // canonical sign
                localBest = Math.max(localBest, dirs.merge(dx + "/" + dy, 1, Integer::sum));
            }
            best = Math.max(best, localBest + 1);                       // +1 for the anchor
        }
        return best;
    }

    private static int gcd(int a, int b) { return b == 0 ? a : gcd(b, a % b); }

    /*
     * TIPS & TRICKS
     *  - "Points on one line" => anchor + canonical DIRECTION hash. Reduce (dx, dy) by their gcd and normalise the
     *    sign. Do not use floating-point slopes.
     *  - Only look at j > i: a line with its leftmost-indexed point as anchor is counted exactly once.
     *  - Cross product == 0 tests collinearity without division: (b-a) x (c-a) = 0.
     *  - Related: 356 Line Reflection, 1232 Check If It Is a Straight Line, 3625 Count Number of Trapezoids II
     *    (same slope hashing), 939 Minimum Area Rectangle, 963, 812 Largest Triangle Area, 447 Number of Boomerangs.
     */

    public static void main(String[] args) {
        int[][][] t = {
            {{1, 1}, {2, 2}, {3, 3}}, {{1, 1}, {3, 2}, {5, 3}, {4, 1}, {2, 3}, {1, 4}}, {{0, 0}}, {{0, 0}, {1, 1}}, {{0, 0}, {0, 1}, {0, 2}, {5, 5}},
            {{0, 0}, {1, 0}, {2, 0}, {3, 1}}, {{1, 1}, {2, 2}, {3, 3}, {1, -1}, {2, -2}, {3, -3}}, {{-1, -1}, {0, 0}, {1, 1}, {2, 3}}, {{0, 0}, {94911151, 94911150}, {94911152, 94911151}}
        };
        int[] e = {3, 4, 1, 2, 3, 3, 3, 3, 2};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i]));
            ck("slopeMap", e[i], slopeMap(t[i]));
        }
        System.out.println("LC 149: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
