"""LC 46 · Permutations + LC 47 · Permutations II + string permutations
                                                  Java: backtracking/LC0046_Permutations.java

LC 46 : in-place swap backtracking. O(n * n!).
LC 47 : sort + used[]; skip a[i] if it equals a[i-1] and a[i-1] is NOT used in this branch.
        Each distinct permutation comes out exactly once, in lexicographic order, no set needed.
Python  : itertools.permutations(nums) does LC 46 but does NOT dedupe - set() over it is
          O(n * n!) regardless of duplicates. Write the used[] version in interviews.
"""
from __future__ import annotations

from lcoptimized.common.check import eq, eq_unordered


def permute(nums: list[int]) -> list[list[int]]:
    a, out = nums[:], []

    def dfs(k: int) -> None:
        if k == len(a):
            out.append(a[:])
            return
        for i in range(k, len(a)):
            a[k], a[i] = a[i], a[k]
            dfs(k + 1)
            a[k], a[i] = a[i], a[k]
    dfs(0)
    return out


def _unique_perms(items: list) -> list[list]:
    a = sorted(items)
    used = [False] * len(a)
    path: list = []
    out: list[list] = []

    def dfs() -> None:
        if len(path) == len(a):
            out.append(path[:])
            return
        for i in range(len(a)):
            if used[i] or (i and a[i] == a[i - 1] and not used[i - 1]):
                continue
            used[i] = True
            path.append(a[i])
            dfs()
            path.pop()
            used[i] = False
    dfs()
    return out


def permute_unique(nums: list[int]) -> list[list[int]]:
    return _unique_perms(nums)


def string_permutations(s: str) -> list[str]:
    return ["".join(p) for p in _unique_perms(list(s))]


def main() -> None:
    eq_unordered(permute([1, 2, 3]), [[1, 2, 3], [1, 3, 2], [2, 1, 3], [2, 3, 1], [3, 1, 2], [3, 2, 1]])
    eq(permute_unique([1, 1, 2]), [[1, 1, 2], [1, 2, 1], [2, 1, 1]])
    eq(len(permute_unique([1, 1, 3, 3])), 6)
    eq(string_permutations("aba"), ["aab", "aba", "baa"])
    eq(len(string_permutations("abcd")), 24)


if __name__ == "__main__":
    main()
