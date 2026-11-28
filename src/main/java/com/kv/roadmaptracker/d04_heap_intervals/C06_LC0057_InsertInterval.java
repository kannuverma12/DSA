package com.kv.roadmaptracker.d04_heap_intervals;

// ROADMAP: Day 4 · Heap, intervals, linked-list basics · Core 6 of 9

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * =====================================================================================
 * Q180 | LeetCode 57 - Insert Interval   [Medium]
 * Topics: Array, Intervals
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 57 - Insert Interval)
 *   https://leetcode.com/problems/insert-interval/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an array of non-overlapping intervals intervals where intervals[i] = [start_i, end_i] represent the
 *   start and the end of the i^th interval and intervals is sorted in ascending order by start_i. You are also given an
 *   interval newInterval = [start, end] that represents the start and end of another interval.
 *
 *   Two intervals are considered overlapping if they share at least one point.
 *
 *   Insert newInterval into intervals such that intervals is still sorted in ascending order by start_i and intervals
 *   still does not have any overlapping intervals (merge overlapping intervals if necessary).
 *
 *   Return intervals after the insertion.
 *
 *   Note that you don't need to modify intervals in-place. You can make a new array and return it.
 *
 *   Example 1:
 *
 *   Input: intervals = [[1,3],[6,9]], newInterval = [2,5]
 *   Output: [[1,5],[6,9]]
 *
 *   Example 2:
 *
 *   Input: intervals = [[1,2],[3,5],[6,7],[8,10],[12,16]], newInterval = [4,8]
 *   Output: [[1,2],[3,10],[12,16]]
 *   Explanation: Because the new interval [4,8] overlaps with [3,5],[6,7],[8,10].
 *
 *   Constraints:
 *
 *   - 0 <= intervals.length <= 10^4
 *   - intervals[i].length == 2
 *   - 0 <= start_i <= end_i <= 10^5
 *   - intervals is sorted by start_i in ascending order.
 *   - newInterval.length == 2
 *   - 0 <= start <= end <= 10^5
 *
 * PROBLEM
 *   `intervals` is a list of NON-OVERLAPPING intervals sorted by start. Insert newInterval, merging whatever overlaps,
 *   and return the resulting sorted non-overlapping list.
 *   [[1,3],[6,9]] + [2,5] -> [[1,5],[6,9]]      [[1,2],[3,5],[6,7],[8,10],[12,16]] + [4,8] -> [[1,2],[3,10],[12,16]]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the list is already sorted: ONE linear sweep in three phases
 *   1) copy every interval that ends BEFORE the new one starts   (interval.end < new.start)
 *   2) MERGE every interval that overlaps the new one: new.start = min(starts), new.end = max(ends)
 *      (overlap test: interval.start <= new.end), then add the merged interval
 *   3) copy the remaining intervals (they start after the merged one ends)
 *   Compared with Q024 (Merge Intervals) we skip the sort because the input is sorted - O(n) instead of O(n log n).
 *
 * STEP 2: EDGE CASES
 *   - empty list -> [newInterval] ; the new interval goes at the very start / very end (no overlap)
 *   - it swallows everything ; it is swallowed by one interval ; touching intervals ([1,3] + [3,5] merge)
 *   - phase conditions use `<` and `<=` deliberately - touching counts as overlap
 */
public class C06_LC0057_InsertInterval {

    // APPROACH 1: Append, sort by start, then run the standard merge (Q024) - the "reduce to a known problem" answer.
    // Time O(n log n)   Space O(n)
    static int[][] appendSortMerge(int[][] intervals, int[] add) {
        List<int[]> all = new ArrayList<>(Arrays.asList(intervals));
        all.add(add);
        all.sort((a, b) -> Integer.compare(a[0], b[0]));
        List<int[]> out = new ArrayList<>();
        int[] cur = all.get(0).clone();
        for (int i = 1; i < all.size(); i++) {
            if (all.get(i)[0] <= cur[1]) cur[1] = Math.max(cur[1], all.get(i)[1]);
            else { out.add(cur); cur = all.get(i).clone(); }
        }
        out.add(cur);
        return out.toArray(new int[0][]);
    }

