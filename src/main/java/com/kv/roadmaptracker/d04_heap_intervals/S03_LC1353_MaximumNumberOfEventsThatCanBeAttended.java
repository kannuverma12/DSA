package com.kv.roadmaptracker.d04_heap_intervals;

// ROADMAP: Day 4 · Heap, intervals, linked-list basics · Stretch 3 of 4

import java.util.Arrays;
import java.util.PriorityQueue;
import java.util.Random;
import java.util.TreeSet;

/**
 * =====================================================================================
 * Q126 | LeetCode 1353 - Maximum Number of Events That Can Be Attended   [Medium]
 * Topics: Array, Greedy, Sorting, Heap
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1353 - Maximum Number of Events That Can Be Attended)
 *   https://leetcode.com/problems/maximum-number-of-events-that-can-be-attended/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an array of events where events[i] = [startDay_i, endDay_i]. Every event i starts at startDay_i_ and
 *   ends at endDay_i.
 *
 *   You can attend an event i at any day d where startDay_i <= d <= endDay_i. You can only attend one event at any time d.
 *
 *   Return the maximum number of events you can attend.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: events = [[1,2],[2,3],[3,4]]
 *   Output: 3
 *   Explanation: You can attend all the three events.
 *   One way to attend them all is as shown.
 *   Attend the first event on day 1.
 *   Attend the second event on day 2.
 *   Attend the third event on day 3.
 *
 *   Example 2:
 *
 *   Input: events= [[1,2],[2,3],[3,4],[1,2]]
 *   Output: 4
 *
 *   Constraints:
 *
 *   - 1 <= events.length <= 10^5
 *   - events[i].length == 2
 *   - 1 <= startDay_i <= endDay_i <= 10^5
 *
 * PROBLEM
 *   events[i] = [startDay, endDay] (inclusive). You can attend an event on ANY day d in [start, end], but at
 *   most ONE event per day. Return the maximum number of events you can attend.
 *   [[1,2],[2,3],[3,4]] -> 3      [[1,2],[2,3],[3,4],[1,2]] -> 4
 *
 * STEP 1: RECOGNISE THE PATTERN  -- GREEDY: "earliest deadline first"
 *   Walk through the DAYS in order. On each day, among all events that have STARTED and not yet expired,
 *   attend the one whose END is SOONEST (it has the least slack; delaying it risks losing it). A MIN-HEAP of
 *   end days implements that: push events starting today, drop expired ones, pop the smallest end.
 *   Equivalent view (matching): sort events by END; give each the EARLIEST FREE day >= its start (a TreeSet of
 *   free days, or union-find "next free day").
 *
 * STEP 2: EDGE CASES
 *   - many events on one day (only one is attended) ; identical events
 *   - jump over idle days: when the heap is empty, move `day` to the next event's start (days up to 10^5,
 *     but start/end can be up to 10^5 anyway - a day-by-day loop is OK, jumping is faster)
 *   - expired events remain in the heap if you forget to pop `end < day`
 *   - sort events by START for the heap sweep
 */
public class S03_LC1353_MaximumNumberOfEventsThatCanBeAttended {

    // APPROACH 1: Exhaustive search - for each event pick a free day (or skip it). For tiny inputs only.
    // Time O(product of event lengths)   Space O(days)
    static int bruteForce(int[][] events) {
        int max = 0;
        for (int[] e : events) 
            max = Math.max(max, e[1]);
        return rec(events, 0, new boolean[max + 2]);
    }

    private static int rec(int[][] ev, int i, boolean[] used) {
        if (i == ev.length) return 0;
        int best = rec(ev, i + 1, used);                                   // skip this event
        for (int d = ev[i][0]; d <= ev[i][1]; d++) {
            if (used[d]) continue;
            used[d] = true;
            best = Math.max(best, 1 + rec(ev, i + 1, used));
            used[d] = false;
        }
        return best;
    }

    // APPROACH 2 (OPTIMAL, standard): Sweep days with a min-heap of end days (earliest-deadline-first).
    // Time O(n log n + D)   Space O(n)
    static int heapSweep(int[][] events) {
        int[][] ev = events.clone();
        Arrays.sort(ev, (a, b) -> a[0] - b[0]);
        PriorityQueue<Integer> ends = new PriorityQueue<>();
        int i = 0, day = 0, attended = 0, n = ev.length;
        while (i < n || !ends.isEmpty()) {
            if (ends.isEmpty()) day = ev[i][0];                            // skip idle days
            while (i < n && ev[i][0] <= day) ends.add(ev[i++][1]);         // events that have started
            while (!ends.isEmpty() && ends.peek() < day) ends.poll();      // drop expired events
            if (!ends.isEmpty()) { ends.poll(); attended++; }              // attend the one expiring soonest
            day++;
        }
        return attended;
    }

    // APPROACH 3: Sort by END, assign each event the earliest free day >= start (TreeSet of free days).
    // Time O(D log D + n log D)   Space O(D)
    static int earliestFreeDay(int[][] events) {
        int[][] ev = events.clone();
        Arrays.sort(ev, (a, b) -> a[1] != b[1] ? a[1] - b[1] : a[0] - b[0]);
        TreeSet<Integer> free = new TreeSet<>();
        int max = 0;
        for (int[] e : ev) max = Math.max(max, e[1]);
        for (int d = 1; d <= max; d++) free.add(d);
        int attended = 0;
        for (int[] e : ev) {
            Integer d = free.ceiling(e[0]);
            if (d != null && d <= e[1]) { free.remove(d); attended++; }
        }
        return attended;
    }

    /*
     * TIPS & TRICKS
     *  - "Each event flexible within [start, end], one per slot, maximise count" => EARLIEST-DEADLINE-FIRST with
     *    a min-heap of deadlines. Same family as 621 Task Scheduler, 630 Course Schedule III, 1834.
     *  - Equivalent bipartite matching (events <-> days) solved greedily by sorting events by END.
     *  - Heap sweep: push starts, pop expired, take the min end; jump `day` when the heap is empty.
     *  - Related: 252/253 Meeting Rooms, 435 Non-overlapping Intervals, 452, 1235, 2054, 630, 1751, 3439.
     */

    public static void main(String[] args) {
        int[][][] t = {{{1, 2}, {2, 3}, {3, 4}}, {{1, 2}, {2, 3}, {3, 4}, {1, 2}}, {{1, 4}, {4, 4}, {2, 2}, {3, 4}, {1, 1}}, {{1, 1}, {1, 1}, {1, 1}}, {{1, 10}}, {{1, 5}, {1, 5}, {1, 5}, {2, 3}, {2, 3}}};
        int[] e = {3, 4, 4, 1, 1, 5};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i]));
            ck("heapSweep", e[i], heapSweep(t[i]));
            ck("earliestFreeDay", e[i], earliestFreeDay(t[i]));
        }
        Random rnd = new Random(14);
        for (int it = 0; it < 500; it++) {
            int[][] ev = new int[1 + rnd.nextInt(6)][];
            for (int i = 0; i < ev.length; i++) { int s = 1 + rnd.nextInt(6); ev[i] = new int[] {s, s + rnd.nextInt(4)}; }
            int b = bruteForce(ev);
            ck("random heap", b, heapSweep(ev));
            ck("random free", b, earliestFreeDay(ev));
        }
        System.out.println("LC 1353: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
