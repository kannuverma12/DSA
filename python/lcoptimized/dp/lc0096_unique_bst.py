"""LC 96 · Unique Binary Search Trees (Medium)     Java: dp/LC0096_UniqueBST.java

Pattern : Catalan recurrence G(n) = sum_{i=1..n} G(i-1) * G(n-i).  O(n^2).
Closed form: C(n) = comb(2n, n) // (n + 1).  (Python ints make this exact for any n.)
"""
from __future__ import annotations

from math import comb

from lcoptimized.common.check import eq


def num_trees(n: int) -> int:
    g = [1] + [0] * n
    for nodes in range(1, n + 1):
        g[nodes] = sum(g[root - 1] * g[nodes - root] for root in range(1, nodes + 1))
    return g[n]


def catalan(n: int) -> int:
    return comb(2 * n, n) // (n + 1)


def main() -> None:
    eq(num_trees(3), 5)
    eq(num_trees(0), 1)
    eq(num_trees(19), 1767263190)
    eq(catalan(19), 1767263190)


if __name__ == "__main__":
    main()
