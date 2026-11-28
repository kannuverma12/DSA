"""LC 60 · Permutation Sequence (Hard)             Java: backtracking/LC0060_PermutationSequence.java

Pattern : factorial number system - with (n-1)! permutations per leading digit, the leading
          digit's index is k // (n-1)!; recurse on k % (n-1)!.
Optimal : O(n^2) with list.pop (n <= 9, trivial). For large n: Fenwick "k-th unused" -> O(n log n).
"""
from __future__ import annotations

from math import factorial

from lcoptimized.common.check import eq


def get_permutation(n: int, k: int) -> str:
    digits = [str(d) for d in range(1, n + 1)]
    k -= 1                                          # 0-indexed
    out = []
    for pos in range(n - 1, -1, -1):
        idx, k = divmod(k, factorial(pos))
        out.append(digits.pop(idx))
    return "".join(out)


def main() -> None:
    eq(get_permutation(3, 3), "213")
    eq(get_permutation(3, 4), "231")
    eq(get_permutation(4, 9), "2314")
    eq(get_permutation(1, 1), "1")
    eq(get_permutation(9, 362880), "987654321")


if __name__ == "__main__":
    main()
