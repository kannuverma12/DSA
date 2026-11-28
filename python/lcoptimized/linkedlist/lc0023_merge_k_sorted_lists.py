"""LC 23 · Merge k Sorted Lists (Hard)             Java: linkedlist/LC0023_MergeKSortedLists.java

A) Min-heap of list heads: O(N log k) time, O(k) space.
B) Pairwise divide & conquer: O(N log k) time, O(1) extra, reuses merge_two_lists.
Python  : heapq compares tuples element-wise, and ListNode isn't orderable - push
          (val, index, node) so ties never compare nodes.
Follow-ups: lists on k machines -> external k-way merge with buffered readers.
"""
from __future__ import annotations

import heapq
from typing import Optional

from lcoptimized.common.check import eq
from lcoptimized.common.nodes import ListNode, list_str
from lcoptimized.linkedlist.lc0021_merge_two_sorted_lists import merge_two_lists


def merge_k_lists_heap(lists: list[Optional[ListNode]]) -> Optional[ListNode]:
    heap = [(node.val, i, node) for i, node in enumerate(lists) if node]
    heapq.heapify(heap)
    dummy = tail = ListNode()
    while heap:
        _, i, node = heapq.heappop(heap)
        tail.next = tail = node
        if node.next:
            heapq.heappush(heap, (node.next.val, i, node.next))
    return dummy.next


def merge_k_lists(lists: list[Optional[ListNode]]) -> Optional[ListNode]:
    if not lists:
        return None
    step = 1
    while step < len(lists):
        for i in range(0, len(lists) - step, 2 * step):
            lists[i] = merge_two_lists(lists[i], lists[i + step])
        step *= 2
    return lists[0]


def main() -> None:
    eq(list_str(merge_k_lists_heap([ListNode.of(1, 4, 5), ListNode.of(1, 3, 4), ListNode.of(2, 6)])),
       "1->1->2->3->4->4->5->6")
    eq(list_str(merge_k_lists([ListNode.of(1, 4, 5), ListNode.of(1, 3, 4), ListNode.of(2, 6)])),
       "1->1->2->3->4->4->5->6")
    eq(list_str(merge_k_lists([None])), "None")
    eq(list_str(merge_k_lists([])), "None")


if __name__ == "__main__":
    main()
