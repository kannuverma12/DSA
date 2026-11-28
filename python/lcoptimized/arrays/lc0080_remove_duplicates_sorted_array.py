"""LC 26 / LC 80 · Remove Duplicates from Sorted Array (keep at most k)
                                                  Java: arrays/LC0080_RemoveDuplicatesSortedArray.java

Pattern : write pointer compares with the element k slots behind it. k=1 is LC 26, k=2 is LC 80.
Optimal : O(n) time, O(1) space.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def remove_duplicates(nums: list[int], k: int) -> int:
    write = 0
    for x in nums:
        if write < k or nums[write - k] != x:
            nums[write] = x
            write += 1
    return write


def main() -> None:
    a = [1, 1, 1, 2, 2, 3]
    eq(a[:remove_duplicates(a, 2)], [1, 1, 2, 2, 3])
    b = [0, 0, 1, 1, 1, 2, 2, 3, 3, 4]
    eq(b[:remove_duplicates(b, 1)], [0, 1, 2, 3, 4])


if __name__ == "__main__":
    main()
