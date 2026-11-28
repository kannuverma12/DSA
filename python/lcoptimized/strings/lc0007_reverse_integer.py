"""LC 7 · Reverse Integer (Medium)                 Java: strings/LC0007_ReverseInteger.java

Pattern : pop/push digits; return 0 if the result leaves the signed 32-bit range.
Python  : ints never overflow, so the 32-bit check is explicit. Also: Python's % and // floor
          toward -inf (-123 % 10 == 7), so reverse the absolute value and restore the sign.
          In Java/C++ the interviewer expects the pre-multiplication overflow check instead.
"""
from __future__ import annotations

from lcoptimized.common.check import eq

INT_MIN, INT_MAX = -2**31, 2**31 - 1


def reverse(x: int) -> int:
    sign = -1 if x < 0 else 1
    x, rev = abs(x), 0
    while x:
        x, digit = divmod(x, 10)
        rev = rev * 10 + digit
    rev *= sign
    return rev if INT_MIN <= rev <= INT_MAX else 0


def main() -> None:
    eq(reverse(123), 321)
    eq(reverse(-123), -321)
    eq(reverse(120), 21)
    eq(reverse(1534236469), 0)
    eq(reverse(-2147483412), -2143847412)


if __name__ == "__main__":
    main()
