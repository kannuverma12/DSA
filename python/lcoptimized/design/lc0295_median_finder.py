"""LC 295 · Find Median from Data Stream (Hard)  [NEW]   Java: design/LC0295_MedianFinder.java

low = max-heap of the smaller half (stored negated - heapq is min-only), high = min-heap of the
larger half, len(low) - len(high) in {0, 1}. add O(log n), median O(1).
Follow-ups: values in [0, 100] -> counting array; sliding-window median (LC 480) -> two heaps
with lazy deletion or two sorted containers; approximate / distributed -> t-digest, KLL.
"""
from __future__ import annotations

import heapq

from lcoptimized.common.check import near


class MedianFinder:
    def __init__(self) -> None:
        self.low: list[int] = []                     # negated values
        self.high: list[int] = []

    def add_num(self, num: int) -> None:
        heapq.heappush(self.high, -heapq.heappushpop(self.low, -num))   # largest of low moves up
        if len(self.high) > len(self.low):
            heapq.heappush(self.low, -heapq.heappop(self.high))         # low keeps the extra

    def find_median(self) -> float:
        if len(self.low) > len(self.high):
            return -self.low[0]
        return (-self.low[0] + self.high[0]) / 2


def main() -> None:
    m = MedianFinder()
    m.add_num(1)
    m.add_num(2)
    near(m.find_median(), 1.5)
    m.add_num(3)
    near(m.find_median(), 2.0)
    for x in (10, -5, 7):
        m.add_num(x)
    near(m.find_median(), 2.5)


if __name__ == "__main__":
    main()
