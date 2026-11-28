"""LC 130 · Surrounded Regions (Medium)            Java: graphs/LC0130_SurroundedRegions.java

Pattern : reverse the question - flood-fill from every border 'O' and mark it safe, then flip
          the remaining 'O' to 'X' and restore the safe ones.
Optimal : O(mn). Iterative stack: a recursive DFS on a big all-'O' board would exceed
          Python's default recursion limit (1000).
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def solve(board: list[list[str]]) -> None:
    m, n = len(board), len(board[0])
    stack = [(r, c) for r in range(m) for c in range(n)
             if (r in (0, m - 1) or c in (0, n - 1)) and board[r][c] == "O"]
    for r, c in stack:
        board[r][c] = "S"
    while stack:
        r, c = stack.pop()
        for nr, nc in ((r + 1, c), (r - 1, c), (r, c + 1), (r, c - 1)):
            if 0 <= nr < m and 0 <= nc < n and board[nr][nc] == "O":
                board[nr][nc] = "S"
                stack.append((nr, nc))
    for row in board:
        for c in range(n):
            row[c] = "O" if row[c] == "S" else "X"


def main() -> None:
    b = [list("XXXX"), list("XOOX"), list("XXOX"), list("XOXX")]
    solve(b)
    eq(["".join(r) for r in b], ["XXXX", "XXXX", "XXXX", "XOXX"])
    b2 = [list("OO"), list("OO")]
    solve(b2)
    eq(["".join(r) for r in b2], ["OO", "OO"])


if __name__ == "__main__":
    main()
