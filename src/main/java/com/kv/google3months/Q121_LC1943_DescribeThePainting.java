package com.kv.google3months;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * =====================================================================================
 * Q121 | LeetCode 1943 - Describe the Painting   [Medium]
 * Topics: Array, Hash Table, Sorting, Prefix Sum, Sweep Line
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1943 - Describe the Painting)
 *   https://leetcode.com/problems/describe-the-painting/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   There is a long and thin painting that can be represented by a number line. The painting was painted with multiple
 *   overlapping segments where each segment was painted with a unique color. You are given a 2D integer array segments,
 *   where segments[i] = [start_i, end_i, color_i] represents the half-closed segment [start_i, end_i) with color_i as the
 *   color.
 *
 *   The colors in the overlapping segments of the painting were mixed when it was painted. When two or more colors mix,
 *   they form a new color that can be represented as a set of mixed colors.
 *
 *   - For example, if colors 2, 4, and 6 are mixed, then the resulting mixed color is {2,4,6}.
 *
 *   For the sake of simplicity, you should only output the sum of the elements in the set rather than the full set.
 *
 *   You want to describe the painting with the minimum number of non-overlapping half-closed segments of these mixed
 *   colors. These segments can be represented by the 2D array painting where painting[j] = [left_j, right_j, mix_j]
 *   describes a half-closed segment [left_j, right_j) with the mixed color sum of mix_j.
 *
 *   - For example, the painting created with segments = [[1,4,5],[1,7,7]] can be described by painting =
 *     [[1,4,12],[4,7,7]] because:
 *
 *   - [1,4) is colored {5,7} (with a sum of 12) from both the first and second segments.
 *   - [4,7) is colored {7} from only the second segment.
 *
 *   Return the 2D array painting describing the finished painting (excluding any parts that are not painted). You may
 *   return the segments in any order.
 *
 *   A half-closed segment [a, b) is the section of the number line between points a and b including point a and not
 *   including point b.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: segments = [[1,4,5],[4,7,7],[1,7,9]]
 *   Output: [[1,4,14],[4,7,16]]
 *   Explanation: The painting can be described as follows:
 *   - [1,4) is colored {5,9} (with a sum of 14) from the first and third segments.
 *   - [4,7) is colored {7,9} (with a sum of 16) from the second and third segments.
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: segments = [[1,7,9],[6,8,15],[8,10,7]]
 *   Output: [[1,6,9],[6,7,24],[7,8,15],[8,10,7]]
 *   Explanation: The painting can be described as follows:
 *   - [1,6) is colored 9 from the first segment.
 *   - [6,7) is colored {9,15} (with a sum of 24) from the first and second segments.
 *   - [7,8) is colored 15 from the second segment.
 *   - [8,10) is colored 7 from the third segment.
 *
 *   Example 3:
 *
 *   [image on LeetCode]
 *
 *   Input: segments = [[1,4,5],[1,4,7],[4,7,1],[4,7,11]]
 *   Output: [[1,4,12],[4,7,12]]
 *   Explanation: The painting can be described as follows:
 *   - [1,4) is colored {5,7} (with a sum of 12) from the first and second segments.
 *   - [4,7) is colored {1,11} (with a sum of 12) from the third and fourth segments.
 *   Note that returning a single segment [1,7) is incorrect because the mixed color sets are different.
 *
 *   Constraints:
 *
 *   - 1 <= segments.length <= 2 * 10^4
 *   - segments[i].length == 3
 *   - 1 <= start_i < end_i <= 10^5
 *   - 1 <= color_i <= 10^9
 *   - Each color_i is distinct.
 *
 * PROBLEM
 *   segments[i] = [start, end, color] (half-open [start, end), all colors UNIQUE). Overlapping segments MIX
 *   their colors; the mixed color is the SUM of the colors involved. Return the painting as the minimal list
 *   of non-overlapping half-open segments [left, right, mixedColorSum], skipping unpainted parts.
 *   [[1,4,5],[4,7,7],[1,7,9]] -> [[1,4,14],[4,7,16]]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- SWEEP LINE with a DIFFERENCE MAP
 *   A segment adds `color` at `start` and removes it at `end`. Collect these events in a sorted map
 *   (coordinate -> delta). Sweep the coordinates in order keeping the running sum; each pair of consecutive
 *   coordinates with a non-zero sum is one output segment.
 *   Why splitting at every endpoint is right: colors are distinct, so ANY endpoint changes the SET of mixed
 *   colors (and hence the mix), thus every endpoint must split a segment. Only a zero running sum means
 *   "unpainted" (colors are >= 1, so the sum is 0 iff nothing covers the point).
 *
 * STEP 2: EDGE CASES
 *   - gaps between painted regions (running sum == 0) must NOT be output
 *   - touching segments with different colors still produce two output segments
 *   - colors up to 10^9 and many overlaps -> long sums
 *   - segments sharing the same start/end ; a single segment
 */
