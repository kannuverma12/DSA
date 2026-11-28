package com.kv.roadmaptracker.d12_greedy_bits_math;

// ROADMAP: Day 12 · Greedy, bits, math, matrix · Core 5 of 10

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * Q038 | LeetCode 621 - Task Scheduler   [Medium]
 * Topics: Array, Hash Table, Greedy, Sorting, Heap, Counting
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 621 - Task Scheduler)
 *   https://leetcode.com/problems/task-scheduler/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an array of CPU tasks, each labeled with a letter from A to Z, and a number n. Each CPU interval can be
 *   idle or allow the completion of one task. Tasks can be completed in any order, but there's a constraint: there has to
 *   be a gap of at least n intervals between two tasks with the same label.
 *
 *   Return the minimum number of CPU intervals required to complete all tasks.
 *
 *   Example 1:
 *
 *   Input: tasks = ["A","A","A","B","B","B"], n = 2
 *
 *   Output: 8
 *
 *   Explanation: A possible sequence is: A -> B -> idle -> A -> B -> idle -> A -> B.
 *
 *   After completing task A, you must wait two intervals before doing A again. The same applies to task B. In the 3^rd
 *   interval, neither A nor B can be done, so you idle. By the 4^th interval, you can do A again as 2 intervals have
 *   passed.
 *
 *   Example 2:
 *
 *   Input: tasks = ["A","C","A","B","D","B"], n = 1
 *
 *   Output: 6
 *
 *   Explanation: A possible sequence is: A -> B -> C -> D -> A -> B.
 *
 *   With a cooling interval of 1, you can repeat a task after just one other task.
 *
 *   Example 3:
 *
 *   Input: tasks = ["A","A","A", "B","B","B"], n = 3
 *
 *   Output: 10
 *
 *   Explanation: A possible sequence is: A -> B -> idle -> idle -> A -> B -> idle -> idle -> A -> B.
 *
 *   There are only two types of tasks, A and B, which need to be separated by 3 intervals. This leads to idling twice
 *   between repetitions of these tasks.
 *
 *   Constraints:
 *
 *   - 1 <= tasks.length <= 10^4
 *   - tasks[i] is an uppercase English letter.
 *   - 0 <= n <= 100
 *
 * PROBLEM
 *   tasks are letters; each takes one unit. Two SAME tasks must be at least n units apart (cooldown).
 *   CPU may idle. Return the minimum number of units to finish all tasks.
 *   ["A","A","A","B","B","B"], n=2 -> 8   (A B _ A B _ A B)
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   Greedy: always run the available task with the HIGHEST remaining count (heap simulation).
 *   Closed form from the greedy picture: the most frequent task (count M) forms M-1 full "frames"
 *   of length n+1 plus a last partial frame containing every task with count M (let K = how many):
 *        answer = max( tasks.length , (M - 1) * (n + 1) + K )
 *   (if there are enough different tasks to fill the gaps, no idle is needed -> tasks.length).
 *
 * STEP 2: EDGE CASES
 *   - n = 0 -> tasks.length
 *   - single task type: (M-1)*(n+1)+1
 *   - many task types that exceed the frame width (answer is just the count)
 *   - several tasks tied for max frequency (K > 1)
 */
public class C05_LC0621_TaskScheduler {

