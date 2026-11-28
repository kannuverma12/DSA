"""LC 1721 · Swapping Nodes in a Linked List (Medium)   Java: linkedlist/LC1721_SwapKthNodes.java

Swap the k-th node from the start with the k-th from the end.
A) Swap values, one pass: `second` starts when `first` reaches node k and lags by k-1.
B) Swap NODES (if the interviewer insists): handle the adjacent case and first == second.
Optimal : O(n) time, O(1) space.
"""
from __future__ import annotations

from typing import Optional

from lcoptimized.common.check import eq
from lcoptimized.common.nodes import ListNode, list_str


def swap_values(head: ListNode, k: int) -> ListNode:
    first = head
    for _ in range(k - 1):
        first = first.next
    second, p = head, first
    while p.next:
        p, second = p.next, second.next
    first.val, second.val = second.val, first.val
    return head


def swap_nodes(head: Optional[ListNode], k: int) -> Optional[ListNode]:
    n, p = 0, head
    while p:
        n, p = n + 1, p.next
    i, j = sorted((k, n - k + 1))
    if i == j:
        return head
    dummy = ListNode(0, head)
    prev_a = dummy
    for _ in range(i - 1):
        prev_a = prev_a.next
    prev_b = dummy
    for _ in range(j - 1):
        prev_b = prev_b.next
    a, b = prev_a.next, prev_b.next
    if a.next is b:                                  # adjacent: prev_a -> b -> a -> rest
        a.next, b.next, prev_a.next = b.next, a, b
    else:
        a.next, b.next = b.next, a.next
        prev_a.next, prev_b.next = b, a
    return dummy.next


def main() -> None:
    eq(list_str(swap_values(ListNode.of(1, 2, 3, 4, 5), 2)), "1->4->3->2->5")
    eq(list_str(swap_nodes(ListNode.of(1, 2, 3, 4, 5), 2)), "1->4->3->2->5")
    eq(list_str(swap_nodes(ListNode.of(1, 2, 3, 4), 2)), "1->3->2->4")
    eq(list_str(swap_nodes(ListNode.of(1, 2), 1)), "2->1")
    eq(list_str(swap_nodes(ListNode.of(1, 2, 3), 2)), "1->2->3")
    eq(list_str(swap_nodes(ListNode.of(7, 9, 6, 6, 7, 8, 3, 0, 9, 5), 5)), "7->9->6->6->8->7->3->0->9->5")


if __name__ == "__main__":
    main()
