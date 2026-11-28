"""LC 16 · 3Sum Closest (Medium)                    Java: arrays/LC0016_ThreeSumClosest.java

Pattern : sort + two pointers, track best |sum - target|.
Optimal : O(n^2) time, O(1) extra.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def three_sum_closest(nums: list[int], target: int) -> int:
    a = sorted(nums)
    best = a[0] + a[1] + a[2]
    for i in range(len(a) - 2):
        if i and a[i] == a[i - 1]:
            continue
        lo, hi = i + 1, len(a) - 1
        while lo < hi:
            s = a[i] + a[lo] + a[hi]
            if abs(s - target) < abs(best - target):
                best = s
            if s == target:
                return s
            if s < target:
                lo += 1
            else:
                hi -= 1
    return best


def main() -> None:
    eq(three_sum_closest([-1, 2, 1, -4], 1), 2)
    eq(three_sum_closest([0, 0, 0], 1), 0)


if __name__ == "__main__":
    main()
