"""LC 92 · Reverse Linked List II + LC 206 · Reverse Linked List
                                                  Java: linkedlist/LC0092_ReverseLinkedListII.java

Pattern : dummy head; walk to the node before `left`, then repeatedly move the node after
          `start` to the front of the sublist ("head insertion"). One pass, O(1) space.
Python  : careful with multi-assignment order when relinking - `a.next, b = ...` evaluates the
          right side first, then assigns left to right.
"""
from __future__ import annotations

from typing import Optional

from lcoptimized.common.check import eq
from lcoptimized.common.nodes import ListNode, list_str


def reverse_between(head: Optional[ListNode], left: int, right: int) -> Optional[ListNode]:
    dummy = before = ListNode(0, head)
    for _ in range(left - 1):
        before = before.next
    start = before.next                      # ends up as the tail of the reversed part
    for _ in range(right - left):
        moved = start.next
        start.next = moved.next
        moved.next = before.next
        before.next = moved
    return dummy.next


def reverse_list(head: Optional[ListNode]) -> Optional[ListNode]:
    prev = None
    while head:
        head.next, prev, head = prev, head, head.next
    return prev


def main() -> None:
    eq(list_str(reverse_between(ListNode.of(1, 2, 3, 4, 5), 2, 4)), "1->4->3->2->5")
    eq(list_str(reverse_between(ListNode.of(3, 5), 1, 2)), "5->3")
    eq(list_str(reverse_between(ListNode.of(5), 1, 1)), "5")
    eq(list_str(reverse_list(ListNode.of(1, 2, 3))), "3->2->1")


if __name__ == "__main__":
    main()
