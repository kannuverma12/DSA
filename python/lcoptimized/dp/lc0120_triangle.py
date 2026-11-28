"""LC 120 · Triangle (Medium)                      Java: dp/LC0120_Triangle.java

Pattern : bottom-up; best[j] = row[j] + min(best[j], best[j+1]); the answer ends in best[0].
Optimal : O(n^2) time, O(n) space.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def minimum_total(triangle: list[list[int]]) -> int:
    best = [0] * (len(triangle) + 1)
    for row in reversed(triangle):
        for j, v in enumerate(row):
            best[j] = v + min(best[j], best[j + 1])
    return best[0]


def main() -> None:
    eq(minimum_total([[2], [3, 4], [6, 5, 7], [4, 1, 8, 3]]), 11)
    eq(minimum_total([[-10]]), -10)


if __name__ == "__main__":
    main()