public class Q121_LC1943_DescribeThePainting {

    // APPROACH 1 (OPTIMAL): TreeMap difference events + one sweep.
    // Time O(n log n)   Space O(n)
    static List<List<Long>> treeMapSweep(int[][] segments) {
        TreeMap<Integer, Long> delta = new TreeMap<>();
        for (int[] s : segments) {
            delta.merge(s[0], (long) s[2], Long::sum);
            delta.merge(s[1], -(long) s[2], Long::sum);
        }
        List<List<Long>> res = new ArrayList<>();
        long sum = 0;
        int prev = -1;
        for (Map.Entry<Integer, Long> e : delta.entrySet()) {
            if (sum != 0) res.add(Arrays.asList((long) prev, (long) e.getKey(), sum));      // [prev, current) carried `sum`
            sum += e.getValue();
            prev = e.getKey();
        }
        return res;
    }

    // APPROACH 2: Difference ARRAY over the coordinate range (when coordinates are bounded, e.g. <= 10^5).
    // Time O(n + maxCoord)   Space O(maxCoord)
    static List<List<Long>> differenceArray(int[][] segments) {
        int max = 0;
        for (int[] s : segments) max = Math.max(max, s[1]);
        long[] diff = new long[max + 2];
        boolean[] boundary = new boolean[max + 2];
        for (int[] s : segments) { diff[s[0]] += s[2]; diff[s[1]] -= s[2]; boundary[s[0]] = boundary[s[1]] = true; }
        List<List<Long>> res = new ArrayList<>();
        long sum = 0;
        int prev = -1;
        for (int x = 0; x <= max; x++) {
            if (!boundary[x]) continue;                                                       // only endpoints can change the mix
            if (sum != 0) res.add(Arrays.asList((long) prev, (long) x, sum));
            sum += diff[x];
            prev = x;
        }
        return res;
    }

    /*
     * TIPS & TRICKS
     *  - "Overlapping intervals, aggregate over each region" => SWEEP LINE: +value at start, -value at end,
     *    running sum between consecutive event coordinates (the same idea as 253 Meeting Rooms II, 56, 759).
     *  - Use a TreeMap for sparse/huge coordinates; a plain difference array when coordinates are small.
     *  - Think about WHEN to split output pieces: here every endpoint (distinct colors guarantee the mix
     *    changes); if colors could repeat you must compare mixes (sets), not sums.
     *  - Related: 253, 759, 1094 Car Pooling, 218 Skyline, 731, 2251 Number of Flowers in Full Bloom, 370 Range Addition.
     */

    public static void main(String[] args) {
        int[][][] in = {{{1, 4, 5}, {4, 7, 7}, {1, 7, 9}}, {{1, 7, 9}, {6, 8, 15}, {8, 10, 7}}, {{1, 4, 5}, {1, 4, 7}, {4, 7, 1}, {4, 7, 11}}, {{1, 2, 3}}, {{1, 2, 3}, {5, 6, 4}}, {{1, 3, 2}, {3, 5, 4}}};
        String[] e = {"[[1, 4, 14], [4, 7, 16]]", "[[1, 6, 9], [6, 7, 24], [7, 8, 15], [8, 10, 7]]", "[[1, 4, 12], [4, 7, 12]]", "[[1, 2, 3]]", "[[1, 2, 3], [5, 6, 4]]", "[[1, 3, 2], [3, 5, 4]]"};
        for (int i = 0; i < in.length; i++) {
            ck("treeMapSweep", e[i], treeMapSweep(in[i]));
            ck("differenceArray", e[i], differenceArray(in[i]));
        }
        System.out.println("LC 1943: all approaches passed");
    }

    private static void ck(String n, String e, List<List<Long>> g) { if (!e.equals(g.toString())) throw new AssertionError(n + " expected " + e + " got " + g); }
}
