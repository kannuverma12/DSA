"""LC 10 · Regular Expression Matching (Hard)      Java: dp/LC0010_RegularExpressionMatching.java

dp(i, j) = s[i:] matches p[j:].
  If p[j+1] == '*': skip "x*" -> dp(i, j+2), or consume one char if it matches -> dp(i+1, j).
  Else: first chars match and dp(i+1, j+1).
Optimal : O(|s| * |p|) time. Bottom-up with two rows: O(|p|) space.
Python  : top-down with functools.cache on indices is the fastest to write correctly (shown).
          Never recurse on slices s[1:] - that copies and loses memoisation.
"""
from __future__ import annotations

from functools import cache

from lcoptimized.common.check import is_true


def is_match(s: str, p: str) -> bool:
    @cache
    def dp(i: int, j: int) -> bool:
        if j == len(p):
            return i == len(s)
        first = i < len(s) and p[j] in (s[i], ".")
        if j + 1 < len(p) and p[j + 1] == "*":
            return dp(i, j + 2) or (first and dp(i + 1, j))
        return first and dp(i + 1, j + 1)
    return dp(0, 0)


def is_match_bottom_up(s: str, p: str) -> bool:
    n, m = len(s), len(p)
    nxt = [False] * (m + 1)                          # row i + 1
    for i in range(n, -1, -1):
        cur = [False] * (m + 1)
        cur[m] = i == n
        for j in range(m - 1, -1, -1):
            first = i < n and p[j] in (s[i], ".")
            if j + 1 < m and p[j + 1] == "*":
                cur[j] = cur[j + 2] or (first and nxt[j])
            else:
                cur[j] = first and nxt[j + 1]
        nxt = cur
    return nxt[0]


def main() -> None:
    for fn in (is_match, is_match_bottom_up):
        is_true(not fn("aa", "a"))
        is_true(fn("aa", "a*"))
        is_true(fn("ab", ".*"))
        is_true(fn("aab", "c*a*b"))
        is_true(not fn("mississippi", "mis*is*p*."))
        is_true(fn("", "a*b*"))


if __name__ == "__main__":
    main()