    // APPROACH 1: Simulate with a max-heap and a cooldown round of n+1 slots.
    // Time O(T log 26) ~ O(T)   Space O(26)
    //
    // INTUITION
    //   We want to run the tasks with the HIGHEST remaining count first, because they are the ones that force idle time later.
    //   So we keep the counts in a MAX HEAP (priority queue): poll() always gives the task with the most copies left.
    //   (Only the counts matter, not the letters, so the heap holds plain numbers. Ties: any of the tied tasks is fine.)
    //
    //   The schedule is built in CYCLES (rounds) of length n + 1.
    //   Why n + 1?  After running task A you must wait n more slots before A again, so A repeats every n + 1 slots:
    //        n = 2 :   A  idle  idle  A   ->   slots 1,2,3 are one cycle, and A comes back in slot 4 (the next cycle).
    //   Inside one cycle we run up to n + 1 DIFFERENT tasks, each once. Different tasks => no task repeats within the cycle,
    //   and the next time a task runs is the next cycle, so the gap rule is satisfied.
    //
    // WHAT HAPPENS IN ONE CYCLE   (the outer while loop; variable names are from the code below)
    //   1. Take up to n + 1 tasks out of the heap, one at a time, biggest count first.            -> the `for (slot...)` loop
    //      Each taken count is saved in a temporary array `used[]`, and k = how many we took.        (k = the code's "taskCount")
    //   2. "Run" each task once, i.e. reduce its count by 1. If copies are still left, put the smaller count back into the heap.
    //      The put-back is done AFTER the cycle ends, never in the middle: a task we just ran must not be picked again
    //      in the same cycle (that would break the cooldown). That is the only reason for the temporary array.   -> `--used[i] > 0`
    //   3. Add this cycle's time to `time`:
    //        - heap NOT empty  -> more cycles will follow, so this cycle takes the full n + 1 slots (k real tasks + the rest idle).
    //        - heap EMPTY      -> this was the last cycle; nothing comes after it, so no idle padding: add only k.
    //                                                                                             -> `time += pq.isEmpty() ? k : n + 1`
    //   Repeat until the heap is empty.
    //
    // EXAMPLE  tasks = A A A B B B, n = 2   -> cycle length 3,  counts: A=3, B=3   heap = [3, 3]
    //   cycle 1: take 3 and 3 (k = 2)   -> A, B run, counts become 2 and 2, put back: heap = [2, 2]
    //            heap not empty -> time += 3     (A B idle)                 time = 3
    //   cycle 2: take 2 and 2 (k = 2)   -> counts become 1 and 1, put back: heap = [1, 1]
    //            heap not empty -> time += 3     (A B idle)                 time = 6
    //   cycle 3: take 1 and 1 (k = 2)   -> counts become 0 and 0, nothing put back: heap is EMPTY
    //            last cycle -> time += k = 2     (A B)                      time = 8
    //   Final schedule: A B idle A B idle A B  -> 8
    //
    // COST: the heap never has more than 26 entries (one per letter), so each heap operation is O(log 26) = constant.
    // Every task copy is polled once, so the total is O(T) where T = tasks.length.
    static int heapSimulation(char[] tasks, int n) {
        int[] cnt = new int[26];
        for (char c : tasks) cnt[c - 'A']++;
        PriorityQueue<Integer> pq = new PriorityQueue<>(Collections.reverseOrder());
        for (int c : cnt) if (c > 0) pq.add(c);
        int time = 0;
        while (!pq.isEmpty()) {
            int[] used = new int[n + 1];
            int k = 0;
            for (int slot = 0; slot <= n && !pq.isEmpty(); slot++) used[k++] = pq.poll();
            for (int i = 0; i < k; i++) if (--used[i] > 0) pq.add(used[i]);
            time += pq.isEmpty() ? k : n + 1;           // last round needs no idle padding
        }
        return time;
    }

    // APPROACH 1b: The same max-heap simulation written the way the LeetCode editorial does it (same idea, same complexity).
    // Differences from approach 1: the cycle is counted DOWN with `cycle`, the already-decremented counts are kept in a List
    // (`store`) and pushed back after the cycle, and `taskCount` plays the role of `k` above.
    // Time O(T log 26) ~ O(T)   Space O(26)
    static int heapSimulationEditorial(char[] tasks, int n) {
        // Build frequency map
        int[] freq = new int[26];
        for (char ch : tasks) {
            freq[ch - 'A']++;
        }

        // Max heap to store frequencies
        PriorityQueue<Integer> pq = new PriorityQueue<>(Collections.reverseOrder());
        for (int i = 0; i < 26; i++) {
            if (freq[i] > 0) {
                pq.offer(freq[i]);
            }
        }

        int time = 0;
        // Process tasks until the heap is empty
        while (!pq.isEmpty()) {
            int cycle = n + 1;                            // slots in this cycle
            List<Integer> store = new ArrayList<>();      // counts to put back after the cycle
            int taskCount = 0;                            // real tasks run in this cycle
            // Execute tasks in each cycle
            while (cycle-- > 0 && !pq.isEmpty()) {
                int currentFreq = pq.poll();
                if (currentFreq > 1) {
                    store.add(currentFreq - 1);           // one copy done, still has copies left
                }
                taskCount++;
            }
            // Restore updated frequencies to the heap
            store.forEach(pq::offer);
            // Add time for the completed cycle: full n+1 if more cycles follow, otherwise only the real tasks
            time += (pq.isEmpty() ? taskCount : n + 1);
        }
        return time;
    }

