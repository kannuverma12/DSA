"""LC 62 · Unique Paths + LC 63 · Unique Paths II   Java: dp/LC0062_UniquePaths.java

DP   : row[c] += row[c-1], one row: O(mn) time, O(n) space.
Math : C(m+n-2, m-1) - math.comb in Python 3.8+. O(min(m, n)).
LC 63: same 1-row DP; an obstacle zeroes its cell.
Narrate: brute force -> memo -> table -> one row -> closed form.
"""
from __future__ import annotations

from math import comb

from lcoptimized.common.check import eq


def unique_paths(m: int, n: int) -> int:
    row = [1] * n
    for _ in range(1, m):
        for c in range(1, n):
            row[c] += row[c - 1]
    return row[-1]


def unique_paths_math(m: int, n: int) -> int:
    return comb(m + n - 2, m - 1)


def unique_paths_with_obstacles(grid: list[list[int]]) -> int:
    row = [1] + [0] * (len(grid[0]) - 1)
    for cells in grid:
        for c, blocked in enumerate(cells):
            if blocked:
                row[c] = 0
            elif c:
                row[c] += row[c - 1]
    return row[-1]


def main() -> None:
    eq(unique_paths(3, 7), 28)
    eq(unique_paths(3, 2), 3)
    eq(unique_paths_math(3, 7), 28)
    eq(unique_paths_math(23, 12), 193536720)
    eq(unique_paths_with_obstacles([[0, 0, 0], [0, 1, 0], [0, 0, 0]]), 2)
    eq(unique_paths_with_obstacles([[0, 1], [0, 0]]), 1)
    eq(unique_paths_with_obstacles([[1]]), 0)


if __name__ == "__main__":
    main()
