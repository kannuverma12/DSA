package com.kv.roadmaptracker.d05_linkedlist_tree;

// ROADMAP: Day 5 · Linked list, tree basics · Core 4 of 9

/**
 * =====================================================================================
 * Q209 | LeetCode 19 - Remove Nth Node From End of List   [Medium]
 * Topics: Linked List, Two Pointers
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 19 - Remove Nth Node From End of List)
 *   https://leetcode.com/problems/remove-nth-node-from-end-of-list/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given the head of a linked list, remove the n^th node from the end of the list and return its head.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: head = [1,2,3,4,5], n = 2
 *   Output: [1,2,3,5]
 *
 *   Example 2:
 *
 *   Input: head = [1], n = 1
 *   Output: []
 *
 *   Example 3:
 *
 *   Input: head = [1,2], n = 1
 *   Output: [1]
 *
 *   Constraints:
 *
 *   - The number of nodes in the list is sz.
 *   - 1 <= sz <= 30
 *   - 0 <= Node.val <= 100
 *   - 1 <= n <= sz
 *
 *   Follow up: Could you do this in one pass?
 *
 * PROBLEM
 *   Remove the n-th node FROM THE END of a singly linked list (n = 1 is the last node) and return the head. Follow-up:
 *   one pass.   1->2->3->4->5, n=2 -> 1->2->3->5      1, n=1 -> empty      1->2, n=1 -> 1
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the FIXED-GAP two-pointer ("runner") technique + a DUMMY head
 *   The node to delete is at position (length - n) from the start; we need the node BEFORE it. Two ways:
 *     - TWO PASSES: count the length L, then walk L - n steps from a dummy head.
 *     - ONE PASS: advance a `fast` pointer n + 1 steps ahead of `slow`; then move both until `fast` falls off the end:
 *       `slow` is exactly the node before the target (gap of n nodes between them).
 *   The DUMMY node makes removing the HEAD (n == length) the same as any other deletion.
 *
 * STEP 2: EDGE CASES
 *   - removing the head (n == length) -> the returned head changes ; a single-node list -> empty list (null)
 *   - removing the tail (n == 1) ; n == 2 in a two-node list
 *   - n is guaranteed 1 <= n <= length (otherwise validate)
 */
public class C04_LC0019_RemoveNthNodeFromEndOfList {

    static class ListNode {
        int val;
        ListNode next;
        ListNode(int v) { val = v; }
    }

    // APPROACH 1: Two passes - count the length, then delete at index (length - n).
    // Time O(L)   Space O(1)
    static ListNode twoPass(ListNode head, int n) {
        int len = 0;
        for (ListNode c = head; c != null; c = c.next) len++;
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        ListNode prev = dummy;
        for (int i = 0; i < len - n; i++) prev = prev.next;
        prev.next = prev.next.next;
        return dummy.next;
    }

    // APPROACH 2 (OPTIMAL): One pass - fast leads slow by n + 1 nodes (starting from the dummy).
    // Time O(L)   Space O(1)
    static ListNode onePass(ListNode head, int n) {
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        ListNode fast = dummy, slow = dummy;
        for (int i = 0; i <= n; i++) fast = fast.next;                  // n + 1 steps: slow will stop just BEFORE the target
        while (fast != null) { fast = fast.next; slow = slow.next; }
        slow.next = slow.next.next;
        return dummy.next;
    }

    // APPROACH 3: Recursion - the call stack unwinds from the tail, counting positions from the end.
    // Time O(L)   Space O(L)
    static ListNode recursive(ListNode head, int n) {
        int[] fromEnd = {0};
        return remove(head, n, fromEnd);
    }

    private static ListNode remove(ListNode node, int n, int[] fromEnd) {
        if (node == null) return null;
        node.next = remove(node.next, n, fromEnd);
        fromEnd[0]++;                                                    // this node is the fromEnd[0]-th node from the end
        return fromEnd[0] == n ? node.next : node;
    }

    /*
     * TIPS & TRICKS
     *  - "k-th from the END" in one pass => two pointers with a FIXED GAP of k; when the leader hits the end the
     *    follower is at the target. Start both at a DUMMY and use a gap of n + 1 to stop at the PREDECESSOR.
     *  - Dummy head: deleting the first node needs no special case.
     *  - The same runner idea: 876 Middle of the Linked List (slow/fast), 141/142 cycle detection, 61 Rotate List,
     *    160 Intersection of Two Linked Lists.
     *  - Related: Q056 25, Q086 92, Q167 143, 24, 83, 82, 203.
     */

    static ListNode build(int... v) { ListNode d = new ListNode(0), c = d; for (int x : v) { c.next = new ListNode(x); c = c.next; } return d.next; }

    static String str(ListNode n) { StringBuilder sb = new StringBuilder(); for (; n != null; n = n.next) sb.append(n.val).append(n.next != null ? "," : ""); return sb.toString(); }

    public static void main(String[] args) {
        int[][] in = {{1, 2, 3, 4, 5}, {1}, {1, 2}, {1, 2}, {1, 2, 3, 4, 5}, {1, 2, 3}, {5, 6, 7, 8}};
        int[] n = {2, 1, 1, 2, 5, 2, 4};
        String[] e = {"1,2,3,5", "", "1", "2", "2,3,4,5", "1,3", "6,7,8"};
        for (int i = 0; i < in.length; i++) {
            ck("twoPass", e[i], str(twoPass(build(in[i]), n[i])));
            ck("onePass", e[i], str(onePass(build(in[i]), n[i])));
            ck("recursive", e[i], str(recursive(build(in[i]), n[i])));
        }
        System.out.println("LC 19: all approaches passed");
    }

    private static void ck(String nm, String e, String g) { if (!e.equals(g)) throw new AssertionError(nm + " expected \"" + e + "\" got \"" + g + "\""); }
}
