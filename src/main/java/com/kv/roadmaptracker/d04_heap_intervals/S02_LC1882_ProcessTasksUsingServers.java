package com.kv.roadmaptracker.d04_heap_intervals;

// ROADMAP: Day 4 · Heap, intervals, linked-list basics · Stretch 2 of 4

import java.util.Arrays;
import java.util.PriorityQueue;
import java.util.Random;

/**
 * =====================================================================================
 * Q137 | LeetCode 1882 - Process Tasks Using Servers   [Medium]
 * Topics: Array, Heap (Priority Queue), Simulation
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1882 - Process Tasks Using Servers)
 *   https://leetcode.com/problems/process-tasks-using-servers/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given two 0-indexed integer arrays servers and tasks of lengths n​​​​​​ and m​​​​​​ respectively. servers[i]
 *   is the weight of the i^​​​​​​th​​​​ server, and tasks[j] is the time needed to process the j^​​​​​​th​​​​ task in
 *   seconds.
 *
 *   Tasks are assigned to the servers using a task queue. Initially, all servers are free, and the queue is empty.
 *
 *   At second j, the j^th task is inserted into the queue (starting with the 0^th task being inserted at second 0). As
 *   long as there are free servers and the queue is not empty, the task in the front of the queue will be assigned to a
 *   free server with the smallest weight, and in case of a tie, it is assigned to a free server with the smallest index.
 *
 *   If there are no free servers and the queue is not empty, we wait until a server becomes free and immediately assign
 *   the next task. If multiple servers become free at the same time, then multiple tasks from the queue will be assigned
 *   in order of insertion following the weight and index priorities above.
 *
 *   A server that is assigned task j at second t will be free again at second t + tasks[j].
 *
 *   Build an array ans​​​​ of length m, where ans[j] is the index of the server the j^​​​​​​th task will be assigned to.
 *
 *   Return the array ans​​​​.
 *
 *   Example 1:
 *
 *   Input: servers = [3,3,2], tasks = [1,2,3,2,1,2]
 *   Output: [2,2,0,2,1,2]
 *   Explanation: Events in chronological order go as follows:
 *   - At second 0, task 0 is added and processed using server 2 until second 1.
 *   - At second 1, server 2 becomes free. Task 1 is added and processed using server 2 until second 3.
 *   - At second 2, task 2 is added and processed using server 0 until second 5.
 *   - At second 3, server 2 becomes free. Task 3 is added and processed using server 2 until second 5.
 *   - At second 4, task 4 is added and processed using server 1 until second 5.
 *   - At second 5, all servers become free. Task 5 is added and processed using server 2 until second 7.
 *
 *   Example 2:
 *
 *   Input: servers = [5,1,4,3,2], tasks = [2,1,2,4,5,2,1]
 *   Output: [1,4,1,4,1,3,2]
 *   Explanation: Events in chronological order go as follows:
 *   - At second 0, task 0 is added and processed using server 1 until second 2.
 *   - At second 1, task 1 is added and processed using server 4 until second 2.
 *   - At second 2, servers 1 and 4 become free. Task 2 is added and processed using server 1 until second 4.
 *   - At second 3, task 3 is added and processed using server 4 until second 7.
 *   - At second 4, server 1 becomes free. Task 4 is added and processed using server 1 until second 9.
 *   - At second 5, task 5 is added and processed using server 3 until second 7.
 *   - At second 6, task 6 is added and processed using server 2 until second 7.
 *
 *   Constraints:
 *
 *   - servers.length == n
 *   - tasks.length == m
 *   - 1 <= n, m <= 2 * 10^5
 *   - 1 <= servers[i], tasks[j] <= 2 * 10^5
 *
 * PROBLEM
 *   servers[i] = weight of server i. tasks[j] = processing time of task j; task j ARRIVES at second j and
 *   must be assigned in order. Rules: assign to a FREE server with the smallest weight (ties: smallest index).
 *   If none is free, wait until one frees up and then take the free server with the smallest weight (ties:
 *   index); queued tasks keep arrival order. Return ans[j] = server used by task j.
 *   servers=[3,3,2], tasks=[1,2,3,2,1,2] -> [2,2,0,2,1,2]
 *
 * STEP 1: RECOGNISE THE PATTERN  -- event simulation with TWO HEAPS (same shape as Q044 Meeting Rooms III)
 *     free = min-heap of {weight, index}                 (who can take the next task)
 *     busy = min-heap of {finishTime, weight, index}     (who frees up next)
 *   For task j at time t = max(j, (earliest freeing time if nobody is free)):
 *     1. move every busy server with finishTime <= t into `free`
 *     2. if `free` is empty: jump time to busy.peek().finishTime and move them
 *     3. pop the best free server, push it to `busy` with finishTime = t + tasks[j]
 *
 * STEP 2: EDGE CASES
 *   - more tasks than servers (waiting queue) ; one server ; equal weights (index tie-break)
 *   - the clock never moves backwards: t = max(t, j) ; jump to the earliest finish when all busy
 *   - long times (up to 2*10^5 tasks * 2*10^5 time) -> long
 */
