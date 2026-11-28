"""LC 41 · First Missing Positive (Hard)            Java: arrays/LC0041_FirstMissingPositive.java

Pattern : cyclic sort - put value v at index v-1.
Optimal : O(n) time (each swap fixes one slot), O(1) space.
Python  : careful with tuple-swap order: `nums[i], nums[nums[i]-1] = ...` evaluates the
          left targets left-to-right AFTER computing the right side, so nums[i] changes before
          the second index is computed. Swap via a saved index instead (done below).
Follow-ups: read-only input -> O(n) bitset; too big for memory -> binary search on the answer
            counting values <= mid per pass.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def first_missing_positive(nums: list[int]) -> int:
    n = len(nums)
    for i in range(n):
        while 1 <= nums[i] <= n and nums[nums[i] - 1] != nums[i]:
            t = nums[i] - 1
            nums[i], nums[t] = nums[t], nums[i]
    for i, v in enumerate(nums):
        if v != i + 1:
            return i + 1
    return n + 1


def main() -> None:
    eq(first_missing_positive([1, 2, 0]), 3)
    eq(first_missing_positive([3, 4, -1, 1]), 2)
    eq(first_missing_positive([7, 8, 9, 11, 12]), 1)
    eq(first_missing_positive([1, 1]), 2)
    eq(first_missing_positive([]), 1)


if __name__ == "__main__":
    main()
