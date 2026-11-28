"""LC 27 · Remove Element (Easy)                    Java: arrays/LC0027_RemoveElement.java

Pattern : read/write pointers (stable), or swap-with-tail (fewer writes, unstable).
Optimal : O(n) time, O(1) space.
Python  : in real code `nums[:] = [x for x in nums if x != val]` - but that's O(n) extra
          space, and interviewers want the in-place version.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def remove_element(nums: list[int], val: int) -> int:
    write = 0
    for x in nums:
        if x != val:
            nums[write] = x
            write += 1
    return write


def remove_element_few_writes(nums: list[int], val: int) -> int:
    i, n = 0, len(nums)
    while i < n:
        if nums[i] == val:
            n -= 1
            nums[i] = nums[n]
        else:
            i += 1
    return n


def main() -> None:
    eq(remove_element([3, 2, 2, 3], 3), 2)
    eq(remove_element_few_writes([0, 1, 2, 2, 3, 0, 4, 2], 2), 5)


if __name__ == "__main__":
    main()
