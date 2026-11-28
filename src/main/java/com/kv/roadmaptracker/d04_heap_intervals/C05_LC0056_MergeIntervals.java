package com.kv.roadmaptracker.d04_heap_intervals;

// ROADMAP: Day 4 · Heap, intervals, linked-list basics · Core 5 of 9

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * =====================================================================================
 * Q024 | LeetCode 56 - Merge Intervals   [Medium]
 * Topics: Array, Sorting
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 56 - Merge Intervals)
 *   https://leetcode.com/problems/merge-intervals/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an array of intervals where intervals[i] = [start_i, end_i], merge all overlapping intervals, and return an
 *   array of the non-overlapping intervals that cover all the intervals in the input.
 *
 *   Example 1:
 *
 *   Input: intervals = [[1,3],[2,6],[8,10],[15,18]]
 *   Output: [[1,6],[8,10],[15,18]]
 *   Explanation: Since intervals [1,3] and [2,6] overlap, merge them into [1,6].
 *
 *   Example 2:
 *
 *   Input: intervals = [[1,4],[4,5]]
 *   Output: [[1,5]]
 *   Explanation: Intervals [1,4] and [4,5] are considered overlapping.
 *
 *   Example 3:
 *
 *   Input: intervals = [[4,7],[1,4]]
 *   Output: [[1,7]]
 *   Explanation: Intervals [1,4] and [4,7] are considered overlapping.
 *
 *   Constraints:
 *
 *   - 1 <= intervals.length <= 10^4
 *   - intervals[i].length == 2
 *   - 0 <= start_i <= end_i <= 10^4
 *
 * PROBLEM
 *   Merge all overlapping intervals. [[1,3],[2,6],[8,10],[15,18]] -> [[1,6],[8,10],[15,18]]
 *   Touching intervals ([1,4],[4,5]) DO overlap -> [1,5].
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   Interval problems => SORT BY START. After sorting, an interval can only overlap the LAST
 *   merged one: if start <= last.end, extend last.end = max(last.end, end); else begin a new one.
 *   Alternative view: SWEEP LINE over +1/-1 events (start/end).
 *
 * STEP 2: EDGE CASES
 *   - single interval; empty input
 *   - fully contained interval ([1,10],[2,3]) -> must use max() for end
 *   - touching intervals; identical intervals; unsorted input
 *   - do not compare with `<` when touching counts as overlap (use <=)
 */
public class C05_LC0056_MergeIntervals {

    // APPROACH 1: Brute force - repeatedly merge any overlapping pair until no change.
    // Time O(n^3) worst   Space O(n)
    static int[][] bruteForce(int[][] in) {
        List<int[]> list = new ArrayList<>();
        for (int[] x : in) list.add(x.clone());
        boolean changed = true;
        while (changed) {
            changed = false;
            outer:
            for (int i = 0; i < list.size(); i++)
                for (int j = i + 1; j < list.size(); j++) {
                    int[] a = list.get(i), b = list.get(j);
                    if (a[0] <= b[1] && b[0] <= a[1]) {
                        a[0] = Math.min(a[0], b[0]);
                        a[1] = Math.max(a[1], b[1]);
                        list.remove(j);
                        changed = true;
                        break outer;
                    }
                }
        }
        list.sort((x, y) -> x[0] - y[0]);
        return list.toArray(new int[0][]);
    }

    // APPROACH 2 (OPTIMAL, expected): Sort by start, one linear merge pass.
    // Time O(n log n)   Space O(n) (output) / O(log n) sort
    static int[][] sortAndMerge(int[][] in) {
        if (in.length == 0) return new int[0][];
        int[][] s = in.clone();
        Arrays.sort(s, (x, y) -> Integer.compare(x[0], y[0]));
        List<int[]> out = new ArrayList<>();
        int[] cur = s[0].clone();
        for (int i = 1; i < s.length; i++) {
            if (s[i][0] <= cur[1]) 
                cur[1] = Math.max(cur[1], s[i][1]);
            else { 
                out.add(cur); 
                cur = s[i].clone(); 
            }
        }
        out.add(cur);
        return out.toArray(new int[0][]);
    }

    // APPROACH 3: Sweep line with a TreeMap of events (+1 at start, -1 at end+... ).
    // Starts are processed before ends at the same coordinate so touching intervals merge.
    // Time O(n log n)   Space O(n)
    static int[][] sweepLine(int[][] in) {
        TreeMap<Integer, int[]> ev = new TreeMap<>();      // coord -> {starts, ends}
        for (int[] x : in) {
            ev.computeIfAbsent(x[0], k -> new int[2])[0]++;
            ev.computeIfAbsent(x[1], k -> new int[2])[1]++;
        }
        List<int[]> out = new ArrayList<>();
        int open = 0, begin = 0;
        for (Map.Entry<Integer, int[]> e : ev.entrySet()) {
            if (open == 0) begin = e.getKey();
            open += e.getValue()[0];
            open -= e.getValue()[1];
            if (open == 0) out.add(new int[] {begin, e.getKey()});
        }
        return out.toArray(new int[0][]);
    }

    /*
     * TIPS & TRICKS
     *  - Interval question? Step 1 is almost always: SORT BY START (or by END for scheduling
     *    / greedy "max non-overlapping" like 435, 452).
     *  - Keep a "current" interval and compare the next one with its END only.
     *  - Overlap test for [a,b] & [c,d]: a <= d && c <= b (touching included).
     *  - Related: 57 Insert Interval, 252/253 Meeting Rooms, 435, 452, 986, 759 Employee Free Time,
     *    1943 Describe the Painting (sweep with prefix sum), 2402 Meeting Rooms III.
     */

    public static void main(String[] args) {
        int[][][] in = {
            {{1, 3}, {2, 6}, {8, 10}, {15, 18}}, {{1, 4}, {4, 5}}, {{1, 4}, {0, 4}}, {{1, 10}, {2, 3}, {4, 5}},
            {{5, 6}, {1, 2}, {3, 4}}, {{1, 4}, {2, 3}}, {{1, 1}}, {{2, 3}, {4, 5}, {6, 7}, {8, 9}, {1, 10}}
        };
        int[][][] e = {
            {{1, 6}, {8, 10}, {15, 18}}, {{1, 5}}, {{0, 4}}, {{1, 10}}, {{1, 2}, {3, 4}, {5, 6}}, {{1, 4}}, {{1, 1}}, {{1, 10}}
        };
        for (int i = 0; i < in.length; i++) {
            ck("bruteForce", e[i], bruteForce(in[i]));
            ck("sortAndMerge", e[i], sortAndMerge(in[i]));
            ck("sweepLine", e[i], sweepLine(in[i]));
        }
        System.out.println("LC 56: all approaches passed");
    }

    private static void ck(String n, int[][] e, int[][] g) { if (!Arrays.deepEquals(e, g)) throw new AssertionError(n + " expected " + Arrays.deepToString(e) + " got " + Arrays.deepToString(g)); }
}
