"""LC 21 · Merge Two Sorted Lists (Easy)           Java: linkedlist/LC0021_MergeTwoSortedLists.java

Pattern : dummy head; splice the smaller node; attach the leftover tail. `<=` keeps it stable.
Optimal : O(m + n) time, O(1) space (re-links nodes).
"""
from __future__ import annotations

from typing import Optional

from lcoptimized.common.check import eq
from lcoptimized.common.nodes import ListNode, list_str


def merge_two_lists(a: Optional[ListNode], b: Optional[ListNode]) -> Optional[ListNode]:
    dummy = tail = ListNode()
    while a and b:
        if a.val <= b.val:
            tail.next, a = a, a.next
        else:
            tail.next, b = b, b.next
        tail = tail.next
    tail.next = a or b
    return dummy.next


def main() -> None:
    eq(list_str(merge_two_lists(ListNode.of(1, 2, 4, 6), ListNode.of(3, 5, 7, 9))), "1->2->3->4->5->6->7->9")
    eq(list_str(merge_two_lists(None, ListNode.of(0))), "0")


if __name__ == "__main__":
    main()
