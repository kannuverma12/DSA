"""LC 147 · Insertion Sort List (Medium)           Java: linkedlist/LC0147_InsertionSortList.java

Pattern : dummy-headed sorted list; insert each node after the last node < it.
Complexity: O(n^2) worst, O(n) on sorted input via the "append to tail" fast path.
For real sorting use lc0148.
"""
from __future__ import annotations

from typing import Optional

from lcoptimized.common.check import eq
from lcoptimized.common.nodes import ListNode, list_str


def insertion_sort_list(head: Optional[ListNode]) -> Optional[ListNode]:
    dummy = tail = ListNode(float("-inf"))
    cur = head
    while cur:
        nxt = cur.next
        if cur.val >= tail.val:
            tail.next = tail = cur
        else:
            p = dummy
            while p.next.val <= cur.val:
                p = p.next
            cur.next, p.next = p.next, cur
        cur = nxt
    tail.next = None
    return dummy.next


def main() -> None:
    eq(list_str(insertion_sort_list(ListNode.of(4, 2, 1, 3))), "1->2->3->4")
    eq(list_str(insertion_sort_list(ListNode.of(-1, 5, 3, 4, 0))), "-1->0->3->4->5")
    eq(list_str(insertion_sort_list(ListNode.of(2, 3, 4, 3, 4, 5))), "2->3->3->4->4->5")


if __name__ == "__main__":
    main()
