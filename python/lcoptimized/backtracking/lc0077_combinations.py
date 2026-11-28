"""LC 77 · Combinations (Medium)                   Java: backtracking/LC0077_Combinations.java

Pattern : choose-from-index backtracking, pruned so enough numbers remain:
          i <= n - (k - len(path)) + 1.
Optimal : O(C(n,k) * k).
Python  : itertools.combinations(range(1, n+1), k) is the production answer.
"""
from __future__ import annotations

from itertools import combinations

from lcoptimized.common.check import eq


def combine(n: int, k: int) -> list[list[int]]:
    out: list[list[int]] = []
    path: list[int] = []

    def dfs(start: int) -> None:
        if len(path) == k:
            out.append(path[:])                    # copy!
            return
        for i in range(start, n - (k - len(path)) + 2):
            path.append(i)
            dfs(i + 1)
            path.pop()
    dfs(1)
    return out


def main() -> None:
    eq(combine(4, 2), [[1, 2], [1, 3], [1, 4], [2, 3], [2, 4], [3, 4]])
    eq(combine(1, 1), [[1]])
    eq(combine(10, 5), [list(c) for c in combinations(range(1, 11), 5)])


if __name__ == "__main__":
    main()
