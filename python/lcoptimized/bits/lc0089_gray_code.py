"""LC 89 · Gray Code (Medium)                      Java: bits/LC0089_GrayCode.java

Pattern : closed form g(i) = i ^ (i >> 1). The reflect-and-prefix construction is how you PROVE
          that adjacent codes differ in one bit.
Optimal : O(2^n).
"""
from __future__ import annotations

from lcoptimized.common.check import eq, is_true


def gray_code(n: int) -> list[int]:
    return [i ^ (i >> 1) for i in range(1 << n)]


def main() -> None:
    eq(gray_code(2), [0, 1, 3, 2])
    eq(gray_code(0), [0])
    g = gray_code(10)
    is_true(all(bin(a ^ b).count("1") == 1 for a, b in zip(g, g[1:])))


if __name__ == "__main__":
    main()
