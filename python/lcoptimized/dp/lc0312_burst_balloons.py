"""LC 312 · Burst Balloons (Hard)  [NEW]           Java: dp/LC0312_BurstBalloons.java

Key insight: pick the LAST balloon k to burst in the open interval (i, j); its neighbours then
are exactly i and j, so both sides are independent:
    dp[i][j] = max over k of dp[i][k] + a[i]*a[k]*a[j] + dp[k][j]
Optimal : O(n^3) time, O(n^2) space, filled by increasing interval length.
Family  : matrix-chain multiplication, cut a stick (1547), strange printer (664).
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def max_coins(nums: list[int]) -> int:
    a = [1] + nums + [1]
    n = len(a)
    dp = [[0] * n for _ in range(n)]
    for length in range(2, n):
        for i in range(n - length):
            j = i + length
            dp[i][j] = max(dp[i][k] + a[i] * a[k] * a[j] + dp[k][j] for k in range(i + 1, j))
    return dp[0][n - 1]


def main() -> None:
    eq(max_coins([3, 1, 5, 8]), 167)
    eq(max_coins([1, 5]), 10)
    eq(max_coins([]), 0)


if __name__ == "__main__":
    main()
