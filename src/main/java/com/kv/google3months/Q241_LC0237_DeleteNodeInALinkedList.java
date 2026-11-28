package com.kv.google3months;

/**
 * =====================================================================================
 * Q241 | LeetCode 237 - Delete Node in a Linked List   [Medium]
 * Topics: Linked List
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 237 - Delete Node in a Linked List)
 *   https://leetcode.com/problems/delete-node-in-a-linked-list/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   There is a singly-linked list head and we want to delete a node node in it.
 *
 *   You are given the node to be deleted node. You will not be given access to the first node of head.
 *
 *   All the values of the linked list are unique, and it is guaranteed that the given node node is not the last node in
 *   the linked list.
 *
 *   Delete the given node. Note that by deleting the node, we do not mean removing it from memory. We mean:
 *
 *   - The value of the given node should not exist in the linked list.
 *   - The number of nodes in the linked list should decrease by one.
 *   - All the values before node should be in the same order.
 *   - All the values after node should be in the same order.
 *
 *   Custom testing:
 *
 *   - For the input, you should provide the entire linked list head and the node to be given node. node should not be the
 *     last node of the list and should be an actual node in the list.
 *
 *   - We will build the linked list and pass the node to your function.
 *   - The output will be the entire list after calling your function.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: head = [4,5,1,9], node = 5
 *   Output: [4,1,9]
 *   Explanation: You are given the second node with value 5, the linked list should become 4 -> 1 -> 9 after calling your
 *   function.
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: head = [4,5,1,9], node = 1
 *   Output: [4,5,9]
 *   Explanation: You are given the third node with value 1, the linked list should become 4 -> 5 -> 9 after calling your
 *   function.
 *
 *   Constraints:
 *
 *   - The number of the nodes in the given list is in the range [2, 1000].
 *   - -1000 <= Node.val <= 1000
 *   - The value of each node in the list is unique.
 *   - The node to be deleted is in the list and is not a tail node.
 *
 * PROBLEM
 *   You are given ONLY a reference to a node (not the head) that is NOT the tail of a singly linked list. Delete that node "from
 *   the list" (the value must disappear and the list length must shrink by one).   4->5->1->9, node = 5 -> 4->1->9
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the "copy the next node into me" trick
 *   Normally deleting a node needs its PREDECESSOR (prev.next = node.next). Without access to the predecessor, make the given
 *   node BECOME its successor: copy next.val into node, then bypass next (node.next = node.next.next). The old successor is now
 *   garbage; from the list's point of view the requested value is gone. It is a "cheat" that works only for NON-TAIL nodes (the
 *   tail has no successor to copy from) - which the problem guarantees.
 *
 * STEP 2: EDGE CASES
 *   - the node is guaranteed not to be the tail ; the list has at least two nodes
 *   - the node may be the HEAD (works the same - head now holds the second value)
 *   - the trick changes the identity of nodes (external references to the successor become dangling) - fine here
 *   - duplicates: the value removed is the node's own, regardless of equal values elsewhere
 */
public class Q241_LC0237_DeleteNodeInALinkedList {

    static class ListNode {
        int val;
        ListNode next;
        ListNode(int v) { val = v; }
    }

    // APPROACH 1: Shift all following values one step left, then drop the last node (O(n), works but pointless - shows the cost).
    // Time O(n)   Space O(1)
    static void shiftValues(ListNode node) {
        ListNode cur = node;
        while (cur.next.next != null) { cur.val = cur.next.val; cur = cur.next; }
        cur.val = cur.next.val;
        cur.next = null;                                                     // the tail copy is dropped
    }

    // APPROACH 2 (OPTIMAL): Copy the successor's value into the node and bypass the successor.
    // Time O(1)   Space O(1)
    static void copyNext(ListNode node) {
        node.val = node.next.val;
        node.next = node.next.next;
    }

    /*
     * TIPS & TRICKS
     *  - Can't reach the predecessor? Make the node a CLONE of its successor and delete the successor instead. Works for any
     *    non-tail node. (This is the only linked-list deletion that is O(1) without the previous pointer.)
     *  - Deleting with the head available: use a dummy head + predecessor pointer (Q209 19, Q086 92).
     *  - Related: 203 Remove Linked List Elements, 83/82 Remove Duplicates, Q209 19, Q232 61, 206, 2095 Delete the Middle Node.
     */

    static ListNode build(int... v) { ListNode d = new ListNode(0), c = d; for (int x : v) { c.next = new ListNode(x); c = c.next; } return d.next; }

    static ListNode at(ListNode head, int idx) { while (idx-- > 0) head = head.next; return head; }

    static String str(ListNode n) { StringBuilder sb = new StringBuilder(); for (; n != null; n = n.next) sb.append(n.val).append(n.next != null ? "," : ""); return sb.toString(); }

    public static void main(String[] args) {
        int[][] in = {{4, 5, 1, 9}, {4, 5, 1, 9}, {0, 1}, {1, 2, 3, 4, 5}, {7, 7, 7}};
        int[] idx = {1, 2, 0, 3, 0};
        String[] e = {"4,1,9", "4,5,9", "1", "1,2,3,5", "7,7"};
        for (int i = 0; i < in.length; i++) {
            ListNode a = build(in[i]), b = build(in[i]);
            shiftValues(at(a, idx[i]));
            copyNext(at(b, idx[i]));
            ck("shiftValues", e[i], str(a));
            ck("copyNext", e[i], str(b));
        }
        System.out.println("LC 237: all approaches passed");
    }

    private static void ck(String n, String e, String g) { if (!e.equals(g)) throw new AssertionError(n + " expected \"" + e + "\" got \"" + g + "\""); }
}
