"""LC 28 · Find the Index of the First Occurrence (Easy)   Java: strings/LC0028_StrStrKmp.java

A) KMP: O(n + m). lps[i] = longest proper prefix of needle[:i+1] that is also a suffix.
B) Rabin-Karp: rolling hash, O(n + m) expected; generalises to multi-pattern matching and
   "longest duplicate substring" (LC 1044).
Python  : str.find() is the production answer - interviewers ask you to implement it anyway.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def prefix_function(p: str) -> list[int]:
    lps = [0] * len(p)
    length = 0
    for i in range(1, len(p)):
        while length and p[i] != p[length]:
            length = lps[length - 1]
        if p[i] == p[length]:
            length += 1
        lps[i] = length
    return lps


def str_str(haystack: str, needle: str) -> int:
    if not needle:
        return 0
    lps, j = prefix_function(needle), 0
    for i, c in enumerate(haystack):
        while j and c != needle[j]:
            j = lps[j - 1]
        if c == needle[j]:
            j += 1
        if j == len(needle):
            return i - j + 1
    return -1


def rabin_karp(haystack: str, needle: str) -> int:
    m = len(needle)
    if m == 0:
        return 0
    mod, base = 1_000_000_007, 131
    high = pow(base, m - 1, mod)
    target = window = 0
    for c in needle:
        target = (target * base + ord(c)) % mod
    for i, c in enumerate(haystack):
        if i >= m:
            window = (window - ord(haystack[i - m]) * high) % mod
        window = (window * base + ord(c)) % mod
        if i >= m - 1 and window == target and haystack.startswith(needle, i - m + 1):
            return i - m + 1                 # verified, so collisions can't give wrong answers
    return -1


def main() -> None:
    eq(str_str("sadbutsad", "sad"), 0)
    eq(str_str("leetcode", "leeto"), -1)
    eq(str_str("aabaaabaaac", "aabaaac"), 4)
    eq(prefix_function("aabaaab"), [0, 1, 0, 1, 2, 2, 3])
    eq(rabin_karp("sadbutsad", "but"), 3)
    eq(rabin_karp("aabaaabaaac", "aabaaac"), 4)
    eq(rabin_karp("abc", "d"), -1)


if __name__ == "__main__":
    main()
