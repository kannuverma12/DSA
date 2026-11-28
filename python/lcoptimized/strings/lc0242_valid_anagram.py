"""LC 242 · Valid Anagram (Easy)                   Java: strings/LC0242_ValidAnagram.java

Pattern : one count table, +1 for s and -1 for t.
Optimal : O(n) time, O(1) space for a fixed alphabet.
Python  : Counter(s) == Counter(t) handles Unicode (code points) directly - the Java follow-up
          about surrogate pairs doesn't arise because str is a sequence of code points.
"""
from __future__ import annotations

from collections import Counter

from lcoptimized.common.check import is_true


def is_anagram(s: str, t: str) -> bool:
    if len(s) != len(t):
        return False
    count = [0] * 26
    for a, b in zip(s, t):
        count[ord(a) - 97] += 1
        count[ord(b) - 97] -= 1
    return not any(count)


def is_anagram_unicode(s: str, t: str) -> bool:
    return Counter(s) == Counter(t)


def main() -> None:
    is_true(is_anagram("anagram", "nagaram"))
    is_true(not is_anagram("rat", "car"))
    is_true(is_anagram("abb", "bab"))
    is_true(is_anagram_unicode("héllo", "olléh"))


if __name__ == "__main__":
    main()
