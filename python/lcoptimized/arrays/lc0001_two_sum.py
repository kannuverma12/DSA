"""LC 1 · Two Sum (Easy)                            Java: arrays/LC0001_TwoSum.java

Pattern : hash map complement lookup, single pass.
Optimal : O(n) time, O(n) space.
Follow-ups:
  - Sorted input -> two pointers, O(1) space (LC 167).
  - Stream with add()/find() (LC 170): trade off add vs find cost.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def two_sum(nums: list[int], target: int) -> list[int]:
    seen: dict[int, int] = {}
    for i, x in enumerate(nums):
        j = seen.get(target - x)
        if j is not None:
            return [j, i]
        seen[x] = i
    return []


def main() -> None:
    eq(two_sum([2, 7, 11, 15], 9), [0, 1])
    eq(two_sum([3, 3], 6), [0, 1])
    eq(two_sum([1, 2], 7), [])


if __name__ == "__main__":
    main()
