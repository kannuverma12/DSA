"""LC 74 · Search a 2D Matrix + LC 240 · Search a 2D Matrix II
                                                  Java: binarysearch/LC0074_Search2DMatrix.java

LC 74 (rows chain): flat binary search, index -> (i // n, i % n). O(log(mn)).
LC 240 (rows and cols sorted independently): staircase from the top-right. O(m + n).
Interviewers often ask LC 240 right after LC 74 - flat binary search is wrong there.
"""
from __future__ import annotations

from lcoptimized.common.check import is_true


def search_matrix(matrix: list[list[int]], target: int) -> bool:
    m, n = len(matrix), len(matrix[0])
    lo, hi = 0, m * n - 1
    while lo <= hi:
        mid = (lo + hi) // 2
        v = matrix[mid // n][mid % n]
        if v == target:
            return True
        if v < target:
            lo = mid + 1
        else:
            hi = mid - 1
    return False


def search_matrix_ii(matrix: list[list[int]], target: int) -> bool:
    r, c = 0, len(matrix[0]) - 1
    while r < len(matrix) and c >= 0:
        v = matrix[r][c]
        if v == target:
            return True
        if v > target:
            c -= 1
        else:
            r += 1
    return False


def main() -> None:
    m = [[1, 3, 5, 7], [10, 11, 16, 20], [23, 30, 34, 50]]
    is_true(search_matrix(m, 3))
    is_true(not search_matrix(m, 13))
    m2 = [[1, 4, 7, 11], [2, 5, 8, 12], [3, 6, 9, 16], [10, 13, 14, 17]]
    is_true(search_matrix_ii(m2, 5))
    is_true(not search_matrix_ii(m2, 15))


if __name__ == "__main__":
    main()
