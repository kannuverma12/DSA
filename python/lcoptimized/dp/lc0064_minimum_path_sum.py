"""LC 64 · Minimum Path Sum (Medium)               Java: dp/LC0064_MinimumPathSum.java

Pattern : dp[c] = grid[r][c] + min(dp[c] (from above), dp[c-1] (from left)), one row.
Optimal : O(mn) time, O(n) space.
Also    : the GfG "min cost path" variant that ALSO allows diagonal moves - a different problem.
"""
from __future__ import annotations

from lcoptimized.common.check import eq

INF = float("inf")


def min_path_sum(grid: list[list[int]]) -> int:
    dp = [0] + [INF] * (len(grid[0]) - 1)
    for row in grid:
        dp[0] += row[0]
        for c in range(1, len(row)):
            dp[c] = row[c] + min(dp[c], dp[c - 1])
    return int(dp[-1])


def min_cost_path_with_diagonal(cost: list[list[int]]) -> int:
    prev = None
    for r, row in enumerate(cost):
        cur = [0] * len(row)
        for c, v in enumerate(row):
            if r == 0 and c == 0:
                best = 0
            elif r == 0:
                best = cur[c - 1]
            elif c == 0:
                best = prev[c]
            else:
                best = min(prev[c - 1], prev[c], cur[c - 1])
            cur[c] = v + best
        prev = cur
    return prev[-1]


def main() -> None:
    eq(min_path_sum([[1, 3, 1], [1, 5, 1], [4, 2, 1]]), 7)
    eq(min_path_sum([[1, 2, 3], [4, 5, 6]]), 12)
    eq(min_cost_path_with_diagonal([[1, 2, 3], [4, 8, 2], [1, 5, 3]]), 8)


if __name__ == "__main__":
    main()
