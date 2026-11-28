"""LC 4 · Median of Two Sorted Arrays (Hard)       Java: binarysearch/LC0004_MedianOfTwoSortedArrays.java

Pattern : binary search the partition of the SHORTER array so left halves hold (m+n+1)//2
          elements and max(left) <= min(right). +/- infinity sentinels remove edge branches.
Optimal : O(log(min(m, n))) time, O(1) space.
Follow-ups: k-th smallest of two sorted arrays; running median -> design/lc0295.
"""
from __future__ import annotations

from lcoptimized.common.check import near

INF = float("inf")


def find_median_sorted_arrays(a: list[int], b: list[int]) -> float:
    if len(a) > len(b):
        a, b = b, a
    m, n = len(a), len(b)
    half = (m + n + 1) // 2
    lo, hi = 0, m
    while lo <= hi:
        i = (lo + hi) // 2               # taken from a
        j = half - i                     # taken from b
        a_left = a[i - 1] if i else -INF
        a_right = a[i] if i < m else INF
        b_left = b[j - 1] if j else -INF
        b_right = b[j] if j < n else INF
        if a_left > b_right:
            hi = i - 1
        elif b_left > a_right:
            lo = i + 1
        else:
            max_left = max(a_left, b_left)
            if (m + n) % 2:
                return max_left
            return (max_left + min(a_right, b_right)) / 2
    raise ValueError("inputs must be sorted")


def main() -> None:
    near(find_median_sorted_arrays([1, 3], [2]), 2.0)
    near(find_median_sorted_arrays([1, 2], [3, 4]), 2.5)
    near(find_median_sorted_arrays([9, 15], [5, 8, 10, 20]), 9.5)
    near(find_median_sorted_arrays([], [1]), 1.0)


if __name__ == "__main__":
    main()
