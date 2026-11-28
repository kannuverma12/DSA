"""LC 17 · Letter Combinations of a Phone Number (Medium)   Java: backtracking/LC0017_LetterCombinations.java

Pattern : DFS filling one slot per digit (itertools.product is the one-liner equivalent).
Optimal : O(4^n * n) - output-bound.
"""
from __future__ import annotations

from itertools import product

from lcoptimized.common.check import eq

KEYPAD = ["", "", "abc", "def", "ghi", "jkl", "mno", "pqrs", "tuv", "wxyz"]


def letter_combinations(digits: str) -> list[str]:
    if not digits:
        return []
    out: list[str] = []
    buf = [""] * len(digits)

    def dfs(i: int) -> None:
        if i == len(digits):
            out.append("".join(buf))
            return
        for c in KEYPAD[int(digits[i])]:
            buf[i] = c
            dfs(i + 1)
    dfs(0)
    return out


def letter_combinations_product(digits: str) -> list[str]:
    return ["".join(p) for p in product(*(KEYPAD[int(d)] for d in digits))] if digits else []


def main() -> None:
    expected = ["ad", "ae", "af", "bd", "be", "bf", "cd", "ce", "cf"]
    eq(letter_combinations("23"), expected)
    eq(letter_combinations_product("23"), expected)
    eq(letter_combinations(""), [])
    eq(len(letter_combinations("79")), 16)


if __name__ == "__main__":
    main()
