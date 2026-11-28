"""LC 1167 · Minimum Cost to Connect Sticks / connect n ropes   Java: heap/LC1167_ConnectRopes.java

Pattern : Huffman - always merge the two cheapest (exchange argument).
Optimal : O(n log n). heapify is O(n); heapreplace pops + pushes in one sift.
"""
from __future__ import annotations

import heapq

from lcoptimized.common.check import eq


def connect_sticks(sticks: list[int]) -> int:
    heap = sticks[:]
    heapq.heapify(heap)
    cost = 0
    while len(heap) > 1:
        merged = heapq.heappop(heap) + heap[0]
        heapq.heapreplace(heap, merged)
        cost += merged
    return cost


def main() -> None:
    eq(connect_sticks([4, 3, 2, 6]), 29)
    eq(connect_sticks([1, 8, 3, 5]), 30)
    eq(connect_sticks([5]), 0)


if __name__ == "__main__":
    main()
