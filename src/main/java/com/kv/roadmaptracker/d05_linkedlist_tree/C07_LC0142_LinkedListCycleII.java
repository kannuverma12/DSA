package com.kv.roadmaptracker.d05_linkedlist_tree;

// ROADMAP: Day 5 · Linked list, tree basics · Core 7 of 9

import java.util.HashSet;
import java.util.Set;

/**
 * =====================================================================================
 * Q230 | LeetCode 142 - Linked List Cycle II   [Medium]
 * Topics: Hash Table, Linked List, Two Pointers, Floyd's Cycle Detection
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 142 - Linked List Cycle II)
 *   https://leetcode.com/problems/linked-list-cycle-ii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given the head of a linked list, return the node where the cycle begins. If there is no cycle, return null.
 *
 *   There is a cycle in a linked list if there is some node in the list that can be reached again by continuously
 *   following the next pointer. Internally, pos is used to denote the index of the node that tail's next pointer is
 *   connected to (0-indexed). It is -1 if there is no cycle. Note that pos is not passed as a parameter.
 *
 *   Do not modify the linked list.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: head = [3,2,0,-4], pos = 1
 *   Output: tail connects to node index 1
 *   Explanation: There is a cycle in the linked list, where tail connects to the second node.
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: head = [1,2], pos = 0
 *   Output: tail connects to node index 0
 *   Explanation: There is a cycle in the linked list, where tail connects to the first node.
 *
 *   Example 3:
 *
 *   [image on LeetCode]
 *
 *   Input: head = [1], pos = -1
 *   Output: no cycle
 *   Explanation: There is no cycle in the linked list.
 *
 *   Constraints:
 *
 *   - The number of the nodes in the list is in the range [0, 10^4].
 *   - -10^5 <= Node.val <= 10^5
 *   - pos is -1 or a valid index in the linked-list.
 *
 *   Follow up: Can you solve it using O(1) (i.e. constant) memory?
 *
 * PROBLEM
 *   Return the NODE where the cycle of a linked list begins, or null if there is no cycle. Do not modify the list. Follow-up:
 *   O(1) extra space.   3->2->0->-4 with the tail linked back to the node 2 -> returns node 2
 *
 * STEP 1: RECOGNISE THE PATTERN  -- FLOYD'S TORTOISE AND HARE (two pointers at speeds 1 and 2)
 *   Phase 1: move slow by 1, fast by 2. If they meet there is a cycle (if fast reaches null there is none).
 *   Phase 2 (find the ENTRANCE): put one pointer back at the head and move BOTH by 1 - they meet exactly at the cycle's
 *   first node.   Proof: let a = distance head -> entrance, b = entrance -> meeting point (clockwise), c = rest of the cycle
 *   (cycle length L = b + c). At the meeting slow travelled a + b, fast travelled a + b + k*L = 2(a + b) => a + b = k*L =>
 *   a = k*L - b = (k-1)*L + c: walking `a` steps from the head and `c` (+ whole laps) from the meeting point lands on the
 *   entrance together.
 *
 * STEP 2: EDGE CASES
 *   - empty list / single node without a cycle / single node pointing to itself (cycle of length 1) / two-node cycle
 *   - the whole list is the cycle (entrance = head)
 *   - check `fast != null && fast.next != null` before advancing two steps
 *   - the same trick finds the duplicate in Q059 287 (array as a linked list)
 */
public class C07_LC0142_LinkedListCycleII {

    static class ListNode {
        int val;
        ListNode next;
        ListNode(int v) { val = v; }
    }

    // APPROACH 1: HashSet of visited nodes - the first node seen twice is the entrance.
    // Time O(n)   Space O(n)
    static ListNode hashSet(ListNode head) {
        Set<ListNode> seen = new HashSet<>();
        for (ListNode cur = head; cur != null; cur = cur.next) if (!seen.add(cur)) return cur;
        return null;
    }

    // APPROACH 2 (OPTIMAL): Floyd's cycle detection, then restart one pointer from the head.
    // Time O(n)   Space O(1)
    static ListNode floyd(ListNode head) {
        ListNode slow = head, fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast) {                                           // phase 1: they met inside the cycle
                ListNode p = head;
                while (p != slow) { p = p.next; slow = slow.next; }        // phase 2: both step by 1, meet at the entrance
                return p;
            }
        }
        return null;
    }

    // APPROACH 3: Measure the cycle length with Floyd, then use a head-start pointer ("k steps ahead") to find the entrance.
    // Time O(n)   Space O(1)
    static ListNode cycleLength(ListNode head) {
        ListNode slow = head, fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast) {
                int len = 1;
                for (ListNode c = slow.next; c != slow; c = c.next) len++;  // length of the cycle
                ListNode a = head, b = head;
                for (int i = 0; i < len; i++) b = b.next;                    // b is `len` ahead of a
                while (a != b) { a = a.next; b = b.next; }
                return a;
            }
        }
        return null;
    }

    /*
     * TIPS & TRICKS
     *  - Cycle detection in O(1) space => Floyd (slow 1, fast 2). Entrance => reset one pointer to the head and move both
     *    one step at a time; memorise the proof a = (k-1)L + c.
     *  - Functional graphs (i -> nums[i]) are linked lists with possible cycles: Q059 287 Find the Duplicate Number,
     *    202 Happy Number, 457 Circular Array Loop.
     *  - Related: 141 Linked List Cycle (phase 1 only), 876 Middle of the Linked List, 160 Intersection of Two Lists,
     *    Q209 19 (runner technique), Q167 143, 234.
     */

    // builds a list of `n` nodes whose tail points back to the node at index `pos` (-1 = no cycle); returns {head, entrance}
    static ListNode[] build(int n, int pos) {
        if (n == 0) return new ListNode[] {null, null};
        ListNode[] nodes = new ListNode[n];
        for (int i = 0; i < n; i++) nodes[i] = new ListNode(i);
        for (int i = 0; i + 1 < n; i++) nodes[i].next = nodes[i + 1];
        if (pos >= 0) nodes[n - 1].next = nodes[pos];
        return new ListNode[] {nodes[0], pos >= 0 ? nodes[pos] : null};
    }

    public static void main(String[] args) {
        int[][] cases = {{4, 1}, {2, 0}, {1, -1}, {1, 0}, {0, -1}, {5, -1}, {6, 5}, {6, 0}, {10, 3}, {3, 2}, {100, 40}};
        for (int[] c : cases) {
            ListNode[] hd = build(c[0], c[1]);
            ListNode expected = hd[1];
            if (hashSet(hd[0]) != expected) throw new AssertionError("hashSet n=" + c[0] + " pos=" + c[1]);
            if (floyd(hd[0]) != expected) throw new AssertionError("floyd n=" + c[0] + " pos=" + c[1]);
            if (cycleLength(hd[0]) != expected) throw new AssertionError("cycleLength n=" + c[0] + " pos=" + c[1]);
        }
        for (int n = 1; n <= 40; n++)                                       // exhaustive over small lists and all entrances
            for (int pos = -1; pos < n; pos++) {
                ListNode[] hd = build(n, pos);
                if (floyd(hd[0]) != hd[1] || cycleLength(hd[0]) != hd[1] || hashSet(hd[0]) != hd[1]) throw new AssertionError("exhaustive n=" + n + " pos=" + pos);
            }
        System.out.println("LC 142: all approaches passed");
    }
}
