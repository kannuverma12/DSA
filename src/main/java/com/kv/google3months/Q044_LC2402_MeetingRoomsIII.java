package com.kv.google3months;

import java.util.Arrays;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * Q044 | LeetCode 2402 - Meeting Rooms III   [Hard]
 * Topics: Array, Hash Table, Sorting, Heap, Simulation
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 2402 - Meeting Rooms III)
 *   https://leetcode.com/problems/meeting-rooms-iii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an integer n. There are n rooms numbered from 0 to n - 1.
 *
 *   You are given a 2D integer array meetings where meetings[i] = [start_i, end_i] means that a meeting will be held
 *   during the half-closed time interval [start_i, end_i). All the values of start_i are unique.
 *
 *   Meetings are allocated to rooms in the following manner:
 *
 *   - Each meeting will take place in the unused room with the lowest number.
 *   - If there are no available rooms, the meeting will be delayed until a room becomes free. The delayed meeting should
 *     have the same duration as the original meeting.
 *
 *   - When a room becomes unused, meetings that have an earlier original start time should be given the room.
 *
 *   Return the number of the room that held the most meetings. If there are multiple rooms, return the room with the
 *   lowest number.
 *
 *   A half-closed interval [a, b) is the interval between a and b including a and not including b.
 *
 *   Example 1:
 *
 *   Input: n = 2, meetings = [[0,10],[1,5],[2,7],[3,4]]
 *   Output: 0
 *   Explanation:
 *   - At time 0, both rooms are not being used. The first meeting starts in room 0.
 *   - At time 1, only room 1 is not being used. The second meeting starts in room 1.
 *   - At time 2, both rooms are being used. The third meeting is delayed.
 *   - At time 3, both rooms are being used. The fourth meeting is delayed.
 *   - At time 5, the meeting in room 1 finishes. The third meeting starts in room 1 for the time period [5,10).
 *   - At time 10, the meetings in both rooms finish. The fourth meeting starts in room 0 for the time period [10,11).
 *   Both rooms 0 and 1 held 2 meetings, so we return 0.
 *
 *   Example 2:
 *
 *   Input: n = 3, meetings = [[1,20],[2,10],[3,5],[4,9],[6,8]]
 *   Output: 1
 *   Explanation:
 *   - At time 1, all three rooms are not being used. The first meeting starts in room 0.
 *   - At time 2, rooms 1 and 2 are not being used. The second meeting starts in room 1.
 *   - At time 3, only room 2 is not being used. The third meeting starts in room 2.
 *   - At time 4, all three rooms are being used. The fourth meeting is delayed.
 *   - At time 5, the meeting in room 2 finishes. The fourth meeting starts in room 2 for the time period [5,10).
 *   - At time 6, all three rooms are being used. The fifth meeting is delayed.
 *   - At time 10, the meetings in rooms 1 and 2 finish. The fifth meeting starts in room 1 for the time period [10,12).
 *   Room 0 held 1 meeting while rooms 1 and 2 each held 2 meetings, so we return 1.
 *
 *   Constraints:
 *
 *   - 1 <= n <= 100
 *   - 1 <= meetings.length <= 10^5
 *   - meetings[i].length == 2
 *   - 0 <= start_i < end_i <= 5 * 10^5
 *   - All the values of start_i are unique.
 *
 * PROBLEM
 *   n rooms (0..n-1), meetings[i] = [start, end) with all starts distinct. Process meetings in order
 *   of start time. A meeting takes the LOWEST-numbered free room. If none is free it WAITS for the
 *   earliest-freeing room (ties: lowest room number) and keeps its DURATION (shifts later).
 *   Return the room that hosted the most meetings (ties: smallest number).
 *   n=2, [[0,10],[1,5],[2,7],[3,4]] -> 0
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   Event simulation with TWO heaps:
 *     free   = min-heap of room ids that are idle (to pick the lowest id)
 *     busy   = min-heap of {endTime, roomId} (to find the earliest finishing room, ties by id)
 *   For each meeting (sorted by start):
 *     1. release every busy room whose end <= start into `free`
 *     2. free room exists -> take the lowest id, end = start + duration
 *     3. otherwise pop the earliest-finishing room: end = thatEnd + duration (meeting delayed)
 *   Counts per room decide the answer. Use long for times (delays accumulate).
 *
 * STEP 2: EDGE CASES
 *   - sort meetings by start first (input is unsorted)
 *   - delayed meeting keeps its original DURATION, not its original end
 *   - tie breaking on equal end times -> smaller room id (heap comparator must include id)
 *   - times can exceed int due to cascading delays -> long
 */
