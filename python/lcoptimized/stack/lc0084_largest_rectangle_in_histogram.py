"""LC 84 · Largest Rectangle in Histogram + LC 85 · Maximal Rectangle  [NEW]
                                                  Java: stack/LC0084_LargestRectangleInHistogram.java

Pattern : increasing stack of indices. When bar i is lower than the top, the top's rectangle
          can't extend right; its left limit is the new stack top. A sentinel 0 flushes the stack.
Optimal : O(n) time, O(n) space. LC 85 = run this on each row's heights: O(rows * cols).
Same stack: next greater/smaller element, sum of subarray minimums (LC 907).
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def largest_rectangle_area(heights: list[int]) -> int:
    stack: list[int] = []
    best = 0
    for i, h in enumerate(heights + [0]):
        while stack and heights[stack[-1]] >= h:
            height = heights[stack.pop()]
            left = stack[-1] if stack else -1
            best = max(best, height * (i - left - 1))
        stack.append(i)
    return best


def maximal_rectangle(matrix: list[str]) -> int:
    if not matrix:
        return 0
    heights = [0] * len(matrix[0])
    best = 0
    for row in matrix:
        heights = [h + 1 if c == "1" else 0 for h, c in zip(heights, row)]
        best = max(best, largest_rectangle_area(heights))
    return best


def main() -> None:
    eq(largest_rectangle_area([2, 1, 5, 6, 2, 3]), 10)
    eq(largest_rectangle_area([2, 4]), 4)
    eq(largest_rectangle_area([]), 0)
    eq(largest_rectangle_area([3, 3, 3]), 9)
    eq(maximal_rectangle(["10100", "10111", "11111", "10010"]), 6)


if __name__ == "__main__":
    main()
