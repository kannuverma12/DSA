"""LC 48 · Rotate Image (Medium)                    Java: arrays/LC0048_RotateImage.java

Pattern : clockwise = transpose, then reverse each row. (Counter-clockwise: reverse columns.)
Optimal : O(n^2) time, O(1) space.
Python  : `m[:] = [list(r) for r in zip(*m[::-1])]` is a one-liner, but allocates O(n^2).
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def rotate(m: list[list[int]]) -> None:
    n = len(m)
    for i in range(n):
        for j in range(i + 1, n):
            m[i][j], m[j][i] = m[j][i], m[i][j]
    for row in m:
        row.reverse()


def main() -> None:
    m = [[1, 2, 3], [4, 5, 6], [7, 8, 9]]
    rotate(m)
    eq(m, [[7, 4, 1], [8, 5, 2], [9, 6, 3]])


if __name__ == "__main__":
    main()
