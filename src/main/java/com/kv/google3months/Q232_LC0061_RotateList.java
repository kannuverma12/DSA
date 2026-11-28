package com.kv.google3months;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * Q232 | LeetCode 61 - Rotate List   [Medium]
 * Topics: Linked List, Two Pointers
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 61 - Rotate List)
 *   https://leetcode.com/problems/rotate-list/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given the head of a linked list, rotate the list to the right by k places.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: head = [1,2,3,4,5], k = 2
 *   Output: [4,5,1,2,3]
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: head = [0,1,2], k = 4
 *   Output: [2,0,1]
 *
 *   Constraints:
 *
 *   - The number of nodes in the list is in the range [0, 500].
 *   - -100 <= Node.val <= 100
 *   - 0 <= k <= 2 * 10^9
 *
 * PROBLEM
 *   Rotate a singly linked list to the RIGHT by k places.   1->2->3->4->5, k=2 -> 4->5->1->2->3      0->1->2, k=4 -> 2->0->1
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "make it a ring, cut at the right place"  (the array version is Q060 Rotate Array)
 *   Let n = length. Rotating right by k is the same as rotating by k % n. The new tail is the node at index n - k % n - 1
 *   and the new head is the next one. Procedure:
 *     1) walk to the tail while counting n
 *     2) link tail.next = head (a ring)
 *     3) advance (n - k % n) steps from the old head to the NEW TAIL (stop at the node before the new head)
 *     4) newHead = newTail.next ; newTail.next = null
 *   Alternative: two pointers with a gap of k % n (runner technique, as in Q209 19).
 *
 * STEP 2: EDGE CASES
 *   - empty list / single node / k = 0 / k % n == 0 -> unchanged
 *   - k larger than n (reduce modulo n FIRST ; k up to 2 * 10^9)
 *   - cut the ring (newTail.next = null) or the result loops forever
 */
public class Q232_LC0061_RotateList {

    static class ListNode {
        int val;
        ListNode next;
        ListNode(int v) { val = v; }
    }

    // APPROACH 1: Copy to an ArrayList of nodes and re-link by index.
    // Time O(n)   Space O(n)
    static ListNode withArray(ListNode head, int k) {
        if (head == null || head.next == null || k == 0) return head;
        List<ListNode> nodes = new ArrayList<>();
        for (ListNode c = head; c != null; c = c.next) nodes.add(c);
        int n = nodes.size(), shift = k % n;
        if (shift == 0) return head;
        nodes.get(n - 1).next = head;                                    // ring
        nodes.get(n - shift - 1).next = null;                            // cut after the new tail
        return nodes.get(n - shift);
    }

    // APPROACH 2 (OPTIMAL, classic): Make a ring, walk to the cut point, break the ring.
    // Time O(n)   Space O(1)
    static ListNode ring(ListNode head, int k) {
        if (head == null || head.next == null || k == 0) return head;
        int n = 1;
        ListNode tail = head;
        while (tail.next != null) { tail = tail.next; n++; }
        int shift = k % n;
        if (shift == 0) return head;
        tail.next = head;
        ListNode newTail = head;
        for (int i = 0; i < n - shift - 1; i++) newTail = newTail.next;
        ListNode newHead = newTail.next;
        newTail.next = null;
        return newHead;
    }

    // APPROACH 3: Two pointers with a gap of k % n (single traversal after the length is known).
    // Time O(n)   Space O(1)
    static ListNode twoPointers(ListNode head, int k) {
        if (head == null || head.next == null || k == 0) return head;
        int n = 0;
        for (ListNode c = head; c != null; c = c.next) n++;
        int shift = k % n;
        if (shift == 0) return head;
        ListNode fast = head, slow = head;
        for (int i = 0; i < shift; i++) fast = fast.next;                // fast leads by `shift`
        while (fast.next != null) { fast = fast.next; slow = slow.next; }  // slow stops at the new tail
        ListNode newHead = slow.next;
        slow.next = null;
        fast.next = head;
        return newHead;
    }

    /*
     * TIPS & TRICKS
     *  - Rotate by k => reduce k % n FIRST. Rotating a linked list = ring + cut at index n - (k % n) - 1.
     *  - The runner technique with a gap k also works (find the new tail as `slow` when `fast` hits the last node).
     *  - After closing the ring remember to cut it; test with k % n == 0.
     *  - Related: Q060 189 Rotate Array, Q209 19 Remove Nth Node From End, Q056 25, Q086 92, Q167 143, 24, 876, 725.
     */

    static ListNode build(int... v) { ListNode d = new ListNode(0), c = d; for (int x : v) { c.next = new ListNode(x); c = c.next; } return d.next; }

    static String str(ListNode n) { StringBuilder sb = new StringBuilder(); int g = 0; for (; n != null && g++ < 100; n = n.next) sb.append(n.val).append(n.next != null ? "," : ""); return sb.toString(); }

    public static void main(String[] args) {
        int[][] in = {{1, 2, 3, 4, 5}, {0, 1, 2}, {}, {1}, {1, 2}, {1, 2, 3}, {1, 2, 3}, {1, 2, 3, 4, 5}, {1, 2, 3, 4, 5}};
        int[] k = {2, 4, 5, 99, 1, 3, 0, 5, 2000000000};
        String[] e = {"4,5,1,2,3", "2,0,1", "", "1", "2,1", "1,2,3", "1,2,3", "1,2,3,4,5", "1,2,3,4,5"};
        for (int i = 0; i < in.length; i++) {
            ck("withArray", e[i], str(withArray(build(in[i]), k[i])));
            ck("ring", e[i], str(ring(build(in[i]), k[i])));
            ck("twoPointers", e[i], str(twoPointers(build(in[i]), k[i])));
        }
        System.out.println("LC 61: all approaches passed");
    }

    private static void ck(String n, String e, String g) { if (!e.equals(g)) throw new AssertionError(n + " expected \"" + e + "\" got \"" + g + "\""); }
}
