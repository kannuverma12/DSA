"""LC 329 · Longest Increasing Path in a Matrix (Hard)  [NEW]
                                                  Java: graphs/LC0329_LongestIncreasingPathInMatrix.java

Strictly increasing moves can't cycle -> the grid is a DAG. memo(r, c) = 1 + max over bigger
neighbours. Each cell solved once: O(mn).
Python  : recursion depth can reach m*n on a snake-shaped grid, so this uses the iterative
          alternative: process cells in DECREASING value order - every bigger neighbour is
          already final. O(mn log(mn)) for the sort, no recursion.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def longest_increasing_path(matrix: list[list[int]]) -> int:
    m, n = len(matrix), len(matrix[0])
    best = [[1] * n for _ in range(m)]
    cells = sorted(((matrix[r][c], r, c) for r in range(m) for c in range(n)), reverse=True)
    for v, r, c in cells:
        for nr, nc in ((r + 1, c), (r - 1, c), (r, c + 1), (r, c - 1)):
            if 0 <= nr < m and 0 <= nc < n and matrix[nr][nc] > v:
                best[r][c] = max(best[r][c], best[nr][nc] + 1)
    return max(map(max, best))


def main() -> None:
    eq(longest_increasing_path([[9, 9, 4], [6, 6, 8], [2, 1, 1]]), 4)
    eq(longest_increasing_path([[3, 4, 5], [3, 2, 6], [2, 2, 1]]), 4)
    eq(longest_increasing_path([[1]]), 1)
    snake = [list(range(r * 200, r * 200 + 200))[:: 1 if r % 2 == 0 else -1] for r in range(50)]
    eq(longest_increasing_path(snake), 50 * 200)        # one path through every cell


if __name__ == "__main__":
    main()
