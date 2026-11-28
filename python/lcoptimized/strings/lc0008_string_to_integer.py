"""LC 8 · String to Integer (atoi) (Medium)        Java: strings/LC0008_StringToInteger.java

Steps: skip leading spaces -> optional sign -> digits until a non-digit -> clamp to 32 bits.
Optimal : O(n) time.
Python  : clamp at the end is safe (no overflow), but stop accumulating once past INT_MAX so a
          10^5-digit input doesn't build a huge int. str.isdigit() accepts Unicode digits like
          '²' - compare against '0'..'9' instead.
Edge cases to list before coding: "", "   ", "+-1", "-0042", "2147483648", "3.14", "words 987".
"""
from __future__ import annotations

from lcoptimized.common.check import eq

INT_MIN, INT_MAX = -2**31, 2**31 - 1


def my_atoi(s: str) -> int:
    i, n = 0, len(s)
    while i < n and s[i] == " ":
        i += 1
    sign = 1
    if i < n and s[i] in "+-":
        sign = -1 if s[i] == "-" else 1
        i += 1
    result = 0
    while i < n and "0" <= s[i] <= "9":
        result = result * 10 + ord(s[i]) - 48
        if result > INT_MAX:
            return INT_MAX if sign == 1 else INT_MIN
        i += 1
    return sign * result


def main() -> None:
    cases = {"42": 42, "   -042": -42, "1337c0d3": 1337, "0-1": 0, "words and 987": 0, "": 0,
             "+-12": 0, "2147483648": INT_MAX, "-2147483648": INT_MIN, "-91283472332": INT_MIN, "²": 0}
    for s, expected in cases.items():
        eq(my_atoi(s), expected)


if __name__ == "__main__":
    main()
