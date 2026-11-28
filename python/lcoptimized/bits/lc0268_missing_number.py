"""LC 268 · Missing Number + CtCI 17.4 (bit-fetch only)   Java: bits/LC0268_MissingNumber.java

LC 268 : XOR of indices 0..n and all values leaves the missing one. O(n), O(1).
CtCI   : you may only read bit j of A[i]. The missing value's LSB is whichever parity is
         under-represented; recurse on that half. Bit reads = n + n/2 + ... = O(n).
"""
from __future__ import annotations

from functools import reduce
from operator import xor

from lcoptimized.common.check import eq

fetches = 0


def fetch(value: int, bit: int) -> int:
    global fetches
    fetches += 1
    return (value >> bit) & 1


def missing_number(nums: list[int]) -> int:
    return reduce(xor, range(len(nums) + 1), 0) ^ reduce(xor, nums, 0)


def missing_by_bit_fetch(values: list[int], bit: int = 0) -> int:
    if not values:
        return 0                                     # remaining high bits of the answer are 0
    zeros = [v for v in values if fetch(v, bit) == 0]
    ones = [v for v in values if (v >> bit) & 1]     # same partition; don't double-count fetches
    if len(zeros) <= len(ones):
        return missing_by_bit_fetch(zeros, bit + 1) << 1          # missing bit is 0
    return (missing_by_bit_fetch(ones, bit + 1) << 1) | 1         # missing bit is 1


def main() -> None:
    global fetches
    eq(missing_number([3, 0, 1]), 2)
    eq(missing_number([9, 6, 4, 2, 3, 5, 7, 0, 1]), 8)
    wrong = 0
    for n in (1, 2, 7, 8, 100, 1000):
        for missing in range(n + 1):
            fetches = 0
            got = missing_by_bit_fetch([v for v in range(n + 1) if v != missing])
            if got != missing or fetches > 2 * n + 2:
                wrong += 1
    eq(wrong, 0)


if __name__ == "__main__":
    main()
