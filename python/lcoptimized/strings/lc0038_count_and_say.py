"""LC 38 · Count and Say (Medium)                  Java: strings/LC0038_CountAndSay.java

Pattern : run-length encode the previous term, n-1 times.
Complexity: O(total generated length), which grows ~1.3^n.
Python  : itertools.groupby is exactly run-length grouping.
"""
from __future__ import annotations

from itertools import groupby

from lcoptimized.common.check import eq


def count_and_say(n: int) -> str:
    s = "1"
    for _ in range(n - 1):
        s = "".join(f"{len(list(run))}{digit}" for digit, run in groupby(s))
    return s


def main() -> None:
    eq(count_and_say(1), "1")
    eq(count_and_say(4), "1211")
    eq(count_and_say(6), "312211")


if __name__ == "__main__":
    main()
