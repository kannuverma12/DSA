"""LC 72 · Edit Distance (Medium)  [NEW]           Java: dp/LC0072_EditDistance.java

dp[i][j] = edits to turn a[:i] into b[:j]
         = dp[i-1][j-1]                                   if a[i-1] == b[j-1]
         = 1 + min(replace dp[i-1][j-1], delete dp[i-1][j], insert dp[i][j-1])
Optimal : O(mn) time, O(min(m, n)) space - one row plus a saved diagonal.
Same table: LCS (1143), delete for two strings (583), distinct subsequences (115).
Follow-up: "is distance <= k?" -> banded DP, O(k * n).
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def min_distance(a: str, b: str) -> int:
    if len(a) < len(b):
        a, b = b, a
    dp = list(range(len(b) + 1))
    for i, ca in enumerate(a, 1):
        diag, dp[0] = dp[0], i
        for j, cb in enumerate(b, 1):
            up = dp[j]
            dp[j] = diag if ca == cb else 1 + min(diag, up, dp[j - 1])
            diag = up
    return dp[-1]


def main() -> None:
    eq(min_distance("horse", "ros"), 3)
    eq(min_distance("intention", "execution"), 5)
    eq(min_distance("", "abc"), 3)
    eq(min_distance("same", "same"), 0)


if __name__ == "__main__":
    main()
