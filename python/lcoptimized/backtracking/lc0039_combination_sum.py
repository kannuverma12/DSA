"""LC 39 · Combination Sum + LC 40 · Combination Sum II   Java: backtracking/LC0039_CombinationSum.java

Pattern : choose-from-index backtracking. LC 39 recurses with i (reuse), LC 40 with i + 1 and
          skips equal siblings (i > start and a[i] == a[i-1]).
Pruning : sort, then break as soon as a[i] > remaining.
Python  : append path[:] (a COPY) - appending `path` itself stores one shared list that
          backtracking empties. That exact bug was in the original Java DP1/DP2/DP3.
Follow-up: count only -> knapsack DP (LC 518 combinations vs LC 377 sequences - loop order).
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def _search(candidates: list[int], target: int, reuse: bool) -> list[list[int]]:
    a = sorted(candidates)
    out: list[list[int]] = []
    path: list[int] = []

    def dfs(start: int, remaining: int) -> None:
        if remaining == 0:
            out.append(path[:])
            return
        for i in range(start, len(a)):
            if a[i] > remaining:
                break
            if not reuse and i > start and a[i] == a[i - 1]:
                continue
            path.append(a[i])
            dfs(i if reuse else i + 1, remaining - a[i])
            path.pop()
    dfs(0, target)
    return out


def combination_sum(candidates: list[int], target: int) -> list[list[int]]:
    return _search(candidates, target, reuse=True)


def combination_sum2(candidates: list[int], target: int) -> list[list[int]]:
    return _search(candidates, target, reuse=False)


def main() -> None:
    eq(combination_sum([2, 3, 6, 7], 7), [[2, 2, 3], [7]])
    eq(combination_sum([2, 3, 5], 8), [[2, 2, 2, 2], [2, 3, 3], [3, 5]])
    eq(combination_sum2([10, 1, 2, 7, 6, 1, 5], 8), [[1, 1, 6], [1, 2, 5], [1, 7], [2, 6]])


if __name__ == "__main__":
    main()
