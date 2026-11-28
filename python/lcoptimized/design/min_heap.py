"""Binary min-heap from scratch                    Java: design/MinHeap.java

Array layout: children of i are 2i+1 and 2i+2, parent is (i-1)//2.
push/pop O(log n) (sift up / sift down); heapify O(n) bottom-up - NOT O(n log n), because most
nodes are near the leaves (a common interview question). This is what heapq implements.
Extensions: decrease-key needs a value -> position map (indexed PQ for Dijkstra).
"""
from __future__ import annotations

import random

from lcoptimized.common.check import eq


class MinHeap:
    def __init__(self, values: list[int] | None = None) -> None:
        self.a = list(values or [])
        for i in range(len(self.a) // 2 - 1, -1, -1):
            self._sift_down(i)

    def __len__(self) -> int:
        return len(self.a)

    def push(self, v: int) -> None:
        self.a.append(v)
        self._sift_up(len(self.a) - 1)

    def peek(self) -> int:
        if not self.a:
            raise IndexError("peek from empty heap")
        return self.a[0]

    def pop(self) -> int:
        top = self.peek()
        last = self.a.pop()
        if self.a:
            self.a[0] = last
            self._sift_down(0)
        return top

    def _sift_up(self, i: int) -> None:
        a, v = self.a, self.a[i]
        while i > 0 and a[(i - 1) // 2] > v:
            a[i] = a[(i - 1) // 2]                   # shift parent down; place v once at the end
            i = (i - 1) // 2
        a[i] = v

    def _sift_down(self, i: int) -> None:
        a, n, v = self.a, len(self.a), self.a[i]
        while 2 * i + 1 < n:
            child = 2 * i + 1
            if child + 1 < n and a[child + 1] < a[child]:
                child += 1
            if a[child] >= v:
                break
            a[i] = a[child]
            i = child
        a[i] = v


def main() -> None:
    h = MinHeap()
    for v in (5, 3, 8, 1, 9, 2, 7):
        h.push(v)
    eq([h.pop() for _ in range(len(h))], [1, 2, 3, 5, 7, 8, 9])
    rng = random.Random(42)
    values = [rng.randint(-500, 500) for _ in range(1000)]
    h2 = MinHeap(values)
    eq([h2.pop() for _ in range(len(h2))], sorted(values))


if __name__ == "__main__":
    main()
