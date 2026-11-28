"""Single Number family                            Java: bits/LC0136_SingleNumber.java
  LC 136 : all twice except one -> XOR everything.
  LC 137 : all three times except one -> (ones, twos) as a 2-bit counter per bit position.
  LC 260 : two singles -> split by the lowest set bit of a ^ b.
Python  : LC 137 with negatives - Python's infinite sign bits make `ones` come out as a huge
          positive number for a negative answer. Convert from 32-bit two's complement at the end.
"""
from __future__ import annotations

from functools import reduce
from operator import xor

from lcoptimized.common.check import eq


def single_number(nums: list[int]) -> int:
    return reduce(xor, nums, 0)


def single_number_ii(nums: list[int]) -> int:
    ones = twos = 0
    for v in nums:
        v &= 0xFFFFFFFF
        ones = (ones ^ v) & ~twos
        twos = (twos ^ v) & ~ones
    return ones - (1 << 32) if ones >= 1 << 31 else ones


def single_number_iii(nums: list[int]) -> list[int]:
    both = reduce(xor, nums, 0)
    diff_bit = both & -both
    a = reduce(xor, (v for v in nums if v & diff_bit), 0)
    return sorted([a, both ^ a])


def main() -> None:
    eq(single_number([1, 2, 3, 1, 3]), 2)
    eq(single_number_ii([2, 2, 3, 2]), 3)
    eq(single_number_ii([0, 1, 0, 1, 0, 1, 99]), 99)
    eq(single_number_ii([-2, -2, 1, 1, 4, 1, 4, 4, -4, -2]), -4)
    eq(single_number_iii([1, 2, 1, 3, 2, 5]), [3, 5])


if __name__ == "__main__":
    main()
