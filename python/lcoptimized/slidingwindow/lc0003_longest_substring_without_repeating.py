"""LC 3 · Longest Substring Without Repeating Characters (Medium)
                                                  Java: slidingwindow/LC0003_LongestSubstringWithoutRepeating.java

Pattern : sliding window; jump the left edge directly past the previous occurrence.
Optimal : O(n) time, O(alphabet) space. A dict handles full Unicode for free in Python.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def length_of_longest_substring(s: str) -> int:
    last: dict[str, int] = {}
    best = left = 0
    for right, c in enumerate(s):
        if last.get(c, -1) >= left:
            left = last[c] + 1
        last[c] = right
        best = max(best, right - left + 1)
    return best


def main() -> None:
    eq(length_of_longest_substring("abcabcbb"), 3)
    eq(length_of_longest_substring("bbbbb"), 1)
    eq(length_of_longest_substring("pwwkew"), 3)
    eq(length_of_longest_substring("abba"), 2)
    eq(length_of_longest_substring(""), 0)


if __name__ == "__main__":
    main()
