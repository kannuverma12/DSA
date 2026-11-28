"""Core bit tricks                                 Java: bits/BitTricks.java

Python gotchas (important - these differ from Java/C++):
  - ints are arbitrary precision; negative numbers behave as if they had INFINITE leading 1s.
    `-1 >> 5 == -1`, and a Kernighan loop on a negative number never terminates.
    Mask to 32 bits (x & 0xFFFFFFFF) when a problem assumes 32-bit two's complement.
  - There is no >>> operator; use (x & 0xFFFFFFFF) >> k.
  - int.bit_length(), int.bit_count() (3.10+) and bin(x).count("1") are the built-ins.
"""
from __future__ import annotations

from lcoptimized.common.check import eq, is_true

MASK32 = 0xFFFFFFFF


def is_power_of_two(n: int) -> bool:
    return n > 0 and n & (n - 1) == 0


def is_power_of_four(n: int) -> bool:
    return is_power_of_two(n) and n & 0x55555555 != 0


def is_bit_set(n: int, i: int) -> bool:
    return (n >> i) & 1 == 1


def count_set_bits(n: int) -> int:
    """LC 191 · Kernighan: n & (n-1) clears the lowest set bit. 32-bit semantics for negatives."""
    n &= MASK32
    count = 0
    while n:
        n &= n - 1
        count += 1
    return count


def count_bits(n: int) -> list[int]:
    """LC 338 · bits[i] = bits[i >> 1] + (i & 1), O(n)."""
    bits = [0] * (n + 1)
    for i in range(1, n + 1):
        bits[i] = bits[i >> 1] + (i & 1)
    return bits


def bit_length(n: int) -> int:
    return n.bit_length()


def toggle_all_bits_32(n: int) -> int:
    """~n as a signed 32-bit value (Python's ~n is -n-1 for any size, which matches)."""
    return ~n


def toggle_significant_bits(n: int) -> int:
    """LC 476 · Number Complement."""
    return n ^ ((1 << n.bit_length()) - 1) if n else 1


def lowest_set_bit(n: int) -> int:
    return n & -n


def reverse_bits(n: int) -> int:
    """LC 190 · unsigned 32-bit reverse."""
    r = 0
    for _ in range(32):
        r = (r << 1) | (n & 1)
        n >>= 1
    return r


def main() -> None:
    is_true(is_power_of_two(8))
    is_true(not is_power_of_two(0))
    is_true(not is_power_of_two(-2**31))
    is_true(not is_power_of_two(6))
    is_true(is_power_of_four(16))
    is_true(not is_power_of_four(8))
    is_true(is_bit_set(0b1010, 1))
    is_true(not is_bit_set(0b1010, 2))
    eq(count_set_bits(11), 3)
    eq(count_set_bits(-1), 32)
    eq(count_bits(5), [0, 1, 1, 2, 1, 2])
    eq(bit_length(8), 4)
    eq(bit_length(0), 0)
    eq(bit_length((1 << 29) - 1), 29)
    eq(toggle_all_bits_32(0), -1)
    eq(toggle_significant_bits(5), 2)
    eq(lowest_set_bit(12), 4)
    eq(reverse_bits(0b00000010100101000001111010011100), 0b00111001011110000010100101000000)


if __name__ == "__main__":
    main()
