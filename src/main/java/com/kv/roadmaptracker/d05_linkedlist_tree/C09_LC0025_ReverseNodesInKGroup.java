package com.kv.roadmaptracker.d05_linkedlist_tree;

// ROADMAP: Day 5 · Linked list, tree basics · Core 9 of 9

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * Q056 | LeetCode 25 - Reverse Nodes in k-Group   [Hard]
 * Topics: Linked List, Recursion
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 25 - Reverse Nodes in k-Group)
 *   https://leetcode.com/problems/reverse-nodes-in-k-group/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given the head of a linked list, reverse the nodes of the list k at a time, and return the modified list.
 *
 *   k is a positive integer and is less than or equal to the length of the linked list. If the number of nodes is not a
 *   multiple of k then left-out nodes, in the end, should remain as it is.
 *
 *   You may not alter the values in the list's nodes, only nodes themselves may be changed.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: head = [1,2,3,4,5], k = 2
 *   Output: [2,1,4,3,5]
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: head = [1,2,3,4,5], k = 3
 *   Output: [3,2,1,4,5]
 *
 *   Constraints:
 *
 *   - The number of nodes in the list is n.
 *   - 1 <= k <= n <= 5000
 *   - 0 <= Node.val <= 1000
 *
 *   Follow-up: Can you solve the problem in O(1) extra memory space?
 *
 * PROBLEM
 *   Reverse the nodes of a list k at a time; leftover nodes (fewer than k) stay as they are. Only the
 *   nodes' links may change (not the values).   1->2->3->4->5, k=2 -> 2->1->4->3->5
 *                                               1->2->3->4->5, k=3 -> 3->2->1->4->5
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   "Process a list in blocks" = (1) CHECK that k nodes exist, (2) REVERSE exactly k nodes (the
 *   standard 3-pointer reversal), (3) CONNECT the reversed block to the previous tail and to the
 *   result of the rest. Recursion expresses this naturally; iteration needs a DUMMY head and a
 *   `groupPrev` pointer.
 *
 * STEP 2: EDGE CASES
 *   - k == 1 -> unchanged ; k > length -> unchanged ; k == length -> fully reversed
 *   - length not a multiple of k -> last partial block untouched
 *   - empty list / single node
 *   - connect blocks correctly: old group head becomes the group's TAIL after reversal
 */
public class C09_LC0025_ReverseNodesInKGroup {

    static class ListNode {
        int val;
        ListNode next;
        ListNode(int v) { val = v; }
    }

    // APPROACH 1: Copy values to an array, reverse chunks, rebuild (violates "only change links").
    // Time O(n)   Space O(n)
    static ListNode viaList(ListNode head, int k) {
        List<Integer> vals = new ArrayList<>();
        for (ListNode c = head; c != null; c = c.next) vals.add(c.val);
        for (int i = 0; i + k <= vals.size(); i += k) java.util.Collections.reverse(vals.subList(i, i + k));
        ListNode dummy = new ListNode(0), t = dummy;
        for (int v : vals) { t.next = new ListNode(v); t = t.next; }
        return dummy.next;
    }

    // APPROACH 2: Recursion - reverse the first k nodes, recurse on the remainder.
    // Time O(n)   Space O(n / k) recursion depth
    static ListNode recursive(ListNode head, int k) {
        ListNode probe = head;
        for (int i = 0; i < k; i++) {                       // do we have k nodes?
            if (probe == null) return head;
            probe = probe.next;
        }
        ListNode prev = recursive(probe, k), cur = head;   // `prev` starts as the already-processed rest
        for (int i = 0; i < k; i++) {
            ListNode next = cur.next;
            cur.next = prev;
            prev = cur;
            cur = next;
        }
        return prev;                                       // new head of this block
    }

    // APPROACH 3 (OPTIMAL): Iterative with a dummy head, O(1) extra space.
    // Time O(n)   Space O(1)
    static ListNode iterative(ListNode head, int k) {
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        ListNode groupPrev = dummy;
        while (true) {
            ListNode kth = groupPrev;
            for (int i = 0; i < k && kth != null; i++) kth = kth.next;
            if (kth == null) break;                         // fewer than k nodes left
            ListNode groupNext = kth.next;
            ListNode prev = groupNext, cur = groupPrev.next;
            while (cur != groupNext) {                      // reverse this block, pointing the first node to groupNext
                ListNode nxt = cur.next;
                cur.next = prev;
                prev = cur;
                cur = nxt;
            }
            ListNode oldHead = groupPrev.next;             // becomes the tail of the reversed block
            groupPrev.next = kth;                          // kth is the new head
            groupPrev = oldHead;
        }
        return dummy.next;
    }

    /*
     * TIPS & TRICKS
     *  - Always use a DUMMY node before the head; it removes special cases for the first block.
     *  - 3-pointer reversal: prev / cur / next. Seeding prev with `groupNext` splices the block into the
     *    rest in the same loop.
     *  - Count k nodes BEFORE reversing; never reverse a short tail.
     *  - Related: 206 Reverse Linked List, 92 Reverse Between (Q-list), 24 Swap Nodes in Pairs, 61 Rotate List,
     *    143 Reorder List, 234 Palindrome Linked List, 148 Sort List, 2074.
     */

    static ListNode build(int... v) { ListNode d = new ListNode(0), c = d; for (int x : v) { c.next = new ListNode(x); c = c.next; } return d.next; }

    static String str(ListNode n) { StringBuilder sb = new StringBuilder(); for (; n != null; n = n.next) sb.append(n.val).append(n.next != null ? "," : ""); return sb.toString(); }

    public static void main(String[] args) {
        int[][] in = {{1, 2, 3, 4, 5}, {1, 2, 3, 4, 5}, {1, 2, 3, 4, 5}, {1}, {}, {1, 2, 3, 4, 5, 6}, {1, 2}, {1, 2, 3}, {1, 2, 3, 4, 5, 6, 7}};
        int[] k = {2, 3, 1, 1, 2, 3, 3, 3, 3};
        String[] e = {"2,1,4,3,5", "3,2,1,4,5", "1,2,3,4,5", "1", "", "3,2,1,6,5,4", "1,2", "3,2,1", "3,2,1,6,5,4,7"};
        for (int i = 0; i < in.length; i++) {
            ck("viaList", e[i], str(viaList(build(in[i]), k[i])));
            ck("recursive", e[i], str(recursive(build(in[i]), k[i])));
            ck("iterative", e[i], str(iterative(build(in[i]), k[i])));
        }
        System.out.println("LC 25: all approaches passed");
    }

    private static void ck(String n, String e, String g) { if (!e.equals(g)) throw new AssertionError(n + " expected " + e + " got " + g); }
}