    // APPROACH 2: Sort frequencies, fill idle slots greedily.
    // idle = (M-1)*n initially; every other task type fills min(count, M-1) of those slots.
    // Time O(26 log 26)   Space O(26)
    //
    // INTUITION
    //   First place the MOST frequent task so that its copies are n slots apart; that leaves empty (idle) slots between them.
    //   Then drop the other tasks into those empty slots. Whatever slots stay empty are real idle time.
    //   Answer = number of tasks + number of idle slots that could not be filled.
    //
    // STEPS (the variables are the ones in the code below)
    //   1. Count each letter into freq[26] and SORT it ascending, so freq[25] is the biggest count.
    //   2. maxFreq = freq[25] - 1.   It is the number of GAPS between the copies of the most frequent task
    //      (3 copies of A  ->  A _ _ A _ _ A  has 2 gaps; the "- 1" is gaps, not copies).
    //   3. idleSlots = maxFreq * n.  Each gap is n slots wide, so this many empty slots exist before we fill anything.
    //   4. Walk the OTHER tasks, from the second biggest (index 24) down, and stop at the first count of 0.
    //      The biggest (index 25) is skipped because its gaps are the ones we are filling; it was already used in step 2.
    //      A task with count c can put at most ONE copy into each gap (two in the same gap would be too close together),
    //      so it fills  min(maxFreq, c)  slots:   idleSlots -= Math.min(maxFreq, freq[i]).
    //   5. If idleSlots is still positive, those slots are really idle: answer = tasks.length + idleSlots.
    //      If it went to zero or below, every gap was filled and nothing idles: answer = tasks.length.
    //
    // EXAMPLE  A A A B B B, n = 2
    //   freq sorted = [0 ... 0, 3, 3]     maxFreq = 3 - 1 = 2      idleSlots = 2 * 2 = 4      (A _ _ A _ _ A)
    //   i = 24 (B, count 3): subtract min(2, 3) = 2  ->  idleSlots = 2      (A B _ A B _ A, and B's last copy goes at the end)
    //   i = 23: count 0 -> stop.
    //   idleSlots = 2 > 0 -> answer = 6 + 2 = 8.
    static int sortedIdle(char[] tasks, int n) {
        int[] cnt = new int[26];
        for (char c : tasks) cnt[c - 'A']++;
        Arrays.sort(cnt);
        int maxVal = cnt[25] - 1, idle = maxVal * n;
        for (int i = 24; i >= 0 && cnt[i] > 0; i--) idle -= Math.min(cnt[i], maxVal);
        return Math.max(0, idle) + tasks.length;
    }

    // APPROACH 2b: The same idea written the way the LeetCode editorial does it (same logic, same complexity).
    // The only difference from approach 2: the final line is `idleSlots > 0 ? idleSlots + tasks.length : tasks.length`
    // instead of Math.max(0, idleSlots) + tasks.length.
    // Time O(26 log 26)   Space O(26)
    static int sortedIdleEditorial(char[] tasks, int n) {
        // Create a frequency array to keep track of the count of each task
        int[] freq = new int[26];
        for (char task : tasks) {
            freq[task - 'A']++;
        }

        // Sort the frequency array in non-decreasing order
        Arrays.sort(freq);
        // Calculate the maximum frequency of any task (minus 1 = number of gaps between its copies)
        int maxFreq = freq[25] - 1;
        // Calculate the number of idle slots that will be required
        int idleSlots = maxFreq * n;

        // Iterate over the frequency array from the second highest frequency to the lowest frequency
        for (int i = 24; i >= 0 && freq[i] > 0; i--) {
            // Subtract the minimum of the maximum frequency and the current frequency from the idle slots
            idleSlots -= Math.min(maxFreq, freq[i]);
        }

        // If there are any idle slots left, add them to the total number of tasks
        return idleSlots > 0 ? idleSlots + tasks.length : tasks.length;
    }

