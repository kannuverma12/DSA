"""LC 50 · Pow(x, n) (Medium)                      Java: binarysearch/LC0050_Pow.java

Pattern : binary (fast) exponentiation over the bits of n.
Optimal : O(log n) time, O(1) space.
Python  : built-in pow(base, exp, mod) already does modular fast exponentiation - mention it,
          then implement it yourself if asked.
Follow-ups: modular pow for hashing; matrix exponentiation for linear recurrences (dp/lc0070).
"""
from __future__ import annotations

from lcoptimized.common.check import eq, near


def my_pow(x: float, n: int) -> float:
    if n < 0:
        x, n = 1 / x, -n
    result = 1.0
    while n:
        if n & 1:
            result *= x
        x *= x
        n >>= 1
    return result


def mod_pow(base: int, exp: int, mod: int) -> int:
    result, base = 1 % mod, base % mod
    while exp:
        if exp & 1:
            result = result * base % mod
        base = base * base % mod
        exp >>= 1
    return result


def main() -> None:
    near(my_pow(2, 10), 1024)
    near(my_pow(2.1, 3), 9.261)
    near(my_pow(2, -2), 0.25)
    near(my_pow(1, -2**31), 1)
    eq(mod_pow(2, 30, 10**9 + 7), 73741817)
    eq(mod_pow(7, 10**18, 10**9 + 7), pow(7, 10**18, 10**9 + 7))


if __name__ == "__main__":
    main()
