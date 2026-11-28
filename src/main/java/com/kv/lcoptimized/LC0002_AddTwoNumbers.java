package com.kv.lcoptimized;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * LC 2 · Add Two Numbers (Medium)                         [was: lc/medium/L56_AddTwoNumbersLinkedList]
 *
 * Pattern : dummy head + carry; loop while either list or the carry remains.
 * Optimal : O(max(m, n)) time, O(1) extra.
 * Changed : folding `carry` into the loop condition removes the trailing special case.
 *
 * L6/L7 follow-up: digits stored most-significant first (LC 445) without reversing input ->
 * two stacks, or recurse after padding the shorter list.
 */
public class LC0002_AddTwoNumbers {

    public static ListNode addTwoNumbers(ListNode a, ListNode b) {
        ListNode dummy = new ListNode(0);
        ListNode tail = dummy;
        int carry = 0;
        while (a != null || b != null || carry != 0) {
            int sum = carry;
            if (a != null) {
                sum += a.val;
                a = a.next;
            }
            if (b != null) {
                sum += b.val;
                b = b.next;
            }
            tail.next = new ListNode(sum % 10);
            tail = tail.next;
            carry = sum / 10;
        }
        return dummy.next;
    }

    /**
     * Follow-up (LC 445): digits are most-significant first and the input lists may not be reversed.
     * Addition has to start at the least-significant digit, which is the END of each list, so push
     * every digit on a stack (pop = walk the list backwards). Then add exactly as above, but build
     * the result by PREPENDING nodes, since we produce digits from least to most significant.
     * O(m + n) time, O(m + n) space for the stacks.
     */
    public static ListNode addTwoNumbersMsdFirst(ListNode a, ListNode b) {
        Deque<Integer> sa = new ArrayDeque<>();
        Deque<Integer> sb = new ArrayDeque<>();
        for (; a != null; a = a.next) {
            sa.push(a.val);
        }
        for (; b != null; b = b.next) {
            sb.push(b.val);
        }
        ListNode head = null;
        int carry = 0;
        while (!sa.isEmpty() || !sb.isEmpty() || carry != 0) {
            int sum = carry;
            if (!sa.isEmpty()) {
                sum += sa.pop();
            }
            if (!sb.isEmpty()) {
                sum += sb.pop();
            }
            head = new ListNode(sum % 10, head); // prepend
            carry = sum / 10;
        }
        return head;
    }

    public static void main(String[] args) {
        Check.eq(String.valueOf(addTwoNumbers(ListNode.of(2, 4, 3), ListNode.of(5, 6, 4))), "7->0->8");
        Check.eq(String.valueOf(addTwoNumbers(ListNode.of(9, 9, 9), ListNode.of(1))), "0->0->0->1");
        Check.eq(String.valueOf(addTwoNumbersMsdFirst(ListNode.of(7, 2, 4, 3), ListNode.of(5, 6, 4))), "7->8->0->7");
        Check.eq(String.valueOf(addTwoNumbersMsdFirst(ListNode.of(9, 9, 9), ListNode.of(1))), "1->0->0->0");
    }
}
