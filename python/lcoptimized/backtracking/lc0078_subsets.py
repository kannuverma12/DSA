"""LC 78 · Subsets + LC 90 · Subsets II             Java: backtracking/LC0078_Subsets.java

LC 78 : cascading - for each x, extend every existing subset with x. O(n * 2^n).
        Bitmask variant: subset `mask` contains element j iff bit j is set.
LC 90 : sort; for a duplicate x, extend ONLY the subsets created in the previous round.
"""
from __future__ import annotations

from lcoptimized.common.check import eq, eq_unordered


def subsets(nums: list[int]) -> list[list[int]]:
    out: list[list[int]] = [[]]
    for x in nums:
        out += [s + [x] for s in out]
    return out


def subsets_bitmask(nums: list[int]) -> list[list[int]]:
    n = len(nums)
    return [[nums[j] for j in range(n) if mask >> j & 1] for mask in range(1 << n)]


def subsets_with_dup(nums: list[int]) -> list[list[int]]:
    a = sorted(nums)
    out: list[list[int]] = [[]]
    prev_round_start = 0
    for i, x in enumerate(a):
        start = prev_round_start if i and x == a[i - 1] else 0
        prev_round_start = len(out)
        out += [s + [x] for s in out[start:]]
    return out


def main() -> None:
    expected = [[], [1], [2], [1, 2], [3], [1, 3], [2, 3], [1, 2, 3]]
    eq(subsets([1, 2, 3]), expected)
    eq(subsets_bitmask([1, 2, 3]), expected)
    eq_unordered(subsets_with_dup([1, 2, 2]), [[], [1], [1, 2], [1, 2, 2], [2], [2, 2]])
    eq(len(subsets_with_dup([4, 4, 4, 1, 4])), 10)


if __name__ == "__main__":
    main()
