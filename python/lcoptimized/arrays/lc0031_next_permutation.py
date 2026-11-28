"""LC 31 · Next Permutation (Medium)                Java: arrays/LC0031_NextPermutation.java

Pattern : rightmost ascent i; swap with the rightmost element > nums[i]; reverse the suffix.
Optimal : O(n) time, O(1) space.
Follow-ups: prove the suffix is non-increasing; previous permutation = flip comparisons;
            k-th permutation -> lc0060 (factorial number system).
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def next_permutation(nums: list[int]) -> None:
    i = len(nums) - 2
    while i >= 0 and nums[i] >= nums[i + 1]:
        i -= 1
    if i >= 0:
        j = len(nums) - 1
        while nums[j] <= nums[i]:
            j -= 1
        nums[i], nums[j] = nums[j], nums[i]
    nums[i + 1:] = reversed(nums[i + 1:])


def main() -> None:
    for before, after in [([1, 2, 3], [1, 3, 2]), ([3, 2, 1], [1, 2, 3]), ([1, 1, 5], [1, 5, 1]),
                          ([1, 5, 8, 4, 7, 6, 5, 3, 1], [1, 5, 8, 5, 1, 3, 4, 6, 7])]:
        next_permutation(before)
        eq(before, after)


if __name__ == "__main__":
    main()
