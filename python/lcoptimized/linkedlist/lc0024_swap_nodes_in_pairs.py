"""LC 24 · Swap Nodes in Pairs (Medium)            Java: linkedlist/LC0024_SwapNodesInPairs.java

Pattern : dummy head; for each pair (a, b) after prev: prev -> b -> a -> rest.
Optimal : O(n) time, O(1) space. (k-group reversal with k = 2, see lc0025.)
"""
from __future__ import annotations

from typing import Optional

from lcoptimized.common.check import eq
from lcoptimized.common.nodes import ListNode, list_str


def swap_pairs(head: Optional[ListNode]) -> Optional[ListNode]:
    dummy = prev = ListNode(0, head)
    while prev.next and prev.next.next:
        a, b = prev.next, prev.next.next
        a.next, b.next, prev.next = b.next, a, b
        prev = a
    return dummy.next


def main() -> None:
    eq(list_str(swap_pairs(ListNode.of(1, 2, 4, 6))), "2->1->6->4")
    eq(list_str(swap_pairs(ListNode.of(1, 2, 3))), "2->1->3")
    eq(list_str(swap_pairs(None)), "None")


if __name__ == "__main__":
    main()
