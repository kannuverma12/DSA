"""LC 380 · Insert Delete GetRandom O(1) (Medium)  [NEW]   Java: design/LC0380_RandomizedSet.java

list of values + dict value -> index. Delete moves the LAST element into the victim's slot, then
pops the tail - O(1), and the list stays dense so random.choice is uniform.
Python  : a plain set can't do O(1) uniform random choice (random.choice(list(s)) is O(n)).
Follow-ups: duplicates (LC 381) -> value -> set of indices; weighted random (LC 528) ->
            prefix sums + bisect; unknown-length stream -> reservoir sampling.
"""
from __future__ import annotations

import random

from lcoptimized.common.check import eq, is_true


class RandomizedSet:
    def __init__(self, seed: int = 0) -> None:
        self.values: list[int] = []
        self.index: dict[int, int] = {}
        self.rng = random.Random(seed)

    def insert(self, val: int) -> bool:
        if val in self.index:
            return False
        self.index[val] = len(self.values)
        self.values.append(val)
        return True

    def remove(self, val: int) -> bool:
        i = self.index.pop(val, None)
        if i is None:
            return False
        last = self.values.pop()
        if i < len(self.values):                     # victim wasn't the last element
            self.values[i] = last
            self.index[last] = i
        return True

    def get_random(self) -> int:
        return self.rng.choice(self.values)


def main() -> None:
    s = RandomizedSet(7)
    is_true(s.insert(1))
    is_true(not s.remove(2))
    is_true(s.insert(2))
    is_true(s.remove(1))
    is_true(not s.insert(2))
    eq(s.get_random(), 2)
    s.insert(3)
    s.insert(4)
    hits = {2: 0, 3: 0, 4: 0}
    for _ in range(30_000):
        hits[s.get_random()] += 1
    is_true(all(h > 9_000 for h in hits.values()))   # roughly uniform


if __name__ == "__main__":
    main()
