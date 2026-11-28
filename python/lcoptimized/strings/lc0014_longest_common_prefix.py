"""LC 14 · Longest Common Prefix (Easy)            Java: strings/LC0014_LongestCommonPrefix.java

Pattern : vertical scan - zip(*strs) yields columns and stops at the shortest string.
Optimal : O(S) characters examined.
Follow-up: many LCP queries -> build a trie once (design/lc0208).
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def longest_common_prefix(strs: list[str]) -> str:
    if not strs:
        return ""
    for i, column in enumerate(zip(*strs)):
        if len(set(column)) > 1:
            return strs[0][:i]
    return min(strs, key=len)


def main() -> None:
    eq(longest_common_prefix(["flower", "flow", "flight"]), "fl")
    eq(longest_common_prefix(["dog", "racecar", "car"]), "")
    eq(longest_common_prefix(["ab", "a"]), "a")
    eq(longest_common_prefix([]), "")


if __name__ == "__main__":
    main()
