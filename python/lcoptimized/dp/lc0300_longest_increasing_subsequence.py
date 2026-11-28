"""LC 300 · Longest Increasing Subsequence (Medium)  [NEW]   Java: dp/LC0300_LongestIncreasingSubsequence.java

O(n^2) DP first; then patience sorting: tails[k] = smallest tail of an increasing subsequence of
length k+1. For each x, replace the first tail >= x (bisect_left) or append. O(n log n).
tails is NOT an LIS itself; to reconstruct, keep indices and parent pointers.
Reductions: Russian Doll Envelopes (354: sort w asc, h DESC, LIS on h), min deletions to sort.
"""
from __future__ import annotations

from bisect import bisect_left

from lcoptimized.common.check import eq


def length_of_lis(nums: list[int]) -> int:
    tails: list[int] = []
    for x in nums:
        i = bisect_left(tails, x)
        if i == len(tails):
            tails.append(x)
        else:
            tails[i] = x
    return len(tails)


def find_lis(nums: list[int]) -> list[int]:
    tail_vals: list[int] = []
    tail_idx: list[int] = []
    parent = [-1] * len(nums)
    for i, x in enumerate(nums):
        k = bisect_left(tail_vals, x)
        parent[i] = tail_idx[k - 1] if k else -1
        if k == len(tail_vals):
            tail_vals.append(x)
            tail_idx.append(i)
        else:
            tail_vals[k], tail_idx[k] = x, i
    out, i = [], tail_idx[-1] if tail_idx else -1
    while i >= 0:
        out.append(nums[i])
        i = parent[i]
    return out[::-1]


def main() -> None:
    eq(length_of_lis([10, 9, 2, 5, 3, 7, 101, 18]), 4)
    eq(length_of_lis([0, 1, 0, 3, 2, 3]), 4)
    eq(length_of_lis([7, 7, 7, 7]), 1)
    eq(find_lis([10, 9, 2, 5, 3, 7, 101, 18]), [2, 3, 7, 18])
    eq(find_lis([]), [])


if __name__ == "__main__":
    main()
