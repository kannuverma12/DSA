"""LC 53 · Maximum Subarray (Medium)                Java: arrays/LC0053_MaximumSubarray.java

Pattern : Kadane - best ending here = max(x, best_ending_here + x).
Optimal : O(n) time, O(1) space. Handles all-negative input.
Follow-ups: return indices (below); circular (LC 918): max(kadane, total - min_kadane);
            divide & conquer -> segment tree for range queries.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def max_sub_array(nums: list[int]) -> int:
    best = cur = nums[0]
    for x in nums[1:]:
        cur = max(x, cur + x)
        best = max(best, cur)
    return best


def max_sub_array_with_range(nums: list[int]) -> tuple[int, int, int]:
    """Returns (sum, start, end)."""
    best, best_start, best_end = nums[0], 0, 0
    cur, cur_start = nums[0], 0
    for i in range(1, len(nums)):
        if cur < 0:
            cur, cur_start = nums[i], i
        else:
            cur += nums[i]
        if cur > best:
            best, best_start, best_end = cur, cur_start, i
    return best, best_start, best_end


def main() -> None:
    eq(max_sub_array([-2, 1, -3, 4, -1, 2, 1, -5, 4]), 6)
    eq(max_sub_array([-3, -1, -2]), -1)
    eq(max_sub_array_with_range([-2, -3, 4, -1, -2, 1, 5, -3]), (7, 2, 6))


if __name__ == "__main__":
    main()