public class S02_LC1882_ProcessTasksUsingServers {

    // APPROACH 1: Brute force - keep freeAt[] per server and scan all servers for each task.
    // Time O(m * n)   Space O(n)
    static int[] bruteForce(int[] servers, int[] tasks) {
        int n = servers.length, m = tasks.length;
        long[] freeAt = new long[n];
        int[] ans = new int[m];
        long time = 0;
        for (int j = 0; j < m; j++) {
            time = Math.max(time, j);
            int pick = -1;
            for (int s = 0; s < n; s++)
                if (freeAt[s] <= time && (pick == -1 || servers[s] < servers[pick])) pick = s;
            if (pick == -1) {                                              // everyone busy: wait for the earliest finisher
                long earliest = Long.MAX_VALUE;
                for (int s = 0; s < n; s++) earliest = Math.min(earliest, freeAt[s]);
                time = earliest;
                for (int s = 0; s < n; s++)
                    if (freeAt[s] <= time && (pick == -1 || servers[s] < servers[pick])) pick = s;
            }
            ans[j] = pick;
            freeAt[pick] = time + tasks[j];
        }
        return ans;
    }

    // APPROACH 2 (OPTIMAL): Free heap + busy heap.
    // Time O((n + m) log n)   Space O(n)
    static int[] twoHeaps(int[] servers, int[] tasks) {
        int n = servers.length, m = tasks.length;
        PriorityQueue<int[]> free = new PriorityQueue<>((a, b) -> a[0] != b[0] ? a[0] - b[0] : a[1] - b[1]);          // {weight, index}
        PriorityQueue<long[]> busy = new PriorityQueue<>((a, b) -> a[0] != b[0] ? Long.compare(a[0], b[0])
            : a[1] != b[1] ? Long.compare(a[1], b[1]) : Long.compare(a[2], b[2]));                                    // {finish, weight, index}
        for (int i = 0; i < n; i++) free.add(new int[] {servers[i], i});
        int[] ans = new int[m];
        long time = 0;
        for (int j = 0; j < m; j++) {
            time = Math.max(time, j);
            if (free.isEmpty()) time = Math.max(time, busy.peek()[0]);                                                // wait for the first finisher
            while (!busy.isEmpty() && busy.peek()[0] <= time) { long[] b = busy.poll(); free.add(new int[] {(int) b[1], (int) b[2]}); }
            int[] s = free.poll();
            ans[j] = s[1];
            busy.add(new long[] {time + tasks[j], s[0], s[1]});
        }
        return ans;
    }

    /*
     * TIPS & TRICKS
     *  - "Assign jobs to the best available machine, jobs may have to wait" => two heaps: AVAILABLE ordered by the
     *    selection rule, BUSY ordered by release time. Release (busy -> free) before every assignment.
     *  - When nothing is available, FAST-FORWARD the clock to the next release instead of ticking second by second.
     *  - Put every tie-break into the comparator ({weight, index}); do not hand-roll it later.
     *  - Related: 2402 Meeting Rooms III, 1834 Single-Threaded CPU, 253, 630, 1353, 2589, 1801 (this list).
     */

    public static void main(String[] args) {
        int[][] servers = {{3, 3, 2}, {5, 1, 4, 3, 2}, {1}, {2, 2}, {10, 20, 30}};
        int[][] tasks = {{1, 2, 3, 2, 1, 2}, {2, 1, 2, 4, 5, 2, 1}, {5, 5, 5}, {3, 3, 3, 3}, {1}};
        int[][] e = {{2, 2, 0, 2, 1, 2}, {1, 4, 1, 4, 1, 3, 2}, {0, 0, 0}, null, {0}};
        for (int i = 0; i < servers.length; i++) {
            int[] b = bruteForce(servers[i], tasks[i]);
            ck("twoHeaps", b, twoHeaps(servers[i], tasks[i]));
            if (e[i] != null) ck("known", e[i], b);
        }
        Random rnd = new Random(21);
        for (int it = 0; it < 2000; it++) {
            int[] sv = new int[1 + rnd.nextInt(6)], tk = new int[1 + rnd.nextInt(15)];
            for (int i = 0; i < sv.length; i++) sv[i] = 1 + rnd.nextInt(5);
            for (int i = 0; i < tk.length; i++) tk[i] = 1 + rnd.nextInt(8);
            ck("random", bruteForce(sv, tk), twoHeaps(sv, tk));
        }
        System.out.println("LC 1882: all approaches passed");
    }

    private static void ck(String n, int[] e, int[] g) { if (!Arrays.equals(e, g)) throw new AssertionError(n + " expected " + Arrays.toString(e) + " got " + Arrays.toString(g)); }
}
