"""LC 76 · Minimum Window Substring (Hard)  [NEW]   Java: slidingwindow/LC0076_MinimumWindowSubstring.java

Pattern : expand right until the window covers t, then shrink left while it still covers.
          `missing` = chars of t still uncovered, so the validity check is O(1).
Optimal : O(|s| + |t|) time.
Template: for right in s: add s[right]; while valid: record, remove s[left], left += 1
"""
from __future__ import annotations

from collections import Counter

from lcoptimized.common.check import eq


def min_window(s: str, t: str) -> str:
    need = Counter(t)
    missing = len(t)
    best_start, best_len = 0, float("inf")
    left = 0
    for right, c in enumerate(s):
        if need[c] > 0:
            missing -= 1
        need[c] -= 1
        while missing == 0:
            if right - left + 1 < best_len:
                best_start, best_len = left, right - left + 1
            need[s[left]] += 1
            if need[s[left]] > 0:
                missing += 1
            left += 1
    return "" if best_len == float("inf") else s[best_start:best_start + int(best_len)]


def main() -> None:
    eq(min_window("ADOBECODEBANC", "ABC"), "BANC")
    eq(min_window("a", "a"), "a")
    eq(min_window("a", "aa"), "")


if __name__ == "__main__":
    main()
