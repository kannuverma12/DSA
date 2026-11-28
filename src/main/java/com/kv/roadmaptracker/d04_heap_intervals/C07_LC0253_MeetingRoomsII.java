package com.kv.roadmaptracker.d04_heap_intervals;

// ROADMAP: Day 4 · Heap, intervals, linked-list basics · Core 7 of 9

import java.util.Arrays;
import java.util.PriorityQueue;
import java.util.TreeMap;

/**
 * =====================================================================================
 * Q026 | LeetCode 253 - Meeting Rooms II   [Medium]   (premium problem)
 * Topics: Array, Two Pointers, Greedy, Sorting, Heap, Sweep Line
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 253 - Meeting Rooms II)
 *   https://leetcode.com/problems/meeting-rooms-ii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   (LeetCode Premium - the statement is not publicly viewable; see the PROBLEM summary below.)
 *
 * PROBLEM
 *   Given meeting intervals [start, end), return the minimum number of rooms required.
 *   [[0,30],[5,10],[15,20]] -> 2        [[7,10],[2,4]] -> 1
 *   A meeting ending at t does NOT conflict with one starting at t.
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   "Minimum resources for overlapping intervals" = MAXIMUM CONCURRENT OVERLAP.
 *   Three equivalent engines:
 *     (a) MIN-HEAP of end times: sort by start; reuse the room that frees up earliest
 *     (b) SWEEP LINE: sort starts and ends separately, two pointers
 *     (c) EVENTS: +1 at start, -1 at end, running sum, take the peak
 *
 * STEP 2: EDGE CASES
 *   - empty -> 0 ; single meeting -> 1
 *   - back-to-back meetings share a room (end == start)
 *   - identical meetings all overlap ; one meeting covering many
 *   - tie order at the same time: process END before START
 */
public class C07_LC0253_MeetingRoomsII {

    // APPROACH 1: Brute force - for each meeting's start, count meetings active at that instant.
    // Time O(n^2)   Space O(1)
    static int bruteForce(int[][] m) {
        int best = 0;
        for (int[] a : m) {
            int c = 0;
            for (int[] b : m) 
                if (b[0] <= a[0] && a[0] < b[1]) 
                    c++;
            best = Math.max(best, c);
        }
        return best;
    }

    // APPROACH 2: Sort by start + min-heap of end times (each heap element = a busy room).
    // Time O(n log n)   Space O(n)
    static int minHeap(int[][] m) {
        int[][] s = m.clone();
        Arrays.sort(s, (x, y) -> x[0] - y[0]);
        PriorityQueue<Integer> ends = new PriorityQueue<>();
        for (int[] iv : s) {
            if (!ends.isEmpty() && ends.peek() <= iv[0]) ends.poll();   // reuse the freed room
            ends.add(iv[1]);
        }
        return ends.size();
    }

    // APPROACH 3 (OPTIMAL, no heap): sort starts[] and ends[] independently, two pointers.
    // We only care HOW MANY are open, not WHICH ends belong to which start.
    // Time O(n log n)   Space O(n)
    static int twoPointers(int[][] m) {
        int n = m.length;
        int[] st = new int[n], en = new int[n];
        for (int i = 0; i < n; i++) { st[i] = m[i][0]; en[i] = m[i][1]; }
        Arrays.sort(st);
        Arrays.sort(en);
        int rooms = 0, e = 0;
        for (int i = 0; i < n; i++) {
            if (st[i] >= en[e]) e++;      // a meeting finished: its room is reused
            else rooms++;                 // otherwise need one more room
        }
        return rooms;
    }

    // APPROACH 4: Difference events in a TreeMap (works for huge coordinates, easy to extend).
    // Time O(n log n)   Space O(n)
    static int events(int[][] m) {
        TreeMap<Integer, Integer> delta = new TreeMap<>();
        for (int[] iv : m) {
            delta.merge(iv[0], 1, Integer::sum);
            delta.merge(iv[1], -1, Integer::sum);
        }
        int cur = 0, best = 0;
        for (int d : delta.values()) { cur += d; best = Math.max(best, cur); }
        return best;
    }

    /*
     * TIPS & TRICKS
     *  - "Min rooms / platforms / CPUs / servers" => max overlap. Think: sweep line.
     *  - Heap version generalises when you must know WHICH room (2402 Meeting Rooms III).
     *  - Sorting starts and ends separately is a neat O(1)-extra trick - only counts matter.
     *  - Related: 252 Meeting Rooms, 56, 435, 1094 Car Pooling, 731 My Calendar II,
     *    759 Employee Free Time, 1353 Max Events You Can Attend, 1851.
     */

    public static void main(String[] args) {
        int[][][] t = {{{0, 30}, {5, 10}, {15, 20}}, {{7, 10}, {2, 4}}, {{1, 5}, {5, 10}}, {{1, 10}, {2, 9}, {3, 8}, {4, 7}}, {{1, 2}}, {},
            {{9, 10}, {4, 9}, {4, 17}}, {{1, 5}, {8, 9}, {8, 9}}};
        int[] e = {2, 1, 1, 4, 1, 0, 2, 2};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i]));
            ck("minHeap", e[i], minHeap(t[i]));
            ck("twoPointers", e[i], twoPointers(t[i]));
            ck("events", e[i], events(t[i]));
        }
        System.out.println("LC 253: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
