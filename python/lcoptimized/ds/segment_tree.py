"""Segment Tree - LC 307 · Range Sum Query - Mutable  [NEW]   Java: ds/SegmentTree.java

Iterative bottom-up tree of size 2n: leaves at [n, 2n), node i = tree[2i] + tree[2i+1].
update O(log n), query [l, r] O(log n), build O(n). No recursion, short to write.
Use a Fenwick tree for prefix-invertible ops (sum/xor); segment trees also handle min/max/gcd
and, with lazy propagation, range UPDATES (LC 699, 715, 218).
"""
from __future__ import annotations

import random

from lcoptimized.common.check import eq


class SegmentTree:
    def __init__(self, nums: list[int]) -> None:
        self.n = n = len(nums)
        self.tree = [0] * n + list(nums)
        for i in range(n - 1, 0, -1):
            self.tree[i] = self.tree[2 * i] + self.tree[2 * i + 1]

    def update(self, index: int, value: int) -> None:
        i = index + self.n
        self.tree[i] = value
        i //= 2
        while i:
            self.tree[i] = self.tree[2 * i] + self.tree[2 * i + 1]
            i //= 2

    def sum_range(self, left: int, right: int) -> int:
        """Sum of nums[left..right] inclusive."""
        total = 0
        lo, hi = left + self.n, right + self.n + 1   # half-open [lo, hi)
        while lo < hi:
            if lo & 1:
                total += self.tree[lo]
                lo += 1
            if hi & 1:
                hi -= 1
                total += self.tree[hi]
            lo //= 2
            hi //= 2
        return total


def main() -> None:
    st = SegmentTree([1, 3, 5])
    eq(st.sum_range(0, 2), 9)
    st.update(1, 2)
    eq(st.sum_range(0, 2), 8)
    eq(st.sum_range(1, 1), 2)

    rng = random.Random(1)
    a = [rng.randint(-1000, 1000) for _ in range(257)]
    big, bad = SegmentTree(a), 0
    for _ in range(2000):
        if rng.random() < 0.5:
            i = rng.randrange(len(a))
            a[i] = rng.randint(-1000, 1000)
            big.update(i, a[i])
        else:
            lo = rng.randrange(len(a))
            hi = rng.randrange(lo, len(a))
            bad += big.sum_range(lo, hi) != sum(a[lo:hi + 1])
    eq(bad, 0)


if __name__ == "__main__":
    main()