    // APPROACH 2 (OPTIMAL): Three-phase linear scan.
    // Time O(n)   Space O(n) for the output
    static int[][] threePhase(int[][] intervals, int[] add) {
        List<int[]> out = new ArrayList<>();
        int i = 0, n = intervals.length;
        while (i < n && intervals[i][1] < add[0]) out.add(intervals[i++]);                    // entirely before
        int start = add[0], end = add[1];
        while (i < n && intervals[i][0] <= end) {                                              // overlapping or touching
            start = Math.min(start, intervals[i][0]);
            end = Math.max(end, intervals[i][1]);
            i++;
        }
        out.add(new int[] {start, end});
        while (i < n) out.add(intervals[i++]);                                                 // entirely after
        return out.toArray(new int[0][]);
    }

    // APPROACH 3: Binary search for the first and last overlapping intervals, then splice.
    // Time O(log n + n) (splice copies the output)   Space O(n)
    static int[][] binarySearchSplice(int[][] intervals, int[] add) {
        int n = intervals.length;
        int lo = 0, hi = n;                                                                    // first interval whose END >= add.start
        while (lo < hi) { int mid = lo + (hi - lo) / 2; if (intervals[mid][1] >= add[0]) hi = mid; else lo = mid + 1; }
        int first = lo;
        lo = first;
        hi = n;                                                                                // first interval whose START > add.end
        while (lo < hi) { int mid = lo + (hi - lo) / 2; if (intervals[mid][0] > add[1]) hi = mid; else lo = mid + 1; }
        int last = lo;                                                                         // overlapping block = [first, last)
        int[] merged = {add[0], add[1]};
        if (first < last) { merged[0] = Math.min(merged[0], intervals[first][0]); merged[1] = Math.max(merged[1], intervals[last - 1][1]); }
        List<int[]> out = new ArrayList<>();
        for (int k = 0; k < first; k++) out.add(intervals[k]);
        out.add(merged);
        for (int k = last; k < n; k++) out.add(intervals[k]);
        return out.toArray(new int[0][]);
    }

    /*
     * TIPS & TRICKS
     *  - Sorted, disjoint intervals + one insertion => 3 phases: BEFORE (end < new.start), MERGE (start <= new.end),
     *    AFTER. Say the two comparison operators out loud; `<` vs `<=` decides whether touching merges.
     *  - Because the list is sorted AND disjoint, the overlapping ones form one CONTIGUOUS block: binary search both
     *    ends for O(log n) location.
     *  - Related: Q024 56 Merge Intervals, 435 Non-overlapping Intervals, 986 Interval List Intersections, 715 (Q118),
     *    759 (Q063), 352 Data Stream as Disjoint Intervals, 1943 (Q121).
     */

    public static void main(String[] args) {
        int[][][] in = {{{1, 3}, {6, 9}}, {{1, 2}, {3, 5}, {6, 7}, {8, 10}, {12, 16}}, {}, {{1, 5}}, {{1, 5}}, {{3, 5}, {12, 15}}, {{1, 2}, {3, 4}}, {{1, 3}, {6, 9}}, {{2, 3}, {5, 7}}};
        int[][] add = {{2, 5}, {4, 8}, {5, 7}, {2, 3}, {6, 8}, {6, 6}, {0, 10}, {3, 6}, {1, 1}};
        int[][][] e = {{{1, 5}, {6, 9}}, {{1, 2}, {3, 10}, {12, 16}}, {{5, 7}}, {{1, 5}}, {{1, 5}, {6, 8}}, {{3, 5}, {6, 6}, {12, 15}}, {{0, 10}}, {{1, 9}}, {{1, 1}, {2, 3}, {5, 7}}};
        for (int i = 0; i < in.length; i++) {
            ck("appendSortMerge", e[i], appendSortMerge(in[i], add[i]));
            ck("threePhase", e[i], threePhase(in[i], add[i]));
            ck("binarySearchSplice", e[i], binarySearchSplice(in[i], add[i]));
        }
        System.out.println("LC 57: all approaches passed");
    }

    private static void ck(String n, int[][] e, int[][] g) { if (!Arrays.deepEquals(e, g)) throw new AssertionError(n + " expected " + Arrays.deepToString(e) + " got " + Arrays.deepToString(g)); }
}
