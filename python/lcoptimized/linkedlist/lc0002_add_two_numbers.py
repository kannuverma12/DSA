"""LC 2 · Add Two Numbers (Medium)                 Java: linkedlist/LC0002_AddTwoNumbers.java

Pattern : dummy head + carry; loop while either list OR the carry remains.
Optimal : O(max(m, n)) time, O(1) extra.
Follow-up: most-significant digit first (LC 445) -> two stacks.
"""
from __future__ import annotations

from typing import Optional

from lcoptimized.common.check import eq
from lcoptimized.common.nodes import ListNode, list_str


def add_two_numbers(a: Optional[ListNode], b: Optional[ListNode]) -> Optional[ListNode]:
    dummy = tail = ListNode()
    carry = 0
    while a or b or carry:
        total = carry
        if a:
            total, a = total + a.val, a.next
        if b:
            total, b = total + b.val, b.next
        carry, digit = divmod(total, 10)
        tail.next = ListNode(digit)
        tail = tail.next
    return dummy.next


def main() -> None:
    eq(list_str(add_two_numbers(ListNode.of(2, 4, 3), ListNode.of(5, 6, 4))), "7->0->8")
    eq(list_str(add_two_numbers(ListNode.of(9, 9, 9), ListNode.of(1))), "0->0->0->1")


if __name__ == "__main__":
    main()
