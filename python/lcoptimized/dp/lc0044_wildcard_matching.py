"""LC 44 · Wildcard Matching (Hard)               Java: dp/LC0044_WildcardMatching.java

A) Greedy with backtracking to the last '*': O(|s| * |p|) worst, O(1) space, fast in practice.
   Only the most recent star matters - a later star can absorb anything an earlier one could.
B) 1-row DP: O(|s| * |p|) time, O(|p|) space - easier to prove correct.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def is_match(s: str, p: str) -> bool:
    i = j = 0
    star, matched = -1, 0
    while i < len(s):
        if j < len(p) and p[j] in (s[i], "?"):
            i, j = i + 1, j + 1
        elif j < len(p) and p[j] == "*":
            star, matched = j, i
            j += 1
        elif star >= 0:
            matched += 1                             # let '*' swallow one more char
            i, j = matched, star + 1
        else:
            return False
    return all(c == "*" for c in p[j:])


def is_match_dp(s: str, p: str) -> bool:
    m = len(p)
    dp = [True] + [False] * m                        # dp[j]: s[:i] matches p[:j]
    for j in range(1, m + 1):
        dp[j] = dp[j - 1] and p[j - 1] == "*"
    for c in s:
        diag, dp[0] = dp[0], False
        for j in range(1, m + 1):
            up = dp[j]
            if p[j - 1] == "*":
                dp[j] = dp[j] or dp[j - 1]
            else:
                dp[j] = diag and p[j - 1] in (c, "?")
            diag = up
    return dp[m]


def main() -> None:
    cases = [("aa", "a", False), ("aa", "*", True), ("cb", "?a", False), ("adceb", "*a*b", True),
             ("acdcb", "a*c?b", False), ("aab", "?*", True), ("", "***", True)]
    for s, p, expected in cases:
        eq(is_match(s, p), expected)
        eq(is_match_dp(s, p), expected)


if __name__ == "__main__":
    main()
