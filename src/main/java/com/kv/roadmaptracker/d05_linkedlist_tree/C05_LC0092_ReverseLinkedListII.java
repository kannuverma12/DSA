package com.kv.roadmaptracker.d05_linkedlist_tree;

// ROADMAP: Day 5 · Linked list, tree basics · Core 5 of 9

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * Q086 | LeetCode 92 - Reverse Linked List II   [Medium]
 * Topics: Linked List
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 92 - Reverse Linked List II)
 *   https://leetcode.com/problems/reverse-linked-list-ii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given the head of a singly linked list and two integers left and right where left <= right, reverse the nodes of the
 *   list from position left to position right, and return the reversed list.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: head = [1,2,3,4,5], left = 2, right = 4
 *   Output: [1,4,3,2,5]
 *
 *   Example 2:
 *
 *   Input: head = [5], left = 1, right = 1
 *   Output: [5]
 *
 *   Constraints:
 *
 *   - The number of nodes in the list is n.
 *   - 1 <= n <= 500
 *   - -500 <= Node.val <= 500
 *   - 1 <= left <= right <= n
 *
 *   Follow up: Could you do it in one pass?
 *
 * PROBLEM
 *   Reverse the nodes of the list from position `left` to position `right` (1-indexed), in ONE pass if
 *   possible.   1->2->3->4->5, left=2, right=4 -> 1->4->3->2->5
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   "Reverse a SUBLIST" = (1) walk to the node BEFORE `left` (use a DUMMY head so left = 1 is not special),
 *   (2) reverse `right - left + 1` nodes, (3) reconnect both ends.
 *   Two clean in-place techniques:
 *     HEAD INSERTION: keep `pre` (node before the segment) and `cur` (first segment node, which becomes
 *       the tail). Repeat (right-left) times: take cur.next and insert it right after `pre`. One pass, no
 *       explicit reconnection step.
 *     REVERSE + RECONNECT: reverse the segment with the 3-pointer technique, then stitch.
 *
 * STEP 2: EDGE CASES
 *   - left == right -> unchanged ; left == 1 (head changes) ; right == n (tail segment)
 *   - whole list reversed (left = 1, right = n) ; single node
 *   - dummy node is what makes left == 1 painless
 */
public class C05_LC0092_ReverseLinkedListII {

    static class ListNode {
        int val;
        ListNode next;
        ListNode(int v) { val = v; }
    }

    // APPROACH 1: Copy values to a list, reverse the range, write back (changes values, not links).
    // Time O(n)   Space O(n)
    static ListNode viaArray(ListNode head, int left, int right) {
        List<Integer> vals = new ArrayList<>();
        for (ListNode c = head; c != null; c = c.next) vals.add(c.val);
        java.util.Collections.reverse(vals.subList(left - 1, right));
        int i = 0;
        for (ListNode c = head; c != null; c = c.next) c.val = vals.get(i++);
        return head;
    }

    // APPROACH 2 (OPTIMAL, one pass): Head insertion with a dummy node.
    // Time O(n)   Space O(1)
    static ListNode headInsertion(ListNode head, int left, int right) {
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        ListNode pre = dummy;
        for (int i = 1; i < left; i++) pre = pre.next;           // node just before the segment
        ListNode cur = pre.next;                                 // becomes the segment's tail
        for (int i = 0; i < right - left; i++) {
            ListNode move = cur.next;                            // node to move to the front of the segment
            cur.next = move.next;
            move.next = pre.next;
            pre.next = move;
        }
        return dummy.next;
    }

    // APPROACH 3: Standard 3-pointer reversal of the segment, then reconnect the boundaries.
    // Time O(n)   Space O(1)
    static ListNode reverseAndReconnect(ListNode head, int left, int right) {
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        ListNode pre = dummy;
        for (int i = 1; i < left; i++) pre = pre.next;
        ListNode segmentHead = pre.next, prev = null, cur = segmentHead;
        for (int i = 0; i <= right - left; i++) {
            ListNode nxt = cur.next;
            cur.next = prev;
            prev = cur;
            cur = nxt;
        }
        pre.next = prev;                                         // new head of the segment
        segmentHead.next = cur;                                  // old head (now tail) -> first node after the segment
        return dummy.next;
    }

    // APPROACH 4: Recursion - reverse the first (right - left + 1) nodes once left == 1.
    // Time O(n)   Space O(n)
    static ListNode recursive(ListNode head, int left, int right) {
        if (left == 1) return reverseFirstN(head, right);
        head.next = recursive(head.next, left - 1, right - 1);
        return head;
    }

    private static ListNode successor;

    private static ListNode reverseFirstN(ListNode head, int n) {
        if (n == 1) { successor = head.next; return head; }
        ListNode last = reverseFirstN(head.next, n - 1);
        head.next.next = head;
        head.next = successor;
        return last;
    }

    /*
     * TIPS & TRICKS
     *  - Always add a DUMMY head when the head might change.
     *  - Head-insertion trick: pre stays fixed, cur stays fixed (it drifts to the tail automatically);
     *    repeatedly splice `cur.next` right after `pre` - 4 lines, no reconnection.
     *  - Find `pre` by walking left-1 steps from the dummy.
     *  - Related: 206 Reverse Linked List, 25 (this list), 24 Swap Pairs, 61 Rotate List, 143 Reorder List,
     *    234 Palindrome Linked List, 2074 Reverse Nodes in Even Length Groups.
     */

    static ListNode build(int... v) { ListNode d = new ListNode(0), c = d; for (int x : v) { c.next = new ListNode(x); c = c.next; } return d.next; }

    static String str(ListNode n) { StringBuilder sb = new StringBuilder(); for (; n != null; n = n.next) sb.append(n.val).append(n.next != null ? "," : ""); return sb.toString(); }

    public static void main(String[] args) {
        int[][] in = {{1, 2, 3, 4, 5}, {5}, {1, 2, 3, 4, 5}, {1, 2, 3, 4, 5}, {1, 2, 3, 4, 5}, {3, 5}, {1, 2, 3, 4, 5}, {1, 2}};
        int[] l = {2, 1, 1, 1, 4, 1, 3, 1};
        int[] r = {4, 1, 5, 2, 5, 2, 3, 2};
        String[] e = {"1,4,3,2,5", "5", "5,4,3,2,1", "2,1,3,4,5", "1,2,3,5,4", "5,3", "1,2,3,4,5", "2,1"};
        for (int i = 0; i < in.length; i++) {
            ck("viaArray", e[i], str(viaArray(build(in[i]), l[i], r[i])));
            ck("headInsertion", e[i], str(headInsertion(build(in[i]), l[i], r[i])));
            ck("reverseAndReconnect", e[i], str(reverseAndReconnect(build(in[i]), l[i], r[i])));
            ck("recursive", e[i], str(recursive(build(in[i]), l[i], r[i])));
        }
        System.out.println("LC 92: all approaches passed");
    }

    private static void ck(String n, String e, String g) { if (!e.equals(g)) throw new AssertionError(n + " expected " + e + " got " + g); }
}
