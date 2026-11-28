package com.kv.google3months;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * Q242 | LeetCode 328 - Odd Even Linked List   [Medium]
 * Topics: Linked List
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 328 - Odd Even Linked List)
 *   https://leetcode.com/problems/odd-even-linked-list/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given the head of a singly linked list, group all the nodes with odd indices together followed by the nodes with even
 *   indices, and return the reordered list.
 *
 *   The first node is considered odd, and the second node is even, and so on.
 *
 *   Note that the relative order inside both the even and odd groups should remain as it was in the input.
 *
 *   You must solve the problem in O(1) extra space complexity and O(n) time complexity.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: head = [1,2,3,4,5]
 *   Output: [1,3,5,2,4]
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: head = [2,1,3,5,6,4,7]
 *   Output: [2,3,6,7,1,5,4]
 *
 *   Constraints:
 *
 *   - The number of nodes in the linked list is in the range [0, 10^4].
 *   - -10^6 <= Node.val <= 10^6
 *
 * PROBLEM
 *   Group all nodes at ODD positions (1st, 3rd, ... - by POSITION, not value) together followed by the nodes at EVEN positions,
 *   preserving the relative order inside each group. In O(1) extra space and O(n) time.
 *   1->2->3->4->5 -> 1->3->5->2->4      2->1->3->5->6->4->7 -> 2->3->6->7->1->5->4
 *
 * STEP 1: RECOGNISE THE PATTERN  -- split into two lists with two pointers, then concatenate (the "partition list" idea)
 *   Keep `odd` and `even` pointers starting at the first two nodes and remember `evenHead`. Repeatedly:
 *        odd.next = even.next ; odd = odd.next ;  even.next = odd.next ; even = even.next
 *   (hop over the neighbour of the other group). When done, `odd.next = evenHead` joins the groups. Only pointers are changed;
 *   each node is visited once.
 *
 * STEP 2: EDGE CASES
 *   - empty list / one node / two nodes (unchanged)
 *   - odd vs even length: the loop condition `even != null && even.next != null` covers both
 *   - ALWAYS remember evenHead (it is the start of the second group) ; the last even node must point to null
 */
public class Q242_LC0328_OddEvenLinkedList {

    static class ListNode {
        int val;
        ListNode next;
        ListNode(int v) { val = v; }
    }

    // APPROACH 1: Copy the nodes to an ArrayList, relink odd-indexed nodes first, then even-indexed ones.
    // Time O(n)   Space O(n)
    static ListNode withArray(ListNode head) {
        if (head == null) return null;
        List<ListNode> nodes = new ArrayList<>();
        for (ListNode c = head; c != null; c = c.next) nodes.add(c);
        List<ListNode> order = new ArrayList<>();
        for (int i = 0; i < nodes.size(); i += 2) order.add(nodes.get(i));
        for (int i = 1; i < nodes.size(); i += 2) order.add(nodes.get(i));
        for (int i = 0; i + 1 < order.size(); i++) order.get(i).next = order.get(i + 1);
        order.get(order.size() - 1).next = null;
        return order.get(0);
    }

    // APPROACH 2 (OPTIMAL): Two pointers building the odd and even chains in place.
    // Time O(n)   Space O(1)
    static ListNode twoPointers(ListNode head) {
        if (head == null || head.next == null) return head;
        ListNode odd = head, even = head.next, evenHead = even;
        while (even != null && even.next != null) {
            odd.next = even.next;                 // skip over the even node
            odd = odd.next;
            even.next = odd.next;                 // skip over the next odd node
            even = even.next;
        }
        odd.next = evenHead;                      // concatenate the groups
        return head;
    }

    // APPROACH 3: Two dummy lists (odd / even) built by walking the list once with a position counter - generalises to
    // "partition by any predicate" (86 Partition List).
    // Time O(n)   Space O(1)
    static ListNode twoDummyLists(ListNode head) {
        ListNode oddDummy = new ListNode(0), evenDummy = new ListNode(0), o = oddDummy, e = evenDummy;
        int pos = 1;
        for (ListNode cur = head; cur != null; ) {
            ListNode next = cur.next;
            cur.next = null;
            if (pos++ % 2 == 1) { o.next = cur; o = cur; } else { e.next = cur; e = cur; }
            cur = next;
        }
        o.next = evenDummy.next;
        return oddDummy.next;
    }

    /*
     * TIPS & TRICKS
     *  - Rearranging a list by POSITION/PREDICATE => build two chains (two pointers or two dummy heads) and concatenate. Same
     *    pattern: 86 Partition List, 725 Split Linked List in Parts, 21 Merge Two Sorted Lists, Q167 143 Reorder List.
     *  - Save the head of the second chain BEFORE the loop; the last node of chain two must end with null.
     *  - Loop on `even != null && even.next != null` - it handles both odd and even lengths.
     *  - Related: Q232 61, Q086 92, Q056 25, Q209 19, 234 Palindrome Linked List, 148 Sort List.
     */

    static ListNode build(int... v) { ListNode d = new ListNode(0), c = d; for (int x : v) { c.next = new ListNode(x); c = c.next; } return d.next; }

    static String str(ListNode n) { StringBuilder sb = new StringBuilder(); int g = 0; for (; n != null && g++ < 100; n = n.next) sb.append(n.val).append(n.next != null ? "," : ""); return sb.toString(); }

    public static void main(String[] args) {
        int[][] in = {{1, 2, 3, 4, 5}, {2, 1, 3, 5, 6, 4, 7}, {}, {1}, {1, 2}, {1, 2, 3}, {1, 2, 3, 4}};
        String[] e = {"1,3,5,2,4", "2,3,6,7,1,5,4", "", "1", "1,2", "1,3,2", "1,3,2,4"};
        for (int i = 0; i < in.length; i++) {
            ck("withArray", e[i], str(withArray(build(in[i]))));
            ck("twoPointers", e[i], str(twoPointers(build(in[i]))));
            ck("twoDummyLists", e[i], str(twoDummyLists(build(in[i]))));
        }
        System.out.println("LC 328: all approaches passed");
    }

    private static void ck(String n, String e, String g) { if (!e.equals(g)) throw new AssertionError(n + " expected \"" + e + "\" got \"" + g + "\""); }
}
