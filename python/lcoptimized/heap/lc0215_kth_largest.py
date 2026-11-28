"""LC 215 · Kth Largest Element + k smallest elements   Java: heap/LC0215_KthLargest.java

A) Size-k min-heap: O(n log k), O(k). Best for streams. (heapq.nlargest(k, nums)[-1] does this.)
B) Quickselect with a RANDOM pivot and 3-way partition: O(n) expected, O(1) extra. The 3-way
   split stays linear on inputs full of duplicates; a fixed last-element pivot is O(n^2) on
   sorted input.
Python  : heapq is a min-heap only. For a max-heap push negated values (k smallest below).
Follow-ups: worst-case O(n) -> median of medians; distributed top-k -> per-shard heaps + merge.
"""
from __future__ import annotations

import heapq
import random

from lcoptimized.common.check import eq


def find_kth_largest_heap(nums: list[int], k: int) -> int:
    heap = nums[:k]
    heapq.heapify(heap)
    for x in nums[k:]:
        if x > heap[0]:
            heapq.heapreplace(heap, x)
    return heap[0]


def find_kth_largest(nums: list[int], k: int) -> int:
    a = nums[:]
    target = len(a) - k                              # index in ascending order
    lo, hi = 0, len(a) - 1
    while True:
        pivot = a[random.randint(lo, hi)]
        lt, i, gt = lo, lo, hi                       # [lo,lt) < p, [lt,i) == p, (gt,hi] > p
        while i <= gt:
            if a[i] < pivot:
                a[lt], a[i] = a[i], a[lt]
                lt += 1
                i += 1
            elif a[i] > pivot:
                a[i], a[gt] = a[gt], a[i]
                gt -= 1
            else:
                i += 1
        if target < lt:
            hi = lt - 1
        elif target > gt:
            lo = gt + 1
        else:
            return pivot


def smallest_k(nums: list[int], k: int) -> list[int]:
    if k <= 0:
        return []
    heap = [-x for x in nums[:k]]                    # max-heap via negation
    heapq.heapify(heap)
    for x in nums[k:]:
        if -x > heap[0]:
            heapq.heapreplace(heap, -x)
    return [-x for x in heap]


def main() -> None:
    eq(find_kth_largest([3, 2, 1, 5, 6, 4], 2), 5)
    eq(find_kth_largest([3, 2, 3, 1, 2, 4, 5, 5, 6], 4), 4)
    eq(find_kth_largest_heap([3, 2, 3, 1, 2, 4, 5, 5, 6], 4), 4)
    eq(find_kth_largest(list(range(200_000)), 1), 199_999)
    eq(find_kth_largest([0] * 200_000, 100_000), 0)
    eq(sorted(smallest_k([1, 5, 8, 9, 6, 7, 3, 4, 2, 0], 5)), [0, 1, 2, 3, 4])


if __name__ == "__main__":
    main()
