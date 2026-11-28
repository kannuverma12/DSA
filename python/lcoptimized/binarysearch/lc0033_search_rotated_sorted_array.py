"""LC 33 · Search in Rotated Sorted Array + LC 153 · Find Minimum
                                                  Java: binarysearch/LC0033_SearchRotatedSortedArray.java

Pattern : one half around mid is always sorted - check whether target lies in it.
Optimal : O(log n) time, O(1) space.
Follow-ups: duplicates (LC 81) -> when nums[lo]==nums[mid]==nums[hi], shrink both ends (O(n)
            worst case, unavoidable); minimum -> compare with nums[hi], not nums[lo].
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def search(nums: list[int], target: int) -> int:
    lo, hi = 0, len(nums) - 1
    while lo <= hi:
        mid = (lo + hi) // 2
        if nums[mid] == target:
            return mid
        if nums[lo] <= nums[mid]:                    # left half sorted
            if nums[lo] <= target < nums[mid]:
                hi = mid - 1
            else:
                lo = mid + 1
        else:                                        # right half sorted
            if nums[mid] < target <= nums[hi]:
                lo = mid + 1
            else:
                hi = mid - 1
    return -1


def find_min(nums: list[int]) -> int:
    lo, hi = 0, len(nums) - 1
    while lo < hi:
        mid = (lo + hi) // 2
        if nums[mid] > nums[hi]:
            lo = mid + 1
        else:
            hi = mid
    return nums[lo]


def main() -> None:
    a = [4, 5, 6, 7, 0, 1, 2]
    eq(search(a, 0), 4)
    eq(search(a, 7), 3)
    eq(search(a, 3), -1)
    eq(search([1], 0), -1)
    eq(find_min(a), 0)
    eq(find_min([11, 13, 15, 17]), 11)


if __name__ == "__main__":
    main()
