"""LC 55 · Jump Game + LC 45 · Jump Game II         Java: arrays/LC0055_JumpGame.java

Pattern : greedy reach; LC 45 is implicit BFS by levels (one level = one jump).
Optimal : O(n) time, O(1) space for both.
"""
from __future__ import annotations

from lcoptimized.common.check import eq, is_true


def can_jump(nums: list[int]) -> bool:
    reach = 0
    for i, x in enumerate(nums):
        if i > reach:
            return False
        reach = max(reach, i + x)
        if reach >= len(nums) - 1:
            return True
    return True


def jump(nums: list[int]) -> int:
    jumps = level_end = farthest = 0
    for i in range(len(nums) - 1):
        farthest = max(farthest, i + nums[i])
        if i == level_end:
            jumps += 1
            level_end = farthest
    return jumps


def main() -> None:
    is_true(can_jump([2, 3, 1, 1, 4]))
    is_true(not can_jump([3, 2, 1, 0, 4]))
    is_true(can_jump([0]))
    eq(jump([2, 3, 1, 1, 4]), 2)
    eq(jump([0]), 0)


if __name__ == "__main__":
    main()
