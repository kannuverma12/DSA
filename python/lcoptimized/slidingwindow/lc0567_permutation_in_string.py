"""LC 567 · Permutation in String (Medium)         Java: slidingwindow/LC0567_PermutationInString.java

Pattern : fixed-size window; track how many of the 26 letter counts currently match.
Optimal : O(n) time, O(26) space.
Follow-up: all start indices -> LC 438 Find All Anagrams (same loop, collect i).
"""
from __future__ import annotations

from lcoptimized.common.check import is_true


def check_inclusion(s1: str, s2: str) -> bool:
    m = len(s1)
    if m > len(s2):
        return False
    diff = [0] * 26                          # window count minus s1 count
    for a, b in zip(s1, s2):
        diff[ord(a) - 97] -= 1
        diff[ord(b) - 97] += 1
    zeros = diff.count(0)

    def update(c: int, delta: int) -> int:
        before = diff[c] == 0
        diff[c] += delta
        return (diff[c] == 0) - before

    for i in range(m, len(s2)):
        if zeros == 26:
            return True
        zeros += update(ord(s2[i]) - 97, 1)
        zeros += update(ord(s2[i - m]) - 97, -1)
    return zeros == 26


def main() -> None:
    is_true(check_inclusion("ab", "eidbaooo"))
    is_true(not check_inclusion("ab", "eidboaoo"))
    is_true(check_inclusion("ab", "ab"))
    is_true(check_inclusion("adc", "dcda"))


if __name__ == "__main__":
    main()
