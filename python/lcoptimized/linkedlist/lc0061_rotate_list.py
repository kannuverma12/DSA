"""LC 61 · Rotate List (Medium)                    Java: linkedlist/LC0061_RotateList.java

Pattern : measure length and tail, close into a ring, cut at len - k % len.
Optimal : O(n) time, O(1) space - independent of k (k can be 2 * 10^9).
"""
from __future__ import annotations

from typing import Optional

from lcoptimized.common.check import eq
from lcoptimized.common.nodes import ListNode, list_str


def rotate_right(head: Optional[ListNode], k: int) -> Optional[ListNode]:
    if not head or not head.next:
        return head
    length, tail = 1, head
    while tail.next:
        tail, length = tail.next, length + 1
    k %= length
    if k == 0:
        return head
    new_tail = head
    for _ in range(length - k - 1):
        new_tail = new_tail.next
    new_head = new_tail.next
    new_tail.next = None
    tail.next = head
    return new_head


def main() -> None:
    eq(list_str(rotate_right(ListNode.of(1, 2, 3, 4, 5), 2)), "4->5->1->2->3")
    eq(list_str(rotate_right(ListNode.of(0, 1, 2), 4)), "2->0->1")
    eq(list_str(rotate_right(ListNode.of(1, 2), 2_000_000_000)), "1->2")


if __name__ == "__main__":
    main()
