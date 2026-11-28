package com.kv.roadmaptracker.d04_heap_intervals;

// ROADMAP: Day 4 · Heap, intervals, linked-list basics · Core 1 of 9

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

/**
 * =====================================================================================
 * LeetCode 206 - Reverse Linked List   [Easy]
 * Topics: Linked List, Recursion
 * =====================================================================================
 *
 * STATEMENT  (paraphrased - official text: https://leetcode.com/problems/reverse-linked-list/)
 *   Given the head of a singly linked list, reverse it and return the new head.
 *     [1,2,3,4,5] -> [5,4,3,2,1]      [1,2] -> [2,1]      [] -> []
 *   Constraints: 0..5000 nodes.
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "pointer surgery" with three pointers
 *   Walk the list; point each node back at the previous one. You must SAVE next before
 *   overwriting cur.next, or you lose the rest of the list.
 *       prev = null, cur = head
 *       loop: next = cur.next; cur.next = prev; prev = cur; cur = next
 *   This exact loop is inside LC 92, 25, 143, 234 - learn it until it's automatic.
 *
 * EDGE CASES
 *   - empty list / single node: the loop handles both (returns head)
 *   - recursion depth 5000 is fine; much longer lists -> use the iterative version
 *
 * TIPS
 *   - Draw 3 boxes and arrows, then move the arrows one line at a time. Don't code from memory alone.
 *   - Recursive version: reverse the rest, then make head.next point back to head, and cut head.next.
 */
public class C01_LC0206_ReverseLinkedList {

    static class ListNode {
        int val; ListNode next;
        ListNode(int v) { val = v; }
    }

    /** Approach 1 - stack of nodes, relink. Time O(n), Space O(n). */
    static ListNode viaStack(ListNode head) {
        if (head == null) return null;
        Deque<ListNode> st = new ArrayDeque<>();
        for (ListNode p = head; p != null; p = p.next) st.push(p);
        ListNode newHead = st.peek(), t = st.pop();
        while (!st.isEmpty()) { t.next = st.pop(); t = t.next; }
        t.next = null;                                       // old head becomes the tail
        return newHead;
    }

    /** Approach 2 - iterative three pointers (optimal). Time O(n), Space O(1). */
    static ListNode iterative(ListNode head) {
        ListNode prev = null, cur = head;
        while (cur != null) {
            ListNode next = cur.next;                        // 1. save
            cur.next = prev;                                 // 2. reverse the arrow
            prev = cur;                                      // 3. advance both
            cur = next;
        }
        return prev;
    }

    /** Approach 3 - recursive. Time O(n), Space O(n) call stack. */
    static ListNode recursive(ListNode head) {
        if (head == null || head.next == null) return head;
        ListNode newHead = recursive(head.next);
        head.next.next = head;                               // the node after me points back to me
        head.next = null;
        return newHead;
    }

    public static void main(String[] args) {
        check(new int[]{1, 2, 3, 4, 5});
        check(new int[]{1, 2});
        check(new int[]{});
        Random rnd = new Random(2);
        for (int t = 0; t < 500; t++) {
            int[] a = new int[rnd.nextInt(20)];
            for (int i = 0; i < a.length; i++) a[i] = rnd.nextInt(100);
            check(a);
        }
        System.out.println("LC 206: all approaches passed");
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

    private static void check(int[] a) {
        int[] r = new int[a.length];
        for (int i = 0; i < a.length; i++) r[i] = a[a.length - 1 - i];
        String exp = str(build(r));
        for (String got : new String[]{str(viaStack(build(a))), str(iterative(build(a))), str(recursive(build(a)))})
            if (!exp.equals(got)) throw new AssertionError(exp + " got " + got);
    }
}
