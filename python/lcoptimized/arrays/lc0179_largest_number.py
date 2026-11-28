"""LC 179 · Largest Number (Medium)                 Java: arrays/LC0179_LargestNumber.java

Pattern : custom ordering - a before b iff a+b > b+a (as strings).
Optimal : O(n log n * L).
Python  : sort() takes a key, not a comparator - wrap with functools.cmp_to_key. The
          comparator must return 0 for ties (the original Java one didn't; see the Java file).
Follow-up: prove the ordering is transitive - that's what makes sorting valid.
"""
from __future__ import annotations

from functools import cmp_to_key

from lcoptimized.common.check import eq


def largest_number(nums: list[int]) -> str:
    s = sorted(map(str, nums), key=cmp_to_key(lambda a, b: (b + a > a + b) - (b + a < a + b)))
    return "0" if s[0] == "0" else "".join(s)


def main() -> None:
    eq(largest_number([54, 546, 548, 60]), "6054854654")
    eq(largest_number([3, 30, 34, 5, 9]), "9534330")
    eq(largest_number([0, 0]), "0")


if __name__ == "__main__":
    main()
