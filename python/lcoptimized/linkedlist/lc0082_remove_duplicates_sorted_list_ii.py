"""LC 82 · Remove Duplicates from Sorted List II + LC 83 (keep one copy)
                                                  Java: linkedlist/LC0082_RemoveDuplicatesSortedListII.java

Pattern : dummy head; when a run of equal values starts after prev, skip the whole run.
Optimal : O(n) time, O(1) space.
"""
from __future__ import annotations

from typing import Optional

from lcoptimized.common.check import eq
from lcoptimized.common.nodes import ListNode, list_str


def delete_duplicates(head: Optional[ListNode]) -> Optional[ListNode]:
    dummy = prev = ListNode(0, head)
    while prev.next:
        cur = prev.next
        if cur.next and cur.next.val == cur.val:
            dup = cur.val
            while cur and cur.val == dup:
                cur = cur.next
            prev.next = cur
        else:
            prev = cur
    return dummy.next


def delete_duplicates_keep_one(head: Optional[ListNode]) -> Optional[ListNode]:
    p = head
    while p and p.next:
        if p.val == p.next.val:
            p.next = p.next.next
        else:
            p = p.next
    return head


def main() -> None:
    eq(list_str(delete_duplicates(ListNode.of(1, 2, 3, 3, 4, 4, 5))), "1->2->5")
    eq(list_str(delete_duplicates(ListNode.of(1, 1, 1, 2, 3))), "2->3")
    eq(list_str(delete_duplicates(ListNode.of(1, 1))), "None")
    eq(list_str(delete_duplicates_keep_one(ListNode.of(1, 1, 2, 3, 3))), "1->2->3")


if __name__ == "__main__":
    main()
