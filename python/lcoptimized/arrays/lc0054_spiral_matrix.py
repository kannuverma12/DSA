"""LC 54 · Spiral Matrix + LC 59 · Spiral Matrix II  Java: arrays/LC0054_SpiralMatrix.java

Pattern : shrink four boundaries; guard the bottom/left passes for a single row/column.
Optimal : O(mn) time, O(1) extra.
Python  : one generator yields the (r, c) order; both problems consume it.
"""
from __future__ import annotations

from typing import Iterator

from lcoptimized.common.check import eq


def spiral_cells(rows: int, cols: int) -> Iterator[tuple[int, int]]:
    top, bottom, left, right = 0, rows - 1, 0, cols - 1
    while top <= bottom and left <= right:
        for c in range(left, right + 1):
            yield top, c
        for r in range(top + 1, bottom + 1):
            yield r, right
        if top < bottom and left < right:
            for c in range(right - 1, left - 1, -1):
                yield bottom, c
            for r in range(bottom - 1, top, -1):
                yield r, left
        top, bottom, left, right = top + 1, bottom - 1, left + 1, right - 1


def spiral_order(matrix: list[list[int]]) -> list[int]:
    if not matrix:
        return []
    return [matrix[r][c] for r, c in spiral_cells(len(matrix), len(matrix[0]))]


def generate_matrix(n: int) -> list[list[int]]:
    m = [[0] * n for _ in range(n)]
    for k, (r, c) in enumerate(spiral_cells(n, n), 1):
        m[r][c] = k
    return m


def main() -> None:
    eq(spiral_order([[1, 2, 3], [4, 5, 6], [7, 8, 9]]), [1, 2, 3, 6, 9, 8, 7, 4, 5])
    eq(spiral_order([[1, 2, 3, 4], [5, 6, 7, 8], [9, 10, 11, 12]]), [1, 2, 3, 4, 8, 12, 11, 10, 9, 5, 6, 7])
    eq(spiral_order([[1], [2], [3]]), [1, 2, 3])
    eq(generate_matrix(3), [[1, 2, 3], [8, 9, 4], [7, 6, 5]])


if __name__ == "__main__":
    main()
