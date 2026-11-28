"""LC 981 · Time Based Key-Value Store (Medium)  [NEW]   Java: design/LC0981_TimeBasedKeyValueStore.java

get(key, t) = value with the largest timestamp <= t.
Timestamps per key arrive increasing (guaranteed) -> append to parallel lists; get is
bisect_right(times, t) - 1. set O(1), get O(log n).
Without the guarantee: bisect.insort (O(n) insert) or a sorted container / balanced BST.
Follow-ups: this is MVCC - old-version GC, "as of t" range scans, LSM-tree persistence, sharding.
"""
from __future__ import annotations

from bisect import bisect_right
from collections import defaultdict

from lcoptimized.common.check import eq


class TimeMap:
    def __init__(self) -> None:
        self.times: defaultdict[str, list[int]] = defaultdict(list)
        self.values: defaultdict[str, list[str]] = defaultdict(list)

    def set(self, key: str, value: str, timestamp: int) -> None:
        self.times[key].append(timestamp)
        self.values[key].append(value)

    def get(self, key: str, timestamp: int) -> str:
        i = bisect_right(self.times.get(key, []), timestamp)
        return self.values[key][i - 1] if i else ""


def main() -> None:
    kv = TimeMap()
    kv.set("foo", "bar", 1)
    eq(kv.get("foo", 1), "bar")
    eq(kv.get("foo", 3), "bar")
    kv.set("foo", "bar2", 4)
    eq(kv.get("foo", 4), "bar2")
    eq(kv.get("foo", 5), "bar2")
    eq(kv.get("foo", 0), "")
    eq(kv.get("nope", 9), "")


if __name__ == "__main__":
    main()
