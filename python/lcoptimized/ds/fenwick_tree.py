"""Fenwick / Binary Indexed Tree + LC 315 · Count of Smaller Numbers After Self  [NEW]
                                                  Java: ds/FenwickTree.java

tree[i] covers (i - lowbit(i), i]. add climbs with i += i & -i; prefix descends with i -= i & -i.
Both O(log n), ~10 lines - the fastest structure to write for prefix sums with point updates.
LC 315: scan right-to-left; answer = #seen values with smaller rank = prefix(rank - 1); then
add(rank). Coordinate-compress first. O(n log n). (Merge-sort inversion counting also works.)
Same idea: inversions, Reverse Pairs (493), Count of Range Sum (327).
"""
from __future__ import annotations

from bisect import bisect_left

from lcoptimized.common.check import eq


class FenwickTree:
    def __init__(self, n: int) -> None:
        self.tree = [0] * (n + 1)                    # 1-indexed

    def add(self, i: int, delta: int) -> None:
        i += 1
        while i < len(self.tree):
            self.tree[i] += delta
            i += i & -i

    def prefix(self, i: int) -> int:
        """Sum of positions [0, i]."""
        i += 1
        total = 0
        while i > 0:
            total += self.tree[i]
            i -= i & -i
        return total

    def range(self, lo: int, hi: int) -> int:
        return self.prefix(hi) - (self.prefix(lo - 1) if lo else 0)


def count_smaller(nums: list[int]) -> list[int]:
    ranks = sorted(set(nums))
    bit = FenwickTree(len(ranks))
    out = [0] * len(nums)
    for i in range(len(nums) - 1, -1, -1):
        r = bisect_left(ranks, nums[i])
        out[i] = bit.prefix(r - 1) if r else 0
        bit.add(r, 1)
    return out


def main() -> None:
    ft = FenwickTree(5)
    for i in range(5):
        ft.add(i, i + 1)                             # [1, 2, 3, 4, 5]
    eq(ft.prefix(4), 15)
    eq(ft.range(1, 3), 9)
    ft.add(2, 10)
    eq(ft.range(2, 2), 13)
    eq(count_smaller([5, 2, 6, 1]), [2, 1, 1, 0])
    eq(count_smaller([-1, -1]), [0, 0])


if __name__ == "__main__":
    main()
