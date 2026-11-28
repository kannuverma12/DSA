"""LC 36 · Valid Sudoku (Medium)                    Java: arrays/LC0036_ValidSudoku.java

Pattern : single pass with 27 bitmasks (9 rows, 9 cols, 9 boxes); box = (r // 3) * 3 + c // 3.
Optimal : O(81) time, O(27) ints.
Follow-up: Sudoku Solver (LC 37) - backtracking over these masks, most-constrained cell first.
"""
from __future__ import annotations

from lcoptimized.common.check import is_true


def is_valid_sudoku(board: list[list[str]]) -> bool:
    rows, cols, boxes = [0] * 9, [0] * 9, [0] * 9
    for r in range(9):
        for c in range(9):
            ch = board[r][c]
            if ch == ".":
                continue
            bit = 1 << (ord(ch) - ord("1"))
            b = (r // 3) * 3 + c // 3
            if (rows[r] | cols[c] | boxes[b]) & bit:
                return False
            rows[r] |= bit
            cols[c] |= bit
            boxes[b] |= bit
    return True


def main() -> None:
    board = [list(r) for r in ["53..7....", "6..195...", ".98....6.", "8...6...3", "4..8.3..1",
                               "7...2...6", ".6....28.", "...419..5", "....8..79"]]
    is_true(is_valid_sudoku(board))
    board[0][0] = "8"
    is_true(not is_valid_sudoku(board))


if __name__ == "__main__":
    main()
