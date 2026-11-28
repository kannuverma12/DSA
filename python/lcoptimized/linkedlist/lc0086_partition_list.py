"""LC 86 · Partition List (Medium)                 Java: linkedlist/LC0086_PartitionList.java

Pattern : two dummy-headed lists (less / greater-or-equal), then concatenate. Stable.
Optimal : O(n) time, O(1) space. Cut the second list's tail to avoid a cycle.
"""
from __future__ import annotations

from typing import Optional

from lcoptimized.common.check import eq
from lcoptimized.common.nodes import ListNode, list_str


def partition(head: Optional[ListNode], x: int) -> Optional[ListNode]:
    small_head = small = ListNode()
    big_head = big = ListNode()
    while head:
        if head.val < x:
            small.next = small = head
        else:
            big.next = big = head
        head = head.next
    big.next = None
    small.next = big_head.next
    return small_head.next


def main() -> None:
    eq(list_str(partition(ListNode.of(1, 4, 3, 2, 5, 2), 3)), "1->2->2->4->3->5")
    eq(list_str(partition(ListNode.of(2, 1), 2)), "1->2")


if __name__ == "__main__":
    main()
