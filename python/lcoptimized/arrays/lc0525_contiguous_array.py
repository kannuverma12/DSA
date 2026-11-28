"""LC 525 · Contiguous Array + "largest subarray with equal letters and digits"
                                                  Java: arrays/LC0525_ContiguousArray.java

Pattern : map to +1/-1; the longest zero-sum subarray is found from the FIRST index where each
          prefix sum was seen.
Optimal : O(n) time, O(n) space.
"""
from __future__ import annotations

from typing import Iterable

from lcoptimized.common.check import eq


def _longest_zero_sum(signs: Iterable[int]) -> tuple[int, int]:
    """Returns (length, start)."""
    first = {0: -1}
    total, best, start = 0, 0, -1
    for i, s in enumerate(signs):
        total += s
        if total not in first:
            first[total] = i
        elif i - first[total] > best:
            best, start = i - first[total], first[total] + 1
    return best, start


def find_max_length(nums: list[int]) -> int:
    return _longest_zero_sum(1 if x == 1 else -1 for x in nums)[0]


def equal_letters_and_digits(arr: list[str]) -> tuple[int, int]:
    """(start, end) of the longest run with #letters == #non-letters, or (-1, -1)."""
    length, start = _longest_zero_sum(1 if c.isalpha() else -1 for c in arr)
    return (start, start + length - 1) if length else (-1, -1)


def main() -> None:
    eq(find_max_length([0, 1]), 2)
    eq(find_max_length([0, 1, 0]), 2)
    eq(find_max_length([0, 0, 1, 0, 0, 0, 1, 1]), 6)
    eq(equal_letters_and_digits(list("ABX46Xa")), (1, 4))
    eq(equal_letters_and_digits(list("AB")), (-1, -1))


if __name__ == "__main__":
    main()
