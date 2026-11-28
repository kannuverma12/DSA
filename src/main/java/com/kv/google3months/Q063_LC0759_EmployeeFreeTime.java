package com.kv.google3months;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;
import java.util.TreeMap;

/**
 * =====================================================================================
 * Q063 | LeetCode 759 - Employee Free Time   [Hard]   (premium problem)
 * Topics: Array, Sweep Line, Sorting, Heap
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 759 - Employee Free Time)
 *   https://leetcode.com/problems/employee-free-time/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   (LeetCode Premium - the statement is not publicly viewable; see the PROBLEM summary below.)
 *
 * PROBLEM
 *   schedule[i] = sorted, non-overlapping working intervals [start, end] of employee i. Return the
 *   FINITE intervals during which ALL employees are free (positive length, not (-inf,first) / (last,inf)).
 *   [[[1,2],[5,6]],[[1,3]],[[4,10]]] -> [[3,4]]
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   Free time for everyone = the GAPS in the UNION of everyone's busy time.
 *   So: merge all busy intervals (Q024 Merge Intervals) and report the gaps between consecutive merged
 *   intervals. Three ways to get the merged order:
 *     (a) flatten + sort by start, sweep keeping the max end so far
 *     (b) sweep-line events (+1 at start, -1 at end); gap when the active count returns to 0
 *     (c) K-WAY MERGE with a min-heap - exploits that each employee's list is already sorted
 *
 * STEP 2: EDGE CASES
 *   - touching intervals ([1,2],[2,3]) leave NO gap (gap needs end < next start)
 *   - one employee ; everyone busy continuously -> []
 *   - nested intervals (use max end, not the last end)
 *   - do not report time before the earliest start or after the latest end
 */
public class Q063_LC0759_EmployeeFreeTime {

    // APPROACH 1: Flatten, sort by start, sweep tracking the farthest end.
    // Time O(N log N)   Space O(N)
    static List<int[]> sortAndSweep(int[][][] schedule) {
        List<int[]> all = new ArrayList<>();
        for (int[][] emp : schedule) 
            for (int[] iv : emp) 
                all.add(iv);

        all.sort((a, b) -> a[0] - b[0]);

        List<int[]> free = new ArrayList<>();
        int end = all.get(0)[1];
        for (int[] iv : all) {
            if (iv[0] > end) 
                free.add(new int[] {end, iv[0]});
            end = Math.max(end, iv[1]);
        }
        return free;
    }

    // APPROACH 2: Sweep line over +1/-1 events in a TreeMap.
    // Time O(N log N)   Space O(N)
    static List<int[]> events(int[][][] schedule) {
        TreeMap<Integer, Integer> delta = new TreeMap<>();
        for (int[][] emp : schedule)
            for (int[] iv : emp) { delta.merge(iv[0], 1, Integer::sum); delta.merge(iv[1], -1, Integer::sum); }
        List<int[]> free = new ArrayList<>();
        int active = 0, gapStart = -1;
        for (java.util.Map.Entry<Integer, Integer> e : delta.entrySet()) {
            active += e.getValue();
            if (active == 0) gapStart = e.getKey();                           // everyone just became free
            else if (gapStart != -1 && gapStart < e.getKey() && active == e.getValue()) {
                free.add(new int[] {gapStart, e.getKey()});                    // first busy event after a free stretch
                gapStart = -1;
            }
        }
        return free;
    }

    // APPROACH 3 (OPTIMAL for huge, pre-sorted inputs): K-way merge with a min-heap, O(N log k).
    // Heap entries: {employee, index in that employee's list}.
    // Time O(N log k)   Space O(k)
    static List<int[]> heapKWayMerge(int[][][] schedule) {
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> schedule[a[0]][a[1]][0] - schedule[b[0]][b[1]][0]);
        for (int e = 0; e < schedule.length; e++) if (schedule[e].length > 0) pq.add(new int[] {e, 0});
        List<int[]> free = new ArrayList<>();
        int end = schedule[pq.peek()[0]][pq.peek()[1]][1];
        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            int[] iv = schedule[cur[0]][cur[1]];
            if (iv[0] > end) free.add(new int[] {end, iv[0]});
            end = Math.max(end, iv[1]);
            if (cur[1] + 1 < schedule[cur[0]].length) pq.add(new int[] {cur[0], cur[1] + 1});
        }
        return free;
    }

    /*
     * TIPS & TRICKS
     *  - "Free time for ALL" = complement of the UNION of busy time. Union via sort+merge, complement = gaps.
     *  - When each input list is already sorted, a heap-based k-way merge avoids a full sort.
     *  - Keep `end = max(end, current end)` - nested intervals will otherwise create phantom gaps.
     *  - Related: 56 Merge Intervals, 57 Insert Interval, 986 Interval List Intersections, 253/2402 Meeting Rooms,
     *    1943 Describe the Painting, 731/732 My Calendar, 715 Range Module, 435.
     */

    public static void main(String[] args) {
        int[][][][] in = {
            {{{1, 2}, {5, 6}}, {{1, 3}}, {{4, 10}}},
            {{{1, 3}, {6, 7}}, {{2, 4}}, {{2, 5}, {9, 12}}},
            {{{1, 2}, {2, 3}}},
            {{{1, 10}}, {{2, 3}, {4, 5}}},
            {{{1, 2}}, {{5, 6}}}
        };
        int[][][] e = {{{3, 4}}, {{5, 6}, {7, 9}}, {}, {}, {{2, 5}}};
        for (int i = 0; i < in.length; i++) {
            ck("sortAndSweep", e[i], sortAndSweep(in[i]));
            ck("events", e[i], events(in[i]));
            ck("heapKWayMerge", e[i], heapKWayMerge(in[i]));
        }
        System.out.println("LC 759: all approaches passed");
    }

    private static void ck(String n, int[][] e, List<int[]> g) {
        int[][] got = g.toArray(new int[0][]);
        if (!Arrays.deepEquals(e, got)) throw new AssertionError(n + " expected " + Arrays.deepToString(e) + " got " + Arrays.deepToString(got));
    }
}
