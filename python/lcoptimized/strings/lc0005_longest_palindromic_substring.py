"""LC 5 · Longest Palindromic Substring (Medium)   Java: strings/LC0005_LongestPalindromicSubstring.java

A) Expand around 2n-1 centres: O(n^2) time, O(1) space - code this in the interview.
B) Manacher: O(n) - reuse the mirror radius inside the rightmost palindrome. Know the idea.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def longest_palindrome(s: str) -> str:
    best_lo, best_len = 0, 0
    for center in range(2 * len(s) - 1):
        lo = center // 2
        hi = lo + center % 2                 # odd centre: lo == hi; even: hi = lo + 1
        while lo >= 0 and hi < len(s) and s[lo] == s[hi]:
            lo, hi = lo - 1, hi + 1
        if hi - lo - 1 > best_len:
            best_lo, best_len = lo + 1, hi - lo - 1
    return s[best_lo:best_lo + best_len]


def manacher(s: str) -> str:
    if not s:
        return s
    t = "^#" + "#".join(s) + "#$"
    radius = [0] * len(t)
    center = right = 0
    for i in range(1, len(t) - 1):
        if i < right:
            radius[i] = min(right - i, radius[2 * center - i])
        while t[i + radius[i] + 1] == t[i - radius[i] - 1]:
            radius[i] += 1
        if i + radius[i] > right:
            center, right = i, i + radius[i]
    best = max(range(len(t)), key=radius.__getitem__)
    start = (best - radius[best] - 1) // 2
    return s[start:start + radius[best]]


def main() -> None:
    eq(longest_palindrome("babad"), "bab")
    eq(longest_palindrome("cbbd"), "bb")
    eq(longest_palindrome("a"), "a")
    eq(longest_palindrome("aabaacbc"), "aabaa")
    eq(manacher("babad"), "bab")
    eq(manacher("cbbd"), "bb")
    eq(manacher("forgeeksskeegfor"), "geeksskeeg")


if __name__ == "__main__":
    main()
