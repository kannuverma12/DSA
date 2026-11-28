"""LC 15 · 3Sum (Medium)                            Java: arrays/LC0015_ThreeSum.java

Pattern : sort + fix one element + two pointers; skip duplicates at every level.
Optimal : O(n^2) time, O(1) extra (ignoring sort/output).
Follow-ups: generalise to k-sum (lc0018); 3SUM is conjectured to have no O(n^(2-e)) algorithm.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def three_sum(nums: list[int]) -> list[list[int]]:
    a = sorted(nums)
    n = len(a)
    res = []
    for i in range(n - 2):
        if a[i] > 0:
            break                       # smallest of the triple is positive: no zero sum
        if i and a[i] == a[i - 1]:
            continue
        lo, hi = i + 1, n - 1
        while lo < hi:
            s = a[i] + a[lo] + a[hi]
            if s < 0:
                lo += 1
            elif s > 0:
                hi -= 1
            else:
                res.append([a[i], a[lo], a[hi]])
                while lo < hi and a[lo] == a[lo + 1]:
                    lo += 1
                while lo < hi and a[hi] == a[hi - 1]:
                    hi -= 1
                lo, hi = lo + 1, hi - 1
    return res


def main() -> None:
    eq(three_sum([-1, 0, 1, 2, -1, -4]), [[-1, -1, 2], [-1, 0, 1]])
    eq(three_sum([0, 0, 0, 0]), [[0, 0, 0]])
    eq(three_sum([1, 2]), [])


if __name__ == "__main__":
    main()
