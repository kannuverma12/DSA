package com.kv.roadmaptracker.d04_heap_intervals;

// ROADMAP: Day 4 · Heap, intervals, linked-list basics · Core 2 of 9

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * =====================================================================================
 * LeetCode 21 - Merge Two Sorted Lists   [Easy]
 * Topics: Linked List, Recursion
 * =====================================================================================
 *
 * STATEMENT  (paraphrased - official text: https://leetcode.com/problems/merge-two-sorted-lists/)
 *   Given the heads of two sorted linked lists, splice their nodes together into one sorted
 *   list and return its head.
 *     [1,2,4] + [1,3,4] -> [1,1,2,3,4,4]      [] + [] -> []      [] + [0] -> [0]
 *   Constraints: each list has 0..50 nodes, values in [-100, 100], both sorted ascending.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "merge step of merge sort" + DUMMY HEAD
 *   Two sorted streams: always take the smaller front. A dummy head removes the special case of
 *   "which node becomes the head", and a tail pointer appends in O(1).
 *
 * EDGE CASES
 *   - one or both lists empty
 *   - equal values (take either; using <= keeps the merge stable)
 *   - when one list runs out, attach the rest of the other in one step (no loop needed)
 *
 * TIPS
 *   - This is the building block of LC 23 (merge k lists) and of merge sort on lists (LC 148).
 *   - Recursive version is elegant but uses O(n + m) stack; prefer iterative for long lists.
 */
public class C02_LC0021_MergeTwoSortedLists {

    static class ListNode {
        int val; ListNode next;
        ListNode(int v) { val = v; }
    }

    /** Approach 1 - copy to array, sort, rebuild. Time O((n+m) log(n+m)), Space O(n+m). */
    static ListNode viaSort(ListNode a, ListNode b) {
        List<Integer> v = new ArrayList<>();
        for (ListNode p = a; p != null; p = p.next) 
            v.add(p.val);
        for (ListNode p = b; p != null; p = p.next) 
            v.add(p.val);
        v.sort(null);
        ListNode dummy = new ListNode(0), t = dummy;
        for (int x : v) { 
            t.next = new ListNode(x); 
            t = t.next; 
        }
        return dummy.next;
    }

    /** Approach 2 - iterative splice with a dummy head (optimal). Time O(n+m), Space O(1). */
    static ListNode iterative(ListNode a, ListNode b) {
        ListNode dummy = new ListNode(0), tail = dummy;
        while (a != null && b != null) {
            if (a.val <= b.val) { tail.next = a; a = a.next; }
            else                { tail.next = b; b = b.next; }
            tail = tail.next;
        }
        tail.next = (a != null) ? a : b;                    // attach the leftover
        return dummy.next;
    }

    /** Approach 3 - recursive. Time O(n+m), Space O(n+m) call stack. */
    static ListNode recursive(ListNode a, ListNode b) {
        if (a == null) return b;
        if (b == null) return a;
        if (a.val <= b.val) { a.next = recursive(a.next, b); return a; }
        b.next = recursive(a, b.next);
        return b;
    }

    public static void main(String[] args) {
        check(new int[]{1, 2, 4}, new int[]{1, 3, 4});
        check(new int[]{}, new int[]{});
        check(new int[]{}, new int[]{0});
        Random rnd = new Random(3);
        for (int t = 0; t < 2000; t++) {
            int[] x = sortedRandom(rnd), y = sortedRandom(rnd);
            check(x, y);
        }
        System.out.println("LC 21: all approaches passed");
    }

    static int[] sortedRandom(Random rnd) {
        int[] a = new int[rnd.nextInt(8)];
        for (int i = 0; i < a.length; i++) a[i] = rnd.nextInt(21) - 10;
        Arrays.sort(a);
        return a;
    }

    static ListNode build(int[] a) {
        ListNode d = new ListNode(0), t = d;
        for (int x : a) { t.next = new ListNode(x); t = t.next; }
        return d.next;
    }

    static String str(ListNode h) {
        StringBuilder sb = new StringBuilder("[");
        for (; h != null; h = h.next) sb.append(h.val).append(h.next == null ? "" : ",");
        return sb.append("]").toString();
    }

    private static void check(int[] x, int[] y) {
        String exp = str(viaSort(build(x), build(y)));
        String i = str(iterative(build(x), build(y))), r = str(recursive(build(x), build(y)));
        if (!exp.equals(i) || !exp.equals(r)) throw new AssertionError(exp + " vs " + i + " / " + r);
    }
}
