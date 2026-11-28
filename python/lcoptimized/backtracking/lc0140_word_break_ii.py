"""LC 140 · Word Break II (Hard)                   Java: backtracking/LC0140_WordBreakII.java

Pattern : top-down memo on the start index; only try word lengths up to the longest dict word.
Complexity: output-bound; the memo ensures each suffix is solved once (unbreakable suffixes
            would otherwise be re-explored exponentially often).
Python  : functools.cache on an inner function keyed by start index.
"""
from __future__ import annotations

from functools import cache

from lcoptimized.common.check import eq, eq_unordered


def word_break(s: str, word_dict: list[str]) -> list[str]:
    words = set(word_dict)
    max_len = max(map(len, words), default=0)

    @cache
    def solve(start: int) -> tuple[str, ...]:
        if start == len(s):
            return ("",)
        res = []
        for end in range(start + 1, min(len(s), start + max_len) + 1):
            word = s[start:end]
            if word in words:
                res += [word + " " + rest if rest else word for rest in solve(end)]
        return tuple(res)

    return list(solve(0))


def main() -> None:
    eq_unordered(word_break("catsanddog", ["cat", "cats", "and", "sand", "dog"]), ["cats and dog", "cat sand dog"])
    eq_unordered(word_break("pineapplepenapple", ["apple", "pen", "applepen", "pine", "pineapple"]),
                 ["pine apple pen apple", "pineapple pen apple", "pine applepen apple"])
    eq(word_break("catsandog", ["cats", "dog", "sand", "and", "cat"]), [])


if __name__ == "__main__":
    main()
