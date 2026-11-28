"""LC 152 · Maximum Product Subarray (Medium)       Java: arrays/LC0152_MaximumProductSubarray.java

Pattern : Kadane variant tracking both max and min product ending here (a negative swaps them).
Optimal : O(n) time, O(1) space.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def max_product(nums: list[int]) -> int:
    hi = lo = best = nums[0]
    for x in nums[1:]:
        if x < 0:
            hi, lo = lo, hi
        hi = max(x, hi * x)
        lo = min(x, lo * x)
        best = max(best, hi)
    return best


def main() -> None:
    eq(max_product([2, 3, -2, 4]), 6)
    eq(max_product([-2, 0, -1]), 0)
    eq(max_product([1, -2, -3, 0, 7, -8, -2]), 112)
    eq(max_product([-2]), -2)


if __name__ == "__main__":
    main()
