"""LC 148 · Sort List (Medium)                     Java: linkedlist/LC0148_SortList.java

Pattern : bottom-up merge sort - merge runs of size 1, 2, 4, ... by splitting and re-linking.
Optimal : O(n log n) time, O(1) extra (no recursion). Top-down with slow/fast split is fine to
          present first; this is the "constant space" follow-up.
"""
from __future__ import annotations

from typing import Optional

from lcoptimized.common.check import eq
from lcoptimized.common.nodes import ListNode, list_str


def _split(head: Optional[ListNode], size: int) -> Optional[ListNode]:
    """Cuts after `size` nodes; returns the remainder."""
    for _ in range(size - 1):
        if not head:
            return None
        head = head.next
    if not head:
        return None
    rest, head.next = head.next, None
    return rest


def _merge_into(tail: ListNode, a: Optional[ListNode], b: Optional[ListNode]) -> ListNode:
    """Appends merge(a, b) after tail; returns the new tail."""
    while a and b:
        if a.val <= b.val:
            tail.next, a = a, a.next
        else:
            tail.next, b = b, b.next
        tail = tail.next
    tail.next = a or b
    while tail.next:
        tail = tail.next
    return tail


def sort_list(head: Optional[ListNode]) -> Optional[ListNode]:
    n, p = 0, head
    while p:
        n, p = n + 1, p.next
    dummy = ListNode(0, head)
    size = 1
    while size < n:
        prev, cur = dummy, dummy.next
        while cur:
            left = cur
            right = _split(left, size)
            cur = _split(right, size)
            prev = _merge_into(prev, left, right)
        size *= 2
    return dummy.next


def main() -> None:
    eq(list_str(sort_list(ListNode.of(4, 2, 1, 3))), "1->2->3->4")
    eq(list_str(sort_list(ListNode.of(-1, 5, 3, 4, 0))), "-1->0->3->4->5")
    eq(list_str(sort_list(ListNode.of(2, 3, 4, 3, 4, 5))), "2->3->3->4->4->5")
    eq(list_str(sort_list(None)), "None")


if __name__ == "__main__":
    main()
