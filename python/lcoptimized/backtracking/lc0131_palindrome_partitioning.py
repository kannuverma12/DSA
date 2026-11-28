"""LC 131 · Palindrome Partitioning + LC 132 · Min Cuts   Java: backtracking/LC0131_PalindromePartitioning.java

Pattern : precompute pal[i][j] in O(n^2), then backtrack over cut positions with O(1) checks.
          LC 132 (min cuts) is the DP follow-up: cuts[i] = min over palindromic s[j..i] of cuts[j-1] + 1.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def _palindrome_table(s: str) -> list[list[bool]]:
    n = len(s)
    pal = [[False] * n for _ in range(n)]
    for i in range(n - 1, -1, -1):
        for j in range(i, n):
            pal[i][j] = s[i] == s[j] and (j - i < 2 or pal[i + 1][j - 1])
    return pal


def partition(s: str) -> list[list[str]]:
    pal = _palindrome_table(s)
    out: list[list[str]] = []
    path: list[str] = []

    def dfs(start: int) -> None:
        if start == len(s):
            out.append(path[:])
            return
        for end in range(start, len(s)):
            if pal[start][end]:
                path.append(s[start:end + 1])
                dfs(end + 1)
                path.pop()
    dfs(0)
    return out


def min_cut(s: str) -> int:
    pal = _palindrome_table(s)
    cuts = list(range(len(s)))                       # worst case: cut between every char
    for i in range(len(s)):
        for j in range(i + 1):
            if pal[j][i]:
                cuts[i] = 0 if j == 0 else min(cuts[i], cuts[j - 1] + 1)
    return cuts[-1] if s else 0


def main() -> None:
    eq(partition("aab"), [["a", "a", "b"], ["aa", "b"]])
    eq(partition("a"), [["a"]])
    eq(min_cut("aab"), 1)
    eq(min_cut("ab"), 1)
    eq(min_cut("racecar"), 0)


if __name__ == "__main__":
    main()
