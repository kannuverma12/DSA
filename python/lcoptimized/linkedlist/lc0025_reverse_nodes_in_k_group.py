"""LC 25 · Reverse Nodes in k-Group (Hard)         Java: linkedlist/LC0025_ReverseNodesInKGroup.java

Pattern : per group: check k nodes exist, reverse in place, reconnect. A short tail stays as is.
Optimal : O(n) time, O(1) space (iterative - recursion would cost O(n/k) stack).
"""
from __future__ import annotations

from typing import Optional

from lcoptimized.common.check import eq
from lcoptimized.common.nodes import ListNode, list_str


def reverse_k_group(head: Optional[ListNode], k: int) -> Optional[ListNode]:
    dummy = group_prev = ListNode(0, head)
    while True:
        kth = group_prev
        for _ in range(k):
            kth = kth.next
            if kth is None:
                return dummy.next
        group_next = kth.next
        prev, cur = group_next, group_prev.next      # reversed group's tail links onward
        while cur is not group_next:
            cur.next, prev, cur = prev, cur, cur.next
        first = group_prev.next                       # now the group's last node
        group_prev.next = kth
        group_prev = first


def main() -> None:
    eq(list_str(reverse_k_group(ListNode.of(1, 2, 3, 4, 5), 2)), "2->1->4->3->5")
    eq(list_str(reverse_k_group(ListNode.of(1, 2, 3, 4, 5), 3)), "3->2->1->4->5")
    eq(list_str(reverse_k_group(ListNode.of(*range(1, 10)), 4)), "4->3->2->1->8->7->6->5->9")
    eq(list_str(reverse_k_group(ListNode.of(1, 2), 1)), "1->2")


if __name__ == "__main__":
    main()
