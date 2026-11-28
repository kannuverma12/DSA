"""LC 75 · Sort Colors (Medium)                     Java: arrays/LC0075_SortColors.java

Pattern : Dutch National Flag 3-way partition, one pass.
Invariant: [0,lo) = 0, [lo,mid) = 1, (hi,end] = 2, [mid,hi] unknown.
Optimal : O(n) one pass, O(1) space.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def sort_colors(nums: list[int]) -> None:
    lo = mid = 0
    hi = len(nums) - 1
    while mid <= hi:
        if nums[mid] == 0:
            nums[lo], nums[mid] = nums[mid], nums[lo]
            lo += 1
            mid += 1
        elif nums[mid] == 2:
            nums[mid], nums[hi] = nums[hi], nums[mid]
            hi -= 1                     # don't advance mid: the swapped-in value is unexamined
        else:
            mid += 1


def main() -> None:
    a = [2, 0, 2, 1, 1, 0]
    sort_colors(a)
    eq(a, [0, 0, 1, 1, 2, 2])
    b = [1, 0, 0, 2, 1, 1, 0, 0, 2, 2]
    sort_colors(b)
    eq(b, sorted(b))


if __name__ == "__main__":
    main()
