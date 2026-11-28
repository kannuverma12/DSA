"""LC 19 · Remove Nth Node From End (Medium)       Java: linkedlist/LC0019_RemoveNthFromEnd.java

Pattern : dummy head + fast pointer n+1 ahead, one pass. The dummy removes the head special case.
Optimal : O(L) time, O(1) space.
"""
from __future__ import annotations

from typing import Optional

from lcoptimized.common.check import eq
from lcoptimized.common.nodes import ListNode, list_str


def remove_nth_from_end(head: Optional[ListNode], n: int) -> Optional[ListNode]:
    dummy = ListNode(0, head)
    fast = slow = dummy
    for _ in range(n + 1):
        fast = fast.next
    while fast:
        fast, slow = fast.next, slow.next
    slow.next = slow.next.next
    return dummy.next


def main() -> None:
    eq(list_str(remove_nth_from_end(ListNode.of(1, 2, 3, 4, 5), 2)), "1->2->3->5")
    eq(list_str(remove_nth_from_end(ListNode.of(1), 1)), "None")
    eq(list_str(remove_nth_from_end(ListNode.of(1, 2), 2)), "2")


if __name__ == "__main__":
    main()
