package com.kv.google3months;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * =====================================================================================
 * Q093 | LeetCode 835 - Image Overlap   [Medium]
 * Topics: Array, Matrix
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 835 - Image Overlap)
 *   https://leetcode.com/problems/image-overlap/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given two images, img1 and img2, represented as binary, square matrices of size n x n. A binary matrix has
 *   only 0s and 1s as values.
 *
 *   We translate one image however we choose by sliding all the 1 bits left, right, up, and/or down any number of units.
 *   We then place it on top of the other image. We can then calculate the overlap by counting the number of positions that
 *   have a 1 in both images.
 *
 *   Note also that a translation does not include any kind of rotation. Any 1 bits that are translated outside of the
 *   matrix borders are erased.
 *
 *   Return the largest possible overlap.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: img1 = [[1,1,0],[0,1,0],[0,1,0]], img2 = [[0,0,0],[0,1,1],[0,0,1]]
 *   Output: 3
 *   Explanation: We translate img1 to right by 1 unit and down by 1 unit.
 *
 *   The number of positions that have a 1 in both images is 3 (shown in red).
 *
 *   Example 2:
 *
 *   Input: img1 = [[1]], img2 = [[1]]
 *   Output: 1
 *
 *   Example 3:
 *
 *   Input: img1 = [[0]], img2 = [[0]]
 *   Output: 0
 *
 *   Constraints:
 *
 *   - n == img1.length == img1[i].length
 *   - n == img2.length == img2[i].length
 *   - 1 <= n <= 30
 *   - img1[i][j] is either 0 or 1.
 *   - img2[i][j] is either 0 or 1.
 *
 * PROBLEM
 *   Two n x n binary images. You may TRANSLATE one image (shift up/down/left/right by any amount, cells
 *   shifted outside disappear) but not rotate it. Return the maximum number of positions where both
 *   images have a 1.
 *   img1=[[1,1,0],[0,1,0],[0,1,0]], img2=[[0,0,0],[0,1,1],[0,0,1]] -> 3
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   A translation is a vector (dx, dy) with |dx|, |dy| < n  => only (2n-1)^2 candidate shifts.
 *   Two ways to evaluate a shift:
 *     (a) Overlay and AND the cells: O(n^2) per shift => O(n^4) total.
 *     (b) VOTING / difference vectors: for every pair (1 in img1, 1 in img2) that would coincide after a
 *         shift, the shift is (r2 - r1, c2 - c1). Count votes per shift in a hash map; the maximum count
 *         is the answer. Cost = (#ones1 * #ones2), which beats n^4 when the images are sparse.
 *
 * STEP 2: EDGE CASES
 *   - n = 1 ; no ones in one image -> 0 ; all ones (answer n^2 at shift 0)
 *   - negative shifts: encode (dx, dy) as a single key with an offset
 *   - shifting out of range must DROP cells, not wrap around
 */
public class Q093_LC0835_ImageOverlap {

    // APPROACH 1: Brute force - try every shift and count overlapping ones.
    // Time O(n^4)   Space O(1)
    static int bruteForce(int[][] a, int[][] b) {
        int n = a.length, best = 0;
        for (int dx = -n + 1; dx < n; dx++)
            for (int dy = -n + 1; dy < n; dy++) {
                int count = 0;
                for (int r = 0; r < n; r++)
                    for (int c = 0; c < n; c++) {
                        int nr = r + dx, nc = c + dy;
                        if (nr >= 0 && nc >= 0 && nr < n && nc < n && a[r][c] == 1 && b[nr][nc] == 1) count++;
                    }
                best = Math.max(best, count);
            }
        return best;
    }

    // APPROACH 2 (OPTIMAL for sparse images): Collect the ones, vote for each translation vector.
    // Time O(|ones1| * |ones2|)   Space O(n^2)
    static int vectorVoting(int[][] a, int[][] b) {
        int n = a.length;
        List<int[]> ones1 = onesOf(a), ones2 = onesOf(b);
        Map<Integer, Integer> votes = new HashMap<>();
        int best = 0;
        for (int[] p : ones1)
            for (int[] q : ones2) {
                int key = (q[0] - p[0] + n) * (2 * n + 1) + (q[1] - p[1] + n);        // unique id per (dx, dy)
                int v = votes.merge(key, 1, Integer::sum);
                best = Math.max(best, v);
            }
        return best;
    }

    private static List<int[]> onesOf(int[][] g) {
        List<int[]> res = new ArrayList<>();
        for (int r = 0; r < g.length; r++) for (int c = 0; c < g.length; c++) if (g[r][c] == 1) res.add(new int[] {r, c});
        return res;
    }

    // APPROACH 3: Same voting, using a flat int[] counter instead of a HashMap (the key range is bounded).
    // Time O(|ones1| * |ones2|)   Space O((2n)^2)
    static int vectorVotingArray(int[][] a, int[][] b) {
        int n = a.length, size = 2 * n + 1;
        int[] votes = new int[size * size];
        int best = 0;
        for (int[] p : onesOf(a))
            for (int[] q : onesOf(b)) best = Math.max(best, ++votes[(q[0] - p[0] + n) * size + (q[1] - p[1] + n)]);
        return best;
    }

    /*
     * TIPS & TRICKS
     *  - "Best alignment of two sparse patterns" => count difference vectors between all pairs; the most
     *    frequent vector is the best translation (a discrete Hough vote / cross-correlation).
     *  - Encode a 2D offset in a single int key (offset negatives by n).
     *  - Dense inputs: bit tricks / FFT (convolution) give O(n^2 log n) - mention only.
     *  - Related: 48 Rotate Image, 867 Transpose, 1861, 2022, 1582 Special Positions, 74/240 Search a 2D Matrix.
     */

    public static void main(String[] args) {
        int[][][][] t = {
            {{{1, 1, 0}, {0, 1, 0}, {0, 1, 0}}, {{0, 0, 0}, {0, 1, 1}, {0, 0, 1}}}, {{{1}}, {{1}}}, {{{0}}, {{0}}}, {{{1}}, {{0}}},
            {{{1, 1}, {1, 1}}, {{1, 1}, {1, 1}}}, {{{1, 0}, {0, 1}}, {{0, 1}, {1, 0}}}, {{{1, 0, 0}, {0, 0, 0}, {0, 0, 1}}, {{0, 0, 0}, {0, 1, 0}, {0, 0, 0}}}
        };
        int[] e = {3, 1, 0, 0, 4, 1, 1};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i][0], t[i][1]));
            ck("vectorVoting", e[i], vectorVoting(t[i][0], t[i][1]));
            ck("vectorVotingArray", e[i], vectorVotingArray(t[i][0], t[i][1]));
        }
        System.out.println("LC 835: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