    // APPROACH 3 (OPTIMAL): Closed-form formula.
    // Time O(T)   Space O(26)
    //
    // WHAT THIS DOES  - the same picture as approach 2, collapsed into one expression:
    //        answer = max( tasks.length ,  (max - 1) * (n + 1) + countMax )
    //   Let max = highest frequency (task A), and countMax = how many types share that frequency.
    //   Lay A out in frames of width n+1:      [A . . ] [A . . ] ... [A]      -> (max - 1) full frames, then a last partial row.
    //   The last row holds one copy of EVERY type that has the max frequency (they all need a final slot), so it is countMax wide.
    //        length of this layout = (max - 1) * (n + 1) + countMax
    //   That is the answer when the layout has idle slots. If there are so many other tasks that the gaps are all filled (nothing
    //   idles), the CPU just runs one task per slot, so the answer is simply tasks.length. The bigger of the two is correct:
    //   the layout length is a hard lower bound, and tasks.length is a hard lower bound too.
    //
    // LINE BY LINE
    //   max = Math.max(max, ++cnt[...])  count each letter and track the highest count in the same loop.
    //   countMax loop                    how many letters reached that highest count.
    //
    // EXAMPLES
    //   A A A B B B, n = 2:  max = 3, countMax = 2 -> (3-1)*3 + 2 = 8 ; tasks.length = 6      -> 8
    //   A A A B B B, n = 3:  (3-1)*4 + 2 = 10                                                  -> 10
    //   A C A B D B, n = 1:  max = 2, countMax = 2 (A and B) -> (2-1)*2 + 2 = 4 ; tasks.length = 6 -> 6  (no idle needed)
    //   n = 0:               (max-1)*1 + countMax <= tasks.length                              -> tasks.length
    static int formula(char[] tasks, int n) {
        int[] cnt = new int[26];
        int max = 0;
        for (char c : tasks) max = Math.max(max, ++cnt[c - 'A']);
        int countMax = 0;
        for (int c : cnt) if (c == max) countMax++;
        return Math.max(tasks.length, (max - 1) * (n + 1) + countMax);
    }

    /*
     * TIPS & TRICKS
     *  - Picture it as `max-1` rows of width n+1 and a final row of width K. Fill other tasks into
     *    the gaps; leftover gaps = idle.
     *  - Cooldown / rearrangement problems: greedy with a MAX-HEAP of counts (+ a waiting queue).
     *  - Related: 767 Reorganize String, 1405 Longest Happy String, 358 Rearrange String k Distance
     *    Apart, 984, 1054 Distant Barcodes, 358.
     */

    public static void main(String[] args) {
        String[] t = {"AAABBB", "AAABBB", "AAAAAABCDEFG", "A", "AABB", "ABCDEF", "AAAB", "AAABBBCCCDDEEF"};
        int[] n = {2, 0, 2, 5, 1, 2, 2, 2};
        int[] e = {8, 6, 16, 1, 4, 6, 7, 14};
        for (int i = 0; i < t.length; i++) {
            ck("heap", e[i], heapSimulation(t[i].toCharArray(), n[i]));
            ck("heapEditorial", e[i], heapSimulationEditorial(t[i].toCharArray(), n[i]));
            ck("sortedIdle", e[i], sortedIdle(t[i].toCharArray(), n[i]));
            ck("sortedIdleEditorial", e[i], sortedIdleEditorial(t[i].toCharArray(), n[i]));
            ck("formula", e[i], formula(t[i].toCharArray(), n[i]));
        }
        System.out.println("LC 621: all approaches passed");
    }

    private static void ck(String nm, int e, int g) { if (e != g) throw new AssertionError(nm + " expected " + e + " got " + g); }
}
