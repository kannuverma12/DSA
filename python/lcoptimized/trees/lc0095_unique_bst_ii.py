"""LC 95 · Unique Binary Search Trees II (Medium)  Java: trees/LC0095_UniqueBSTII.java

Pattern : for each root i in [lo, hi], combine every left tree of [lo, i-1] with every right
          tree of [i+1, hi]. Memoise on (lo, hi); shared subtrees are fine (read-only).
Complexity: output-bound, Catalan(n) trees. Count-only version: dp/lc0096.
Python  : functools.cache turns the recursion into memoised DP in one line.
"""
from __future__ import annotations

from functools import cache
from typing import Optional

from lcoptimized.common.check import eq
from lcoptimized.common.nodes import TreeNode


def generate_trees(n: int) -> list[Optional[TreeNode]]:
    @cache
    def build(lo: int, hi: int) -> tuple[Optional[TreeNode], ...]:
        if lo > hi:
            return (None,)
        return tuple(TreeNode(i, left, right)
                     for i in range(lo, hi + 1)
                     for left in build(lo, i - 1)
                     for right in build(i + 1, hi))
    return list(build(1, n)) if n else []


def main() -> None:
    eq(len(generate_trees(3)), 5)
    eq(len(generate_trees(1)), 1)
    eq(len(generate_trees(6)), 132)


if __name__ == "__main__":
    main()
