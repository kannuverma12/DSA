"""LC 29 · Divide Two Integers (Medium)            Java: binarysearch/LC0029_DivideTwoIntegers.java

Pattern : long division in base 2 - scan quotient bits from 31 down to 0.
Optimal : O(log n) (32 steps).
Python  : ints are unbounded, so the 32-bit rule must be enforced by hand: the only overflow is
          MIN / -1, which clamps to MAX. Python's // floors toward -inf, but this problem
          truncates toward 0 - so work on absolute values and apply the sign at the end.
"""
from __future__ import annotations

from lcoptimized.common.check import eq

INT_MIN, INT_MAX = -2**31, 2**31 - 1


def divide(dividend: int, divisor: int) -> int:
    if dividend == INT_MIN and divisor == -1:
        return INT_MAX
    a, b = abs(dividend), abs(divisor)
    q = 0
    for bit in range(31, -1, -1):
        if (a >> bit) >= b:              # b << bit fits into a
            a -= b << bit
            q |= 1 << bit
    return -q if (dividend < 0) != (divisor < 0) else q


def main() -> None:
    eq(divide(10, 3), 3)
    eq(divide(7, -3), -2)
    eq(divide(INT_MIN, -1), INT_MAX)
    eq(divide(INT_MIN, 1), INT_MIN)
    eq(divide(INT_MIN, 2), -1073741824)
    eq(divide(0, 5), 0)


if __name__ == "__main__":
    main()
