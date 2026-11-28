"""All strings of length k over a character set (GfG)   Java: backtracking/AllKLengthStrings.java

Pattern : k nested loops as recursion, or an "odometer" counting in base |set|.
Complexity: O(|set|^k * k) - output-bound.
Python  : itertools.product(chars, repeat=k) is exactly this.
"""
from __future__ import annotations

from itertools import product

from lcoptimized.common.check import eq


def all_k_length(chars: str, k: int) -> list[str]:
    out: list[str] = []
    buf = [""] * k

    def fill(pos: int) -> None:
        if pos == k:
            out.append("".join(buf))
            return
        for c in chars:
            buf[pos] = c
            fill(pos + 1)
    fill(0)
    return out


def all_k_length_odometer(chars: str, k: int) -> list[str]:
    out, digits = [], [0] * k
    while True:
        out.append("".join(chars[d] for d in digits))
        i = k - 1
        while i >= 0 and digits[i] == len(chars) - 1:
            digits[i] = 0
            i -= 1
        if i < 0:
            return out
        digits[i] += 1


def main() -> None:
    expected = ["aaa", "aab", "aba", "abb", "baa", "bab", "bba", "bbb"]
    eq(all_k_length("ab", 3), expected)
    eq(all_k_length_odometer("ab", 3), expected)
    eq(["".join(p) for p in product("ab", repeat=3)], expected)
    eq(len(all_k_length("abcd", 2)), 16)


if __name__ == "__main__":
    main()
