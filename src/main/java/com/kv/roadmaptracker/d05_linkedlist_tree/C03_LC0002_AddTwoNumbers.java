package com.kv.roadmaptracker.d05_linkedlist_tree;

// ROADMAP: Day 5 · Linked list, tree basics · Core 3 of 9

import java.math.BigInteger;

/**
 * =====================================================================================
 * LeetCode 2 - Add Two Numbers   [Medium]
 * Topics: Linked List, Math, Recursion
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 2 - Add Two Numbers)
 *   https://leetcode.com/problems/add-two-numbers/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given two non-empty linked lists representing two non-negative integers. The digits are stored in reverse
 *   order, and each of their nodes contains a single digit. Add the two numbers and return the sum as a linked list.
 *
 *   You may assume the two numbers do not contain any leading zero, except the number 0 itself.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: l1 = [2,4,3], l2 = [5,6,4]
 *   Output: [7,0,8]
 *   Explanation: 342 + 465 = 807.
 *
 *   Example 2:
 *
 *   Input: l1 = [0], l2 = [0]
 *   Output: [0]
 *
 *   Example 3:
 *
 *   Input: l1 = [9,9,9,9,9,9,9], l2 = [9,9,9,9]
 *   Output: [8,9,9,9,0,0,0,1]
 *
 *   Constraints:
 *
 *   - The number of nodes in each linked list is in the range [1, 100].
 *   - 0 <= Node.val <= 9
 *   - It is guaranteed that the list represents a number that does not have leading zeros.
 *
 * PROBLEM
 *   Two non-empty linked lists hold non-negative integers with digits in REVERSE order
 *   (least significant digit first). Return their sum as a list in the same format.
 *   2->4->3 (342) + 5->6->4 (465) = 7->0->8 (807)
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   Digit-by-digit addition exactly like on paper. Reverse order is a GIFT: we start at the
 *   least significant digit, which is the head. State to carry along: just `carry` (0 or 1).
 *   Pattern: "simulate elementary arithmetic" + "DUMMY HEAD to build a result list".
 *
 * STEP 2: EDGE CASES
 *   - lists of different length (treat the missing digit as 0)
 *   - final carry creates a new node: 5 + 5 = 10 -> 0->1
 *   - 0 + 0 -> single node 0
 *   - 999...9 + 1 -> long carry chain
 *   - do NOT convert to int/long: lists can have 100 digits (overflow).
 */
public class C03_LC0002_AddTwoNumbers {

    static class ListNode {
        int val;
        ListNode next;
        ListNode(int v) { val = v; }
    }

    // ---------------------------------------------------------------------------------
    // APPROACH 1: Convert to BigInteger, add, convert back
    // ---------------------------------------------------------------------------------
    // Works for any length, but it is "cheating" the point of the problem and allocates.
    // Time : O(n + m)  (BigInteger parse/print is actually superlinear for huge inputs)
    // Space: O(n + m)
    static ListNode viaBigInteger(ListNode a, ListNode b) {
        BigInteger sum = toBig(a).add(toBig(b));
        String s = new StringBuilder(sum.toString()).reverse().toString();
        ListNode dummy = new ListNode(0), cur = dummy;
        for (char c : s.toCharArray()) { cur.next = new ListNode(c - '0'); cur = cur.next; }
        return dummy.next;
    }

    private static BigInteger toBig(ListNode n) {
        StringBuilder sb = new StringBuilder();
        for (; n != null; n = n.next) sb.append(n.val);
        return new BigInteger(sb.reverse().toString());
    }

    // ---------------------------------------------------------------------------------
    // APPROACH 2 (OPTIMAL): Iterative with carry + dummy head
    // ---------------------------------------------------------------------------------
    // Loop while there is a digit OR a carry left - that single condition handles unequal
    // lengths and the final carry node.
    // Time : O(max(n, m))     Space: O(1) extra (output list not counted)
    static ListNode iterative(ListNode a, ListNode b) {
        ListNode dummy = new ListNode(0), tail = dummy;
        int carry = 0;
        while (a != null || b != null || carry != 0) {
            int sum = carry;
            if (a != null) { sum += a.val; a = a.next; }
            if (b != null) { sum += b.val; b = b.next; }
            tail.next = new ListNode(sum % 10);
            tail = tail.next;
            carry = sum / 10;
        }
        return dummy.next;
    }

    // ---------------------------------------------------------------------------------
    // APPROACH 3: Recursive
    // ---------------------------------------------------------------------------------
    // Same logic; the call stack replaces the loop.
    // Time : O(max(n, m))     Space: O(max(n, m)) recursion depth
    static ListNode recursive(ListNode a, ListNode b, int carry) {
        if (a == null && b == null && carry == 0) return null;
        int sum = carry + (a == null ? 0 : a.val) + (b == null ? 0 : b.val);
        ListNode node = new ListNode(sum % 10);
        node.next = recursive(a == null ? null : a.next, b == null ? null : b.next, sum / 10);
        return node;
    }

    /*
     * TIPS & TRICKS
     *  - DUMMY HEAD removes the "is this the first node?" branch. Use it whenever you BUILD a
     *    list (also 21 Merge Two Lists, 23 Merge k Lists, 86 Partition List).
     *  - Loop condition `a != null || b != null || carry != 0` is the whole trick.
     *  - Variants: 445 Add Two Numbers II (digits forward -> use stacks or reverse first),
     *    67 Add Binary, 415 Add Strings, 66 Plus One, 989 Add to Array-Form of Integer.
     */

    static ListNode build(int... d) {
        ListNode dummy = new ListNode(0), c = dummy;
        for (int x : d) { c.next = new ListNode(x); c = c.next; }
        return dummy.next;
    }

    static String str(ListNode n) {
        StringBuilder sb = new StringBuilder();
        for (; n != null; n = n.next) sb.append(n.val);
        return sb.toString();
    }

    public static void main(String[] args) {
        int[][][] cases = {
            {{2, 4, 3}, {5, 6, 4}, {7, 0, 8}},
            {{0}, {0}, {0}},
            {{9, 9, 9, 9, 9, 9, 9}, {9, 9, 9, 9}, {8, 9, 9, 9, 0, 0, 0, 1}},
            {{5}, {5}, {0, 1}},
            {{1, 8}, {0}, {1, 8}}
        };
        for (int[][] c : cases) {
            String exp = str(build(c[2]));
            check("bigInteger", exp, str(viaBigInteger(build(c[0]), build(c[1]))));
            check("iterative", exp, str(iterative(build(c[0]), build(c[1]))));
            check("recursive", exp, str(recursive(build(c[0]), build(c[1]), 0)));
        }
        System.out.println("LC 2: all approaches passed");
    }

    private static void check(String n, String e, String g) {
        if (!e.equals(g)) throw new AssertionError(n + " expected " + e + " got " + g);
    }
}
