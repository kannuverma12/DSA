"""LC 118 · Pascal's Triangle + LC 119 · Row k in O(k) space   Java: dp/LC0118_PascalsTriangle.java

118 : each row from the previous one (pairwise sums via zip). O(n^2).
119 : C(k, i) = C(k, i-1) * (k-i+1) / i, exact integer arithmetic.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def generate(num_rows: int) -> list[list[int]]:
    rows: list[list[int]] = []
    for r in range(num_rows):
        rows.append([1] if r == 0 else [1] + [a + b for a, b in zip(rows[-1], rows[-1][1:])] + [1])
    return rows


def get_row(k: int) -> list[int]:
    row, c = [], 1
    for i in range(k + 1):
        row.append(c)
        c = c * (k - i) // (i + 1)
    return row


def main() -> None:
    eq(generate(5), [[1], [1, 1], [1, 2, 1], [1, 3, 3, 1], [1, 4, 6, 4, 1]])
    eq(get_row(4), [1, 4, 6, 4, 1])
    eq(get_row(30)[15], 155117520)


if __name__ == "__main__":
    main()
