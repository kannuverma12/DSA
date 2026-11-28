"""LC 69 · Sqrt(x) + square root to p decimal places  Java: binarysearch/LC0069_Sqrt.java

Pattern : binary search on the answer (largest r with r*r <= x).
Optimal : O(log x). Newton's method converges quadratically.
Python  : no overflow worry for mid*mid; math.isqrt(x) is the exact built-in (3.8+). The
          p-decimals version is exact: isqrt(x * 10^(2p)) / 10^p, with no float stepping.
"""
from __future__ import annotations

from lcoptimized.common.check import eq, near


def my_sqrt(x: int) -> int:
    lo, hi = 0, x
    while lo < hi:
        mid = (lo + hi + 1) // 2         # upper mid: we want the LAST valid value
        if mid * mid <= x:
            lo = mid
        else:
            hi = mid - 1
    return lo


def my_sqrt_newton(x: int) -> int:
    r = x
    while r * r > x:
        r = (r + x // r) // 2
    return r


def sqrt_precision(x: int, precision: int) -> float:
    scale = 10 ** precision
    return my_sqrt(x * scale * scale) / scale


def main() -> None:
    eq(my_sqrt(8), 2)
    eq(my_sqrt(0), 0)
    eq(my_sqrt(1), 1)
    eq(my_sqrt(2**31 - 1), 46340)
    eq(my_sqrt_newton(2**31 - 1), 46340)
    eq(my_sqrt_newton(15), 3)
    near(sqrt_precision(50, 3), 7.071)
    near(sqrt_precision(10, 4), 3.1622)


if __name__ == "__main__":
    main()
