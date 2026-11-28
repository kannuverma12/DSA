"""LC 239 · Sliding Window Maximum (Hard)  [NEW]    Java: slidingwindow/LC0239_SlidingWindowMaximum.java

Pattern : monotonic deque of indices with decreasing values; front = window max. Pop the back
          when a bigger value arrives, pop the front when it leaves the window.
Optimal : O(n) time (each index pushed/popped once), O(k) space. Heap is O(n log n).
Python  : collections.deque gives O(1) at both ends (list.pop(0) would be O(n)).
"""
from __future__ import annotations

from collections import deque

from lcoptimized.common.check import eq


def max_sliding_window(nums: list[int], k: int) -> list[int]:
    dq: deque[int] = deque()
    out = []
    for i, x in enumerate(nums):
        if dq and dq[0] <= i - k:
            dq.popleft()
        while dq and nums[dq[-1]] <= x:
            dq.pop()
        dq.append(i)
        if i >= k - 1:
            out.append(nums[dq[0]])
    return out


def main() -> None:
    eq(max_sliding_window([1, 3, -1, -3, 5, 3, 6, 7], 3), [3, 3, 5, 5, 6, 7])
    eq(max_sliding_window([1], 1), [1])
    eq(max_sliding_window([9, 8, 7, 6], 2), [9, 8, 7])


if __name__ == "__main__":
    main()
