"""LC 42 · Trapping Rain Water (Hard)               Java: arrays/LC0042_TrappingRainWater.java

Pattern : two pointers; the side with the smaller max determines the water on that side.
Optimal : O(n) time, O(1) space.
Narrate : min(maxLeft, maxRight) - h per bar -> prefix arrays O(n) space -> two pointers O(1).
Follow-up: 2D (LC 407) -> min-heap BFS from the border.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def trap(height: list[int]) -> int:
    lo, hi = 0, len(height) - 1
    left_max = right_max = water = 0
    while lo < hi:
        if height[lo] < height[hi]:
            left_max = max(left_max, height[lo])
            water += left_max - height[lo]
            lo += 1
        else:
            right_max = max(right_max, height[hi])
            water += right_max - height[hi]
            hi -= 1
    return water


def main() -> None:
    eq(trap([0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1]), 6)
    eq(trap([4, 2, 0, 3, 2, 5]), 9)
    eq(trap([]), 0)


if __name__ == "__main__":
    main()
