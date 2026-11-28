"""LC 79 · Word Search (Medium)                    Java: backtracking/LC0079_WordSearch.java

Pattern : DFS from each cell, marking the path in place ('#') and ALWAYS restoring it.
Complexity: O(m * n * 3^L) worst, O(L) recursion.
Pruning : reject if the board lacks enough of some letter (Counter subset check); start from
          whichever end of the word is rarer on the board.
Follow-up: many words (LC 212) -> trie of words, one DFS over the board.
"""
from __future__ import annotations

from collections import Counter

from lcoptimized.common.check import eq, is_true


def exist(board: list[list[str]], word: str) -> bool:
    board_count = Counter(c for row in board for c in row)
    if Counter(word) - board_count:                  # some letter is missing
        return False
    if board_count[word[0]] > board_count[word[-1]]:
        word = word[::-1]
    m, n = len(board), len(board[0])

    def dfs(k: int, r: int, c: int) -> bool:
        if not (0 <= r < m and 0 <= c < n) or board[r][c] != word[k]:
            return False
        if k == len(word) - 1:
            return True
        board[r][c] = "#"
        found = dfs(k + 1, r + 1, c) or dfs(k + 1, r - 1, c) or dfs(k + 1, r, c + 1) or dfs(k + 1, r, c - 1)
        board[r][c] = word[k]
        return found

    return any(dfs(0, r, c) for r in range(m) for c in range(n))


def main() -> None:
    board = [list("ABCE"), list("SFCS"), list("ADEE")]
    is_true(exist(board, "ABCCED"))
    is_true(exist(board, "SEE"))
    is_true(not exist(board, "ABCB"))
    eq(["".join(r) for r in board], ["ABCE", "SFCS", "ADEE"])     # untouched


if __name__ == "__main__":
    main()
