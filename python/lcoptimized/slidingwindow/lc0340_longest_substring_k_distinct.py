"""LC 340 · Longest Substring with At Most K Distinct Characters (Medium)
                                                  Java: slidingwindow/LC0340_LongestSubstringKDistinct.java

Pattern : variable window with a count map; shrink while more than k distinct.
Optimal : O(n) time, O(k) space.
Follow-up: "exactly k distinct" count = at_most(k) - at_most(k - 1) (LC 992).
"""
from __future__ import annotations

from collections import defaultdict

from lcoptimized.common.check import eq


def length_of_longest_substring_k_distinct(s: str, k: int) -> int:
    count: defaultdict[str, int] = defaultdict(int)
    best = left = 0
    for right, c in enumerate(s):
        count[c] += 1
        while len(count) > k:
            count[s[left]] -= 1
            if count[s[left]] == 0:
                del count[s[left]]
            left += 1
        best = max(best, right - left + 1)
    return best


def main() -> None:
    eq(length_of_longest_substring_k_distinct("abcbbbbcccbdddadacb", 2), 10)
    eq(length_of_longest_substring_k_distinct("eceba", 2), 3)
    eq(length_of_longest_substring_k_distinct("abcdbcbc", 3), 7)
    eq(length_of_longest_substring_k_distinct("aa", 0), 0)


if __name__ == "__main__":
    main()
