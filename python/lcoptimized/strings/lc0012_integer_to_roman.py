"""LC 12 · Integer to Roman + LC 13 · Roman to Integer   Java: strings/LC0012_IntegerToRoman.java

int -> roman : greedy over 13 value/symbol pairs (including subtractive forms). O(1) for <= 3999.
roman -> int : add each symbol; subtract it when a larger symbol follows.
"""
from __future__ import annotations

from lcoptimized.common.check import eq

PAIRS = [(1000, "M"), (900, "CM"), (500, "D"), (400, "CD"), (100, "C"), (90, "XC"),
         (50, "L"), (40, "XL"), (10, "X"), (9, "IX"), (5, "V"), (4, "IV"), (1, "I")]
VALUE = {"I": 1, "V": 5, "X": 10, "L": 50, "C": 100, "D": 500, "M": 1000}


def int_to_roman(num: int) -> str:
    out = []
    for value, symbol in PAIRS:
        count, num = divmod(num, value)
        out.append(symbol * count)
    return "".join(out)


def roman_to_int(s: str) -> int:
    total = 0
    for i, c in enumerate(s):
        v = VALUE[c]
        total += -v if i + 1 < len(s) and v < VALUE[s[i + 1]] else v
    return total


def main() -> None:
    eq(int_to_roman(3), "III")
    eq(int_to_roman(58), "LVIII")
    eq(int_to_roman(1994), "MCMXCIV")
    eq(roman_to_int("XVII"), 17)
    eq(roman_to_int("MCMXCIV"), 1994)
    eq([n for n in range(1, 4000) if roman_to_int(int_to_roman(n)) != n], [])


if __name__ == "__main__":
    main()
