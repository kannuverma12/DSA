"""LC 73 · Set Matrix Zeroes (Medium)               Java: arrays/LC0073_SetMatrixZeroes.java

Pattern : use row 0 / column 0 as markers, plus one flag for column 0.
Optimal : O(mn) time, O(1) space. Fill bottom-up so markers are read before being overwritten.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def set_zeroes(m: list[list[int]]) -> None:
    rows, cols = len(m), len(m[0])
    col0 = False
    for i in range(rows):
        if m[i][0] == 0:
            col0 = True
        for j in range(1, cols):
            if m[i][j] == 0:
                m[i][0] = m[0][j] = 0
    for i in range(rows - 1, -1, -1):
        for j in range(cols - 1, 0, -1):
            if m[i][0] == 0 or m[0][j] == 0:
                m[i][j] = 0
        if col0:
            m[i][0] = 0


def main() -> None:
    a = [[1, 1, 1], [1, 0, 1], [1, 1, 1]]
    set_zeroes(a)
    eq(a, [[1, 0, 1], [0, 0, 0], [1, 0, 1]])
    b = [[0, 1, 2, 0], [3, 4, 5, 2], [1, 3, 1, 5]]
    set_zeroes(b)
    eq(b, [[0, 0, 0, 0], [0, 4, 5, 0], [0, 3, 1, 0]])


if __name__ == "__main__":
    main()
