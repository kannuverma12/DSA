package com.kv.roadmaptracker.d04_heap_intervals;

// ROADMAP: Day 4 · Heap, intervals, linked-list basics · Core 8 of 9

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * Q062 | LeetCode 23 - Merge k Sorted Lists   [Hard]
 * Topics: Linked List, Divide and Conquer, Heap, Merge Sort
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 23 - Merge k Sorted Lists)
 *   https://leetcode.com/problems/merge-k-sorted-lists/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an array of k linked-lists lists, each linked-list is sorted in ascending order.
 *
 *   Merge all the linked-lists into one sorted linked-list and return it.
 *
 *   Example 1:
 *
 *   Input: lists = [[1,4,5],[1,3,4],[2,6]]
 *   Output: [1,1,2,3,4,4,5,6]
 *   Explanation: The linked-lists are:
 *   [
 *     1->4->5,
 *     1->3->4,
 *     2->6
 *   ]
 *   merging them into one sorted linked list:
 *   1->1->2->3->4->4->5->6
 *
 *   Example 2:
 *
 *   Input: lists = []
 *   Output: []
 *
 *   Example 3:
 *
 *   Input: lists = [[]]
 *   Output: []
 *
 *   Constraints:
 *
 *   - k == lists.length
 *   - 0 <= k <= 10^4
 *   - 0 <= lists[i].length <= 500
 *   - -10^4 <= lists[i][j] <= 10^4
 *   - lists[i] is sorted in ascending order.
 *   - The sum of lists[i].length will not exceed 10^4.
 *
 * PROBLEM
 *   Merge k sorted linked lists into one sorted list. Total node count N across all lists.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "K-WAY MERGE"
 *   Two real strategies to beat the naive ones:
 *     (a) MIN-HEAP of the current head of every list: pop the smallest, push its successor. O(N log k)
 *     (b) DIVIDE AND CONQUER: merge lists in pairs (like merge sort rounds). O(N log k)
 *   The simple ones: dump into an array and sort O(N log N); merge one by one O(k * N).
 *
 * STEP 2: EDGE CASES
 *   - k = 0 ; lists with null heads ; all lists empty ; single list
 *   - duplicate values across lists (stability not required)
 *   - use a dummy head for building the output
 *   - heap comparator on node values (not on the nodes themselves)
 */
public class C08_LC0023_MergeKSortedLists {

    static class ListNode {
        int val;
        ListNode next;
        ListNode(int v) { val = v; }
    }

    // APPROACH 1: Collect every value, sort, rebuild.
    // Time O(N log N)   Space O(N)
    static ListNode collectAndSort(ListNode[] lists) {
        List<Integer> vals = new ArrayList<>();
        for (ListNode h : lists) for (ListNode c = h; c != null; c = c.next) vals.add(c.val);
        Collections.sort(vals);
        ListNode dummy = new ListNode(0), t = dummy;
        for (int v : vals) { t.next = new ListNode(v); t = t.next; }
        return dummy.next;
    }

    // APPROACH 2: Merge sequentially into an accumulator list.
    // Time O(k * N) worst (the accumulator keeps growing)   Space O(1)
    static ListNode sequentialMerge(ListNode[] lists) {
        ListNode acc = null;
        for (ListNode l : lists) acc = merge2(acc, l);
        return acc;
    }

    static ListNode merge2(ListNode a, ListNode b) {
        ListNode dummy = new ListNode(0), t = dummy;
        while (a != null && b != null) {
            if (a.val <= b.val) { t.next = a; a = a.next; } else { t.next = b; b = b.next; }
            t = t.next;
        }
        t.next = a != null ? a : b;
        return dummy.next;
    }

    // APPROACH 3 (OPTIMAL): Min-heap holding one node per list.
    // Time O(N log k)   Space O(k)
    static ListNode minHeap(ListNode[] lists) {
        PriorityQueue<ListNode> pq = new PriorityQueue<>((x, y) -> Integer.compare(x.val, y.val));
        for (ListNode h : lists) if (h != null) pq.add(h);
        ListNode dummy = new ListNode(0), t = dummy;
        while (!pq.isEmpty()) {
            ListNode n = pq.poll();
            t.next = n;
            t = n;
            if (n.next != null) pq.add(n.next);
        }
        return dummy.next;
    }

    // APPROACH 4 (OPTIMAL): Divide and conquer - pairwise merge in rounds (bottom-up).
    // Time O(N log k)   Space O(1) extra (iterative)
    static ListNode divideAndConquer(ListNode[] lists) {
        if (lists.length == 0) return null;
        ListNode[] cur = lists.clone();
        for (int step = 1; step < cur.length; step *= 2)
            for (int i = 0; i + step < cur.length; i += 2 * step) cur[i] = merge2(cur[i], cur[i + step]);
        return cur[0];
    }

    /*
     * TIPS & TRICKS
     *  - "Merge k sorted <anything>" => heap of size k (pop min, push successor). Same template: 378 Kth
     *    Smallest in Sorted Matrix, 373 K Smallest Pairs, 264 Ugly Number II, 632 Smallest Range.
     *  - Divide and conquer cuts the number of passes from k to log k; merge2 is the reusable core (21).
     *  - Remember merging destroys the input lists (relinking), so tests must rebuild them.
     *  - Related: 21 Merge Two Sorted Lists, 148 Sort List (merge sort), 88, 4, 912 Sort an Array.
     */

    static ListNode build(int... v) { ListNode d = new ListNode(0), c = d; for (int x : v) { c.next = new ListNode(x); c = c.next; } return d.next; }

    static ListNode[] buildAll(int[][] in) { ListNode[] r = new ListNode[in.length]; for (int i = 0; i < in.length; i++) r[i] = build(in[i]); return r; }

    static String str(ListNode n) { StringBuilder sb = new StringBuilder(); for (; n != null; n = n.next) sb.append(n.val).append(n.next != null ? "," : ""); return sb.toString(); }

    public static void main(String[] args) {
        int[][][] in = {{{1, 4, 5}, {1, 3, 4}, {2, 6}}, {}, {{}}, {{}, {}, {}}, {{1}, {0}}, {{5}}, {{1, 2, 3}, {}, {4, 5}, {0}, {-1, 7}}};
        String[] e = {"1,1,2,3,4,4,5,6", "", "", "", "0,1", "5", "-1,0,1,2,3,4,5,7"};
        for (int i = 0; i < in.length; i++) {
            ck("collectAndSort", e[i], str(collectAndSort(buildAll(in[i]))));
            ck("sequentialMerge", e[i], str(sequentialMerge(buildAll(in[i]))));
            ck("minHeap", e[i], str(minHeap(buildAll(in[i]))));
            ck("divideAndConquer", e[i], str(divideAndConquer(buildAll(in[i]))));
        }
        System.out.println("LC 23: all approaches passed");
    }

    private static void ck(String n, String e, String g) { if (!e.equals(g)) throw new AssertionError(n + " expected \"" + e + "\" got \"" + g + "\""); }
}
