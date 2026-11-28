"""LC 560 · Subarray Sum Equals K (Medium)          Java: arrays/LC0560_SubarraySumEqualsK.java

Pattern : prefix sum + count of earlier prefix sums equal to prefix - k. Works with negatives.
Optimal : O(n) time, O(n) space.
Follow-ups: non-negative -> sliding window O(1) space; divisible by k (LC 974) -> key by
            prefix % k (Python's % is already non-negative); 2D (LC 1074).
"""
from __future__ import annotations

from collections import Counter

from lcoptimized.common.check import eq


def subarray_sum(nums: list[int], k: int) -> int:
    count = Counter({0: 1})
    prefix = res = 0
    for x in nums:
        prefix += x
        res += count[prefix - k]
        count[prefix] += 1
    return res


def main() -> None:
    eq(subarray_sum([1, 1, 1], 2), 2)
    eq(subarray_sum([10, 2, -2, -20, 10], -10), 3)
    eq(subarray_sum([1, -1, 0], 0), 3)


if __name__ == "__main__":
    main()
