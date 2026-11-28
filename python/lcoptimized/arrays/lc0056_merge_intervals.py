"""LC 56 · Merge Intervals (Medium)                 Java: arrays/LC0056_MergeIntervals.java

Pattern : sort by start; extend the last merged interval or start a new one.
Optimal : O(n log n) time, O(n) output.
Follow-ups: insert into sorted list (LC 57) O(n); streaming intervals -> sorted container
            (sortedcontainers.SortedList / bisect on a list) keyed by start; max overlap ->
            sweep line (lc0253).
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def merge(intervals: list[list[int]]) -> list[list[int]]:
    out: list[list[int]] = []
    for start, end in sorted(intervals, key=lambda iv: iv[0]):
        if out and start <= out[-1][1]:
            out[-1][1] = max(out[-1][1], end)
        else:
            out.append([start, end])
    return out


def main() -> None:
    eq(merge([[1, 3], [2, 6], [8, 10], [15, 18]]), [[1, 6], [8, 10], [15, 18]])
    eq(merge([[1, 4], [4, 5]]), [[1, 5]])
    eq(merge([[1, 4], [2, 3]]), [[1, 4]])


if __name__ == "__main__":
    main()
