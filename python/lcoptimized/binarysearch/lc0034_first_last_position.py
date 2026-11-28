"""LC 34 · First and Last Position + LC 35 · Search Insert Position
                                                  Java: binarysearch/LC0034_FirstLastPosition.java

Pattern : one lower_bound primitive: first index i with nums[i] >= target, in [0, n].
          first = lb(t), last = lb(t + 1) - 1, insert position = lb(t).
Optimal : O(log n).
Python  : bisect.bisect_left IS lower_bound and bisect_right is upper_bound - use them in
          interviews, but be able to write the loop (shown) when asked.
"""
from __future__ import annotations

from bisect import bisect_left, bisect_right

from lcoptimized.common.check import eq


def lower_bound(nums: list[int], target: int) -> int:
    lo, hi = 0, len(nums)                # half-open [lo, hi)
    while lo < hi:
        mid = (lo + hi) // 2
        if nums[mid] < target:
            lo = mid + 1
        else:
            hi = mid
    return lo


def search_range(nums: list[int], target: int) -> list[int]:
    first = lower_bound(nums, target)
    if first == len(nums) or nums[first] != target:
        return [-1, -1]
    return [first, lower_bound(nums, target + 1) - 1]


def search_range_bisect(nums: list[int], target: int) -> list[int]:
    lo, hi = bisect_left(nums, target), bisect_right(nums, target)
    return [lo, hi - 1] if lo < hi else [-1, -1]


def search_insert(nums: list[int], target: int) -> int:
    return lower_bound(nums, target)


def main() -> None:
    for fn in (search_range, search_range_bisect):
        eq(fn([5, 7, 7, 8, 8, 10], 8), [3, 4])
        eq(fn([5, 7, 7, 8, 8, 10], 6), [-1, -1])
        eq(fn([], 0), [-1, -1])
    eq(search_insert([1, 3, 5, 6], 5), 2)
    eq(search_insert([1, 3, 5, 6], 2), 1)
    eq(search_insert([1, 3, 5, 6], 7), 4)


if __name__ == "__main__":
    main()
