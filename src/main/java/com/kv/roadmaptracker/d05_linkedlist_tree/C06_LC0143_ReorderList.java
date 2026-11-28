package com.kv.roadmaptracker.d05_linkedlist_tree;

// ROADMAP: Day 5 · Linked list, tree basics · Core 6 of 9

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * Q167 | LeetCode 143 - Reorder List   [Medium]
 * Topics: Linked List, Two Pointers, Stack, Recursion
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 143 - Reorder List)
 *   https://leetcode.com/problems/reorder-list/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given the head of a singly linked-list. The list can be represented as:
 *
 *   L0 → L1 → … → Ln - 1 → Ln
 *
 *   Reorder the list to be on the following form:
 *
 *   L0 → Ln → L1 → Ln - 1 → L2 → Ln - 2 → …
 *
 *   You may not modify the values in the list's nodes. Only nodes themselves may be changed.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: head = [1,2,3,4]
 *   Output: [1,4,2,3]
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: head = [1,2,3,4,5]
 *   Output: [1,5,2,4,3]
 *
 *   Constraints:
 *
 *   - The number of nodes in the list is in the range [1, 5 * 10^4].
 *   - 1 <= Node.val <= 1000
 *
 * PROBLEM
 *   Reorder L0 -> L1 -> ... -> Ln-1 -> Ln into  L0 -> Ln -> L1 -> Ln-1 -> L2 -> Ln-2 -> ...  IN PLACE (change links,
 *   not values).   1->2->3->4 -> 1->4->2->3      1->2->3->4->5 -> 1->5->2->4->3
 *
 * STEP 1: RECOGNISE THE PATTERN  -- three classic list operations chained
 *   The target order alternates between the FRONT of the list and the BACK of the list (walking backwards).
 *   A singly linked list cannot walk backwards, so make the back half walkable:
 *     1) FIND THE MIDDLE with slow/fast pointers
 *     2) REVERSE the second half (Q086 / LC 206)
 *     3) MERGE the two halves alternately (zipper merge)
 *   O(n) time, O(1) space. Easier alternatives: copy the nodes into an array (two indices from both ends) or a
 *   deque.
 *
 * STEP 2: EDGE CASES
 *   - 0, 1, 2 nodes -> unchanged ; odd vs even length (the middle node goes to the FIRST half for odd n)
 *   - cut the list at the middle (slow.next = null) BEFORE merging, otherwise you create a cycle
 *   - after reversing, the first half's last node must point to null/second half correctly in the zipper loop
 */
public class C06_LC0143_ReorderList {

    static class ListNode {
        int val;
        ListNode next;
        ListNode(int v) { val = v; }
    }

    // APPROACH 1: Store all nodes in an ArrayList, then relink using two indices (i from the left, j from the right).
    // Time O(n)   Space O(n)
    static void withArray(ListNode head) {
        if (head == null || head.next == null) return;
        List<ListNode> nodes = new ArrayList<>();
        for (ListNode c = head; c != null; c = c.next) nodes.add(c);
        int i = 0, j = nodes.size() - 1;
        while (i < j) {
            nodes.get(i).next = nodes.get(j);
            i++;
            if (i == j) break;                                     // even-length ending: the last link below must not be skipped
            nodes.get(j).next = nodes.get(i);
            j--;
        }
        nodes.get(i).next = null;                                  // terminate the list
    }

    // APPROACH 2: Deque - take alternately from the front and the back.
    // Time O(n)   Space O(n)
    static void withDeque(ListNode head) {
        if (head == null || head.next == null) return;
        Deque<ListNode> dq = new ArrayDeque<>();
        for (ListNode c = head.next; c != null; c = c.next) dq.add(c);
        ListNode tail = head;
        boolean takeBack = true;
        while (!dq.isEmpty()) {
            tail.next = takeBack ? dq.pollLast() : dq.pollFirst();
            tail = tail.next;
            takeBack = !takeBack;
        }
        tail.next = null;
    }

    // APPROACH 3 (OPTIMAL): Find the middle, reverse the second half, zipper-merge. O(1) extra space.
    // Time O(n)   Space O(1)
    static void middleReverseMerge(ListNode head) {
        if (head == null || head.next == null) return;
        ListNode slow = head, fast = head;
        while (fast.next != null && fast.next.next != null) { slow = slow.next; fast = fast.next.next; }   // slow = end of the first half
        ListNode second = slow.next;
        slow.next = null;                                          // cut the list into two
        ListNode prev = null;
        while (second != null) { ListNode nxt = second.next; second.next = prev; prev = second; second = nxt; }
        ListNode a = head, b = prev;                               // b = head of the reversed second half
        while (b != null) {
            ListNode an = a.next, bn = b.next;
            a.next = b;
            b.next = an;
            a = an;
            b = bn;
        }
    }

    // APPROACH 4: Recursion - match the head with the tail on the way back (uses O(n) stack).
    // Time O(n)   Space O(n)
    private static ListNode front;

    static void recursive(ListNode head) {
        front = head;
        reorder(head);
    }

    private static void reorder(ListNode node) {
        if (node == null) return;
        reorder(node.next);                                         // reach the tail first, then walk back with `node`
        if (front == null) return;
        if (front == node || front.next == node) { node.next = null; front = null; return; }   // pointers met: finish
        ListNode next = front.next;
        front.next = node;
        node.next = next;
        front = next;
    }

    /*
     * TIPS & TRICKS
     *  - Linked-list "interleave front/back" => middle (slow/fast) + reverse half + zipper merge. This trio solves
     *    143, 234 Palindrome Linked List (compare halves), 148 Sort List (split + merge), 2130 Maximum Twin Sum.
     *  - Slow/fast: `while (fast.next != null && fast.next.next != null)` ends with slow at the END of the first
     *    half (good for cutting); `while (fast != null && fast.next != null)` ends at the start of the second half.
     *  - Always cut (`slow.next = null`) before merging.
     *  - Related: 206, Q086 92, Q056 25, 24, 61, 876, 234, 328, 86, 82.
     */

    static ListNode build(int... v) { ListNode d = new ListNode(0), c = d; for (int x : v) { c.next = new ListNode(x); c = c.next; } return d.next; }

    static String str(ListNode n) { StringBuilder sb = new StringBuilder(); int guard = 0; for (; n != null && guard++ < 100; n = n.next) sb.append(n.val).append(n.next != null ? "," : ""); return sb.toString(); }

    public static void main(String[] args) {
        int[][] in = {{1, 2, 3, 4}, {1, 2, 3, 4, 5}, {1}, {}, {1, 2}, {1, 2, 3}, {1, 2, 3, 4, 5, 6}, {1, 2, 3, 4, 5, 6, 7}};
        String[] e = {"1,4,2,3", "1,5,2,4,3", "1", "", "1,2", "1,3,2", "1,6,2,5,3,4", "1,7,2,6,3,5,4"};
        for (int i = 0; i < in.length; i++) {
            ListNode a = build(in[i]), b = build(in[i]), c = build(in[i]), d = build(in[i]);
            withArray(a); withDeque(b); middleReverseMerge(c); recursive(d);
            ck("withArray", e[i], str(a));
            ck("withDeque", e[i], str(b));
            ck("middleReverseMerge", e[i], str(c));
            ck("recursive", e[i], str(d));
        }
        System.out.println("LC 143: all approaches passed");
    }

    private static void ck(String n, String e, String g) { if (!e.equals(g)) throw new AssertionError(n + " expected \"" + e + "\" got \"" + g + "\""); }
}