public class Q044_LC2402_MeetingRoomsIII {

    // APPROACH 1: Array simulation - for each meeting scan all rooms.
    // Time O(m * n + m log m)   Space O(n)
    static int arraySimulation(int n, int[][] meetings) {
        int[][] ms = meetings.clone();
        Arrays.sort(ms, (a, b) -> a[0] - b[0]);
        long[] freeAt = new long[n];
        int[] count = new int[n];
        for (int[] m : ms) {
            long start = m[0], dur = m[1] - m[0];
            int room = -1;
            for (int r = 0; r < n; r++) if (freeAt[r] <= start) { room = r; break; }     // lowest free room
            if (room == -1) {                                                              // all busy: earliest to free
                room = 0;
                for (int r = 1; r < n; r++) if (freeAt[r] < freeAt[room]) room = r;
                freeAt[room] += dur;
            } else freeAt[room] = start + dur;
            count[room]++;
        }
        return argMax(count);
    }

    // APPROACH 2 (OPTIMAL): Two heaps (free rooms + busy rooms).
    // Time O(m log m + m log n)   Space O(n)
    static int twoHeaps(int n, int[][] meetings) {
        int[][] ms = meetings.clone();
        Arrays.sort(ms, (a, b) -> a[0] - b[0]);
        PriorityQueue<Integer> free = new PriorityQueue<>();
        PriorityQueue<long[]> busy = new PriorityQueue<>((a, b) -> a[0] != b[0] ? Long.compare(a[0], b[0]) : Long.compare(a[1], b[1]));
        for (int r = 0; r < n; r++) free.add(r);
        int[] count = new int[n];
        for (int[] m : ms) {
            long start = m[0], dur = m[1] - m[0];
            while (!busy.isEmpty() && busy.peek()[0] <= start) free.add((int) busy.poll()[1]);
            int room;
            long end;
            if (!free.isEmpty()) { room = free.poll(); end = start + dur; }
            else { long[] t = busy.poll(); room = (int) t[1]; end = t[0] + dur; }
            busy.add(new long[] {end, room});
            count[room]++;
        }
        return argMax(count);
    }

    private static int argMax(int[] count) {
        int best = 0;
        for (int i = 1; i < count.length; i++) if (count[i] > count[best]) best = i;
        return best;
    }

    /*
     * TIPS & TRICKS
     *  - "Assign events to resources with priority rules" => one heap per state (free / busy).
     *  - Tie-breaks belong INSIDE the comparator ({time, id}) - cheaper than special-casing later.
     *  - Delayed task = new end is (resource end) + duration, not (original end) + delay.
     *  - Related: 253 Meeting Rooms II, 1882 Process Tasks Using Servers (almost identical),
     *    1834 Single-Threaded CPU, 2402, 1353, 1094, 759 Employee Free Time, 1851.
     */

    public static void main(String[] args) {
        int[] n = {2, 3, 1, 4, 2};
        int[][][] m = {
            {{0, 10}, {1, 5}, {2, 7}, {3, 4}}, {{1, 20}, {2, 10}, {3, 5}, {4, 9}, {6, 8}}, {{1, 5}, {2, 3}},
            {{18, 19}, {3, 12}, {17, 19}, {2, 13}, {7, 10}}, {{0, 3}, {1, 4}, {2, 5}, {3, 6}}
        };
        for (int i = 0; i < n.length; i++) {
            int a = arraySimulation(n[i], m[i]), b = twoHeaps(n[i], m[i]);
            if (a != b) throw new AssertionError("mismatch case " + i + ": " + a + " vs " + b);
        }
        ck(0, twoHeaps(2, m[0]));
        ck(1, twoHeaps(3, m[1]));
        ck(0, twoHeaps(1, m[2]));
        ck(0, twoHeaps(4, m[3]));
        System.out.println("LC 2402: all approaches passed");
    }

    private static void ck(int e, int g) { if (e != g) throw new AssertionError("expected " + e + " got " + g); }
}
