"""LC 18 · 4Sum (Medium), generalised to k-Sum      Java: arrays/LC0018_FourSum.java

Pattern : sort, recurse down to 2-sum, solve 2-sum with two pointers.
Optimal : O(n^(k-1)) time, O(k) recursion.
Python  : ints don't overflow, so the Java `long` concern disappears - but mention it if
          you're asked about other languages.
Pruning : if k * smallest > target or k * largest < target, the branch is dead.
"""
from __future__ import annotations

from lcoptimized.common.check import eq, eq_unordered


def four_sum(nums: list[int], target: int) -> list[list[int]]:
    return k_sum(sorted(nums), target, 0, 4)


def k_sum(a: list[int], target: int, start: int, k: int) -> list[list[int]]:
    n = len(a)
    if n - start < k or a[start] * k > target or a[-1] * k < target:
        return []
    if k == 2:
        res, lo, hi = [], start, n - 1
        while lo < hi:
            s = a[lo] + a[hi]
            if s < target or (lo > start and a[lo] == a[lo - 1]):
                lo += 1
            elif s > target or (hi < n - 1 and a[hi] == a[hi + 1]):
                hi -= 1
            else:
                res.append([a[lo], a[hi]])
                lo, hi = lo + 1, hi - 1
        return res
    res = []
    for i in range(start, n - k + 1):
        if i > start and a[i] == a[i - 1]:
            continue
        for sub in k_sum(a, target - a[i], i + 1, k - 1):
            res.append([a[i]] + sub)
    return res


def main() -> None:
    eq_unordered(four_sum([1, 0, -1, 0, -2, 2], 0), [[-2, -1, 1, 2], [-2, 0, 0, 2], [-1, 0, 0, 1]])
    eq(four_sum([10**9] * 4, -294967296), [])
    eq(four_sum([2, 2, 2, 2, 2], 8), [[2, 2, 2, 2]])


if __name__ == "__main__":
    main()
